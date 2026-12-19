package org.grow.smartleadqualification.messages;

interface MessageCommandService {

    /**
     * Saves new message with PENDING status.
     *
     * @return id of saved message
     */
    Long storeMessage(InboundMessageDto inboundMessageDto);
}
