package com.grupoexito.rappiproductdetails.reactive.repository.mongo.testdata;

import org.springframework.data.repository.query.ReactiveQueryByExampleExecutor;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface DataRepository extends ReactiveCrudRepository<DataEntity, String>, ReactiveQueryByExampleExecutor<DataEntity> {
}
