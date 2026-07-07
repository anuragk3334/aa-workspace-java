package com.example.demo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Enables JPA auditing so {@code @CreatedDate} / {@code @LastModifiedDate} fields
 * (e.g. on {@link com.example.demo.entity.Student}) are populated automatically.
 */
@Configuration
@EnableJpaAuditing
public class JpaConfig {
}
