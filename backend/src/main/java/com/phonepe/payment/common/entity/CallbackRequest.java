
package com.phonepe.payment.common.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "phonepe_callback_request")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CallbackRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Response is required")
    @Column(columnDefinition = "TEXT")
    private String response;

    private String xVerifyHeader;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    private Boolean xVerifyValid;

    private String errorMessage;
}
