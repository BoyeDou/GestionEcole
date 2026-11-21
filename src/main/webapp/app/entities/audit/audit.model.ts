export interface IAuditEvent {
  id: number;
  eventDate: string;
  login?: string | null;
  action: string;
  entityType?: string | null;
  entityId?: string | null;
  details?: string | null;
  ipAddress?: string | null;
}
