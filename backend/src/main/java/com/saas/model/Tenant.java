package com.saas.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import java.time.LocalDateTime;
import java.util.Map;

@Document(collection = "tenants")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Tenant {

    @Id
    private String id;

    @Indexed(unique = true)
    private String name;

    @Indexed(unique = true)
    private String slug;

    private String plan;

    @Builder.Default
    private boolean active = true;

    private Map<String, Object> settings;

    private int maxUsers;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
