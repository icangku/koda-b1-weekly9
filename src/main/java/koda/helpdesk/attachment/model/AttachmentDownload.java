package koda.helpdesk.attachment.model;

import org.springframework.core.io.Resource;

public record AttachmentDownload(TicketAttachment metadata, Resource resource) {

}
