package com.worch.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
public class GroupResponse {

    private UUID id;

    private String name;

    private UUID ownerId;

    private OffsetDateTime createdAt;
}