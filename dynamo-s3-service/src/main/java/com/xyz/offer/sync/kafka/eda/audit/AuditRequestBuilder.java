package com.xyz.offer.sync.kafka.eda.audit;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;

import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;

import com.xyz.enterprise.kafka.eda.model.EdaMessage;
import com.xyz.enterprise.kafka.eda.model.rest.Action;
import com.xyz.enterprise.kafka.eda.model.rest.Record;
import com.xyz.enterprise.kafka.eda.model.rest.audit.EdaAuditMessage;
import com.xyz.enterprise.kafka.eda.model.rest.audit.EdaAuditRequest;

@Profile("!dev")
public class AuditRequestBuilder {

  private static final String HOTEL_CODE_KEY = "hotelcode";
  private static final String FAILURE_STATUS_DESC = "Failure";
  private static final String SUCCESS_STATUS_MESG = "Event processed successfully";
  private static final String FAILURE_STATUS_MESG = "Event failed to process";
  private static final String SUCCESS_STATUS_DESC = "Success";
  private static final String EVENT_SOURCE_CODE = "offerSYNC";
  private static final String TOPIC_NAME = "grs_ahpevents_offer_auditlog_v1";
  private static final String AC_CORRELATION_ID = "AC-Correlation-ID";
  private static final int SUCCESS_CODE = 201;
  
  public EdaAuditRequest build(EdaMessage data, ResponseEntity response) {
    EdaAuditRequest edaAuditRequest = new EdaAuditRequest();
    Record<EdaAuditMessage> record = new Record<>();
    edaAuditRequest.setRecords(Collections.singletonList(record));
    EdaAuditMessage edaAuditMessage = new EdaAuditMessage();
    record.setValue(edaAuditMessage);

    edaAuditMessage.setAction(Action.PRODUCE);
    edaAuditMessage.setAuditTransmitTime(DateTimeFormatter.ISO_OFFSET_DATE_TIME.format(
        ZonedDateTime.now(ZoneId.of("UTC"))));
    edaAuditMessage.setAuditSource(EVENT_SOURCE_CODE);
    edaAuditMessage.setTopicName(TOPIC_NAME);
    edaAuditMessage.setType(data.getMetadata().getType());
    
    edaAuditMessage.setHotelCode(data.findValueInContext(HOTEL_CODE_KEY));
    edaAuditMessage.setStatusCode(response.getStatusCode().toString());
    
    edaAuditMessage.setCorrelationId(data.getMetadata().getCorrelationId());
    edaAuditMessage.setMessage(response.getHeaders().getFirst(AC_CORRELATION_ID));
    
    if (response.getStatusCodeValue() == SUCCESS_CODE) {
      edaAuditMessage.setStatusDesc(SUCCESS_STATUS_DESC);
      edaAuditMessage.setStatusMessage(SUCCESS_STATUS_MESG);
    } else {
      edaAuditMessage.setStatusDesc(FAILURE_STATUS_DESC);
      edaAuditMessage.setStatusMessage(FAILURE_STATUS_MESG);
    }
      
    return edaAuditRequest;
  }
}
