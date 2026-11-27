package com.example.auth_server.user.entity;

import com.example.auth_server.user.enums.RoleName;
import jakarta.persistence.*;
import lombok.*;

/**
 * @author Anish Shrestha
 * @version 1.0.0
 * @since 10/9/26
 */
@Entity
@Table(name = "roles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true, length = 30)
    private RoleName name;
}
