
package com.pragma.traceability.mongo.collection;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;

@Document(collection = "traceability")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class TraceabilityCollection {

    @Id
    private String id;
    @Field("id_pedido")
    private Long orderId;
    @Field("id_cliente")
    private Long clientId;
    @Field("correo_cliente")
    private String clientEmail;
    @Field("fecha")
    private Instant date;
    @Field("estado_anterior")
    private String previousStatus;
    @Field("estado_nuevo")
    private String newStatus;
    @Field("id_empleado")
    private Long employeeId;
    @Field("correo_empleado")
    private String employeeEmail;
}
