package com.grupoexito.rappiproductdetails.reactive.repository.mongo.testdata;

import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Data
@Document
@Builder(toBuilder = true)
public class DataEntity {
    @Id
    private String id;
    private String name;
    private Date birthDate;
    private Long size;
}
