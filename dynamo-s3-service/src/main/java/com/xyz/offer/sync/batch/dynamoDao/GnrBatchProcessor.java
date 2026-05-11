package com.xyz.offer.sync.batch.dynamoDao;

import java.util.Optional;

import org.socialsignin.spring.data.dynamodb.repository.EnableScan;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.xyz.offer.sync.batch.model.offerReservationBatchEntity;
import com.xyz.offer.sync.batch.model.offerReservationBatchIdEntity;

@EnableScan
@Repository
public interface offerBatchProcessor extends CrudRepository<offerReservationBatchEntity, offerReservationBatchIdEntity> {
  Optional<offerReservationBatchEntity> findByPk(String pk);

  Optional<offerReservationBatchEntity> findByofferReservationBatchIdEntity(
      offerReservationBatchIdEntity offerReservationBatchIdEntity);
}
