package com.mamadou.scolaire.web.rest.support;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/**
 * Construit une demande de pagination a partir des parametres HTTP.
 *
 * <p>Les proprietes de tri sont filtrees par une liste blanche afin d'eviter
 * les erreurs 500 sur un nom de colonne inconnu.</p>
 */
public final class PageRequestFactory {

    public static final int DEFAULT_PAGE_SIZE = 20;

    public static final int MAX_PAGE_SIZE = 100;

    private PageRequestFactory() {}

    public static Pageable build(Integer page, Integer size, List<String> sortParams, Set<String> allowedProperties, Sort defaultSort) {
        int pageNumber = page == null || page < 0 ? 0 : page;
        int pageSize = size == null || size < 1 ? DEFAULT_PAGE_SIZE : Math.min(size, MAX_PAGE_SIZE);

        Sort sort = defaultSort;
        if (sortParams != null && !sortParams.isEmpty()) {
            List<Sort.Order> orders = new ArrayList<>();
            for (String sortParam : sortParams) {
                if (sortParam == null || sortParam.isBlank()) {
                    continue;
                }
                String[] parts = sortParam.split(",");
                String property = parts[0].trim();
                if (!allowedProperties.contains(property)) {
                    continue;
                }
                Sort.Direction direction =
                    parts.length > 1 && "desc".equalsIgnoreCase(parts[1].trim()) ? Sort.Direction.DESC : Sort.Direction.ASC;
                orders.add(new Sort.Order(direction, property));
            }
            if (!orders.isEmpty()) {
                sort = Sort.by(orders);
            }
        }
        return PageRequest.of(pageNumber, pageSize, sort);
    }

    public static boolean isPaginationRequested(Integer page, Integer size) {
        return page != null || size != null;
    }
}
