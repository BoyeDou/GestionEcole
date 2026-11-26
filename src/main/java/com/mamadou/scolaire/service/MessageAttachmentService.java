package com.mamadou.scolaire.service;

import com.mamadou.scolaire.domain.Message;
import com.mamadou.scolaire.domain.MessageAttachment;
import com.mamadou.scolaire.repository.ConversationParticipantRepository;
import com.mamadou.scolaire.repository.ConversationRepository;
import com.mamadou.scolaire.repository.MessageAttachmentRepository;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * Stockage et acces aux pieces jointes de la messagerie.
 *
 * <p>Les fichiers sont enregistres sous un nom aleatoire dans un repertoire dedie.
 * Le nom d'origine est conserve pour l'affichage ; l'acces est reserve aux
 * participants de la conversation.</p>
 */
@Service
public class MessageAttachmentService {

    private static final Logger LOG = LoggerFactory.getLogger(MessageAttachmentService.class);

    private static final Map<String, String> TYPES_AUTORISES = Map.ofEntries(
        Map.entry("png", "image/png"),
        Map.entry("jpg", "image/jpeg"),
        Map.entry("jpeg", "image/jpeg"),
        Map.entry("gif", "image/gif"),
        Map.entry("webp", "image/webp"),
        Map.entry("pdf", "application/pdf"),
        Map.entry("txt", "text/plain"),
        Map.entry("doc", "application/msword"),
        Map.entry("docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document"),
        Map.entry("xls", "application/vnd.ms-excel"),
        Map.entry("xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    );

    private static final long TAILLE_MAX_DEFAUT = 5L * 1024L * 1024L;

    private final MessageAttachmentRepository attachmentRepository;

    private final ConversationRepository conversationRepository;

    private final ConversationParticipantRepository participantRepository;

    private final Path repertoireStockage;

    private final long tailleMax;

    public MessageAttachmentService(
        MessageAttachmentRepository attachmentRepository,
        ConversationRepository conversationRepository,
        ConversationParticipantRepository participantRepository,
        @Value("${douschool.messaging.attachments-dir:./data/attachments}") String attachmentsDir,
        @Value("${douschool.messaging.max-attachment-size:5242880}") long tailleMax
    ) {
        this.attachmentRepository = attachmentRepository;
        this.conversationRepository = conversationRepository;
        this.participantRepository = participantRepository;
        this.repertoireStockage = Path.of(attachmentsDir).toAbsolutePath().normalize();
        this.tailleMax = tailleMax > 0 ? tailleMax : TAILLE_MAX_DEFAUT;
    }

    @Transactional
    public MessageAttachment stocker(Long conversationId, String login, MultipartFile fichier) {
        if (fichier == null || fichier.isEmpty()) {
            throw new IllegalArgumentException("Le fichier est vide");
        }
        if (fichier.getSize() > tailleMax) {
            throw new IllegalArgumentException("Le fichier depasse la taille maximale de " + (tailleMax / 1024 / 1024) + " Mo");
        }

        String nomOriginal = normaliserNom(fichier.getOriginalFilename());
        String extension = extension(nomOriginal);
        String typeMime = TYPES_AUTORISES.get(extension);
        if (typeMime == null) {
            throw new IllegalArgumentException("Type de fichier non autorise");
        }
        verifierTypeDeclare(fichier.getContentType());

        String nomStockage = UUID.randomUUID() + "." + extension;
        Path cible = repertoireStockage.resolve(nomStockage).normalize();
        if (!cible.startsWith(repertoireStockage)) {
            throw new IllegalArgumentException("Nom de fichier invalide");
        }

        try {
            Files.createDirectories(repertoireStockage);
            try (InputStream contenu = fichier.getInputStream()) {
                Files.copy(contenu, cible, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            LOG.error("Impossible d'enregistrer la piece jointe", exception);
            throw new IllegalStateException("Impossible d'enregistrer la piece jointe", exception);
        }

        MessageAttachment attachment = new MessageAttachment();
        attachment.setConversation(conversationRepository.getReferenceById(conversationId));
        attachment.setUploaderLogin(login);
        attachment.setNomOriginal(nomOriginal);
        attachment.setNomStockage(nomStockage);
        attachment.setTypeMime(typeMime);
        attachment.setTaille(fichier.getSize());
        attachment.setDateUpload(Instant.now());
        try {
            return attachmentRepository.save(attachment);
        } catch (RuntimeException exception) {
            supprimerFichier(cible);
            throw exception;
        }
    }

    @Transactional(readOnly = true)
    public MessageAttachment trouverAccessible(Long id, String login) {
        MessageAttachment attachment = attachmentRepository
            .findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Piece jointe introuvable"));
        if (participantRepository.findByConversationIdAndLogin(attachment.getConversation().getId(), login).isEmpty()) {
            throw new AccessDeniedException("Piece jointe non accessible");
        }
        return attachment;
    }

    @Transactional(readOnly = true)
    public MessageAttachment trouverPourMessage(Long id, Long conversationId, String login) {
        MessageAttachment attachment = trouverAccessible(id, login);
        if (!attachment.getConversation().getId().equals(conversationId)) {
            throw new IllegalArgumentException("La piece jointe ne correspond pas a la conversation");
        }
        if (!login.equals(attachment.getUploaderLogin())) {
            throw new AccessDeniedException("Cette piece jointe n'a pas ete deposee par vous");
        }
        if (attachment.getMessage() != null) {
            throw new IllegalArgumentException("Cette piece jointe est deja utilisee");
        }
        return attachment;
    }

    @Transactional
    public void rattacher(MessageAttachment attachment, Message message) {
        attachment.setMessage(message);
        attachmentRepository.save(attachment);
    }

    public Resource ressource(MessageAttachment attachment) {
        Path fichier = repertoireStockage.resolve(attachment.getNomStockage()).normalize();
        if (!fichier.startsWith(repertoireStockage) || !Files.exists(fichier)) {
            throw new IllegalArgumentException("Fichier introuvable");
        }
        return new FileSystemResource(fichier);
    }

    public boolean estImage(MessageAttachment attachment) {
        return attachment.getTypeMime() != null && attachment.getTypeMime().startsWith("image/");
    }

    @Scheduled(cron = "0 30 3 * * *")
    @Transactional
    public void nettoyerOrphelins() {
        Instant limite = Instant.now().minus(24, ChronoUnit.HOURS);
        List<MessageAttachment> orphelins = attachmentRepository.findByMessageIsNullAndDateUploadBefore(limite);
        if (orphelins.isEmpty()) {
            return;
        }
        for (MessageAttachment attachment : orphelins) {
            supprimerFichier(repertoireStockage.resolve(attachment.getNomStockage()).normalize());
            attachmentRepository.delete(attachment);
        }
        LOG.info("{} piece(s) jointe(s) orpheline(s) supprimee(s)", orphelins.size());
    }

    private String normaliserNom(String nom) {
        String base = nom == null || nom.isBlank() ? "fichier" : nom;
        base = base.replace('\\', '/');
        int dernierSlash = base.lastIndexOf('/');
        if (dernierSlash >= 0) {
            base = base.substring(dernierSlash + 1);
        }
        base = base.replaceAll("[\\p{Cntrl}]", "").trim();
        if (base.isBlank()) {
            base = "fichier";
        }
        return base.length() > 255 ? base.substring(0, 255) : base;
    }

    private String extension(String nom) {
        int point = nom.lastIndexOf('.');
        return point < 0 || point == nom.length() - 1 ? "" : nom.substring(point + 1).toLowerCase(Locale.ROOT);
    }

    private void verifierTypeDeclare(String typeDeclare) {
        if (typeDeclare == null || typeDeclare.isBlank() || "application/octet-stream".equalsIgnoreCase(typeDeclare)) {
            return;
        }
        if (!TYPES_AUTORISES.containsValue(typeDeclare.toLowerCase(Locale.ROOT))) {
            throw new IllegalArgumentException("Type de fichier non autorise");
        }
    }

    private void supprimerFichier(Path fichier) {
        try {
            Files.deleteIfExists(fichier);
        } catch (IOException exception) {
            LOG.warn("Impossible de supprimer le fichier {}", fichier, exception);
        }
    }
}
