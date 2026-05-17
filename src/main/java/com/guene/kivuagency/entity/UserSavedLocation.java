package com.guene.kivuagency.entity;

import com.guene.kivuagency.enums.SavedLocationType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserSavedLocation {
    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private UserEntity userEntity;

    @ManyToOne @JoinColumn(name = "location_id")
    private Location location;

    private String label;

    @Enumerated(EnumType.STRING)
    private SavedLocationType type;

    private LocalDateTime lastUsed;

}
