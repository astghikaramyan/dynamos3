package com.xyz.offer.sync.kafka.eda;

import java.util.Optional;
import java.util.function.Predicate;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.xyz.enterprise.eda.consumer.exception.InvalidDestinationListsException;
import com.xyz.enterprise.eda.consumer.model.EdaMessage;
import com.xyz.enterprise.eda.consumer.model.Metadata;

/**
 * Predicate to filter eda messages according to black/white destination lists rules
 */
@Component
@Profile("!dev")
public class DestinationPredicate implements Predicate<EdaMessage> {

  private static final String SOURCE_NAME = "AHP";
  private static final String TYPE_NAME = "synchronizeReservations";

  public DestinationPredicate() {
  }

  /**
   * Evaluates the predicate
   *
   * @param edaMessage message
   * @return true if right destination, otherwise false
   * @throws InvalidDestinationListsException if black/white lists contain a contradiction
   */
  @Override
  public boolean test(EdaMessage edaMessage) {
    Metadata metadata = Optional.ofNullable(edaMessage.getMetadata()).orElse(new Metadata());
    String type = metadata.getType();
    String source = metadata.getSource();

    if (TYPE_NAME.equalsIgnoreCase(type)) {
      return SOURCE_NAME.equalsIgnoreCase(source);
    }
    return false;
  }
}
