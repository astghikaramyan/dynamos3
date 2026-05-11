package com.xyz.offer.sync.batch.dynamoDao;

import java.util.Optional;

import org.socialsignin.spring.data.dynamodb.repository.EnableScan;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;

import com.xyz.offer.sync.kafka.model.offerReservation;
import com.xyz.offer.sync.kafka.model.offerReservationId;

@EnableScan
@Repository
@Component
public interface offerDynamoBatchDAO extends CrudRepository<offerReservation, offerReservationId> {
  Optional<offerReservation> findByPk(String pk);

  Optional<offerReservation> findByofferReservationId(offerReservationId offerReservationId);
}
