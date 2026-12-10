export const MESSAGE_ALERT_HEADER_NAME = 'x-gestionecoleapp-alert';
export const MESSAGE_ERROR_HEADER_NAME = 'x-gestionecoleapp-error';
export const MESSAGE_PARAM_HEADER_NAME = 'x-gestionecoleapp-params';

export enum Authority {
  ADMIN = 'ROLE_ADMIN',
  SUPER_ADMIN = 'ROLE_SUPER_ADMIN',
  DIRECTION = 'ROLE_DIRECTION',
  PROFESSEUR = 'ROLE_PROFESSEUR',
  ELEVE = 'ROLE_ELEVE',
  PARENT = 'ROLE_PARENT',
  USER = 'ROLE_USER',
}
