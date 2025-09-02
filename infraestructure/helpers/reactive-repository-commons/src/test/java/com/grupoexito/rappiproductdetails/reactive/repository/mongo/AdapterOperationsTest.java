package com.grupoexito.rappiproductdetails.reactive.repository.mongo;

import com.grupoexito.rappiproductdetails.reactive.repository.mongo.testdata.DataEntity;
import com.grupoexito.rappiproductdetails.reactive.repository.mongo.testdata.DataRepository;
import com.grupoexito.rappiproductdetails.reactive.repository.mongo.testdata.DomainEntity;
import com.grupoexito.rappiproductdetails.reactive.repository.mongo.testdata.EntityRepositoryAdapter;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.reactivecommons.utils.ObjectMapper;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.Date;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;


@RunWith(MockitoJUnitRunner.class)
public class AdapterOperationsTest {

    @InjectMocks
    private EntityRepositoryAdapter adapter;

    @Mock
    private ObjectMapper mapper;

    @Mock
    private DataRepository dataRepository;

    private static final String NAME ="My Name";
    private final DomainEntity entity = DomainEntity.builder().id("01").name(NAME).size(42L).birthDate(new Date()).build();
    private final DataEntity data = DataEntity.builder().id("01").name(NAME).size(42L).birthDate(new Date()).build();

    @Before
    public void init() {
        adapter = new EntityRepositoryAdapter(dataRepository, mapper);
        when(mapper.map(any(), any())).thenReturn(entity);
    }

    @Test
    public void shouldSaveAndFind() {
        StepVerifier.create(adapter.save(entity)).verifyError();
    }

    @Test
    public void doQuery() {
        StepVerifier.create(adapter.doQuery(Mono.just(data))).verifyError();
    }

    @Test
    public void doQueryMany() {
        StepVerifier.create(adapter.doQueryMany(Flux.just(data))).verifyError();
    }

    @Test
    public void findById() {
        when(dataRepository.findById(anyString())).thenReturn(Mono.just(data));
        StepVerifier.create(adapter.findById("1")).verifyError();
    }

    @Test
    public void findByExample() {
        when(dataRepository.findAll(any())).thenReturn(Flux.just(data));
        StepVerifier.create(adapter.findByExample(entity)).verifyError();
    }
}
