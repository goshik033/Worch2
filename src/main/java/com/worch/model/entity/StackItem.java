package com.worch.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Getter
@Setter
@AllArgsConstructor
@Builder
@NoArgsConstructor
@Table(name = "stack_item", uniqueConstraints = {
        @UniqueConstraint(
                name = "uk_stack_position",
                columnNames = {"stack_id", "position"}),
        @UniqueConstraint(
                name = "uk_stack_choice",
                columnNames = {"stack_id", "choice_id"})})
public class StackItem {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stack_id", nullable = false)
    private Stack stack;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "choice_id", nullable = false)
    private Choice choice;

    @Column(nullable = false)
    private int position;

}