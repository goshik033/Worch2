package com.worch.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "choice_option", uniqueConstraints = @UniqueConstraint(
        name = "uk_choice_position",
        columnNames = {"choice_id", "position"}
))

public class ChoiceOption {
    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "choice_id", nullable = false)
    private Choice choice;

    @Column(nullable = false, length = 1000)
    private String text;

    @Column(nullable = false)
    private int position;


}
