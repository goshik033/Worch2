package com.worch.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.OffsetDateTime;
import java.util.Set;
import java.util.UUID;

@NamedEntityGraph(
        name = "channelWithMembers",
        attributeNodes = @NamedAttributeNode(value = "members",
                subgraph = "membersWithUserAndRole"),
        subgraphs = @NamedSubgraph(
                name = "membersWithUserAndRole",
                attributeNodes = {@NamedAttributeNode("user"), @NamedAttributeNode("role")}
        )
)
@Entity
@Table(name = "channel")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Channel {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 1000)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Column(name = "is_private", nullable = false)
    private boolean isPrivate;

    private String password;

    @Column(name = "age_restricted", nullable = false)
    private boolean ageRestricted;

    @OneToMany(mappedBy = "channel", cascade = CascadeType.ALL)
    private Set<ChannelUser> members;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;
}

