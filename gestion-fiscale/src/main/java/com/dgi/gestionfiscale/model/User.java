package com.dgi.gestionfiscale.model;

import jakarta.persistence.*;
import lombok.*; // Import spécifique pour éviter @Data

// Spring Security
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;

@Entity
@Table(name = "user")
// Utilisation d'annotations Lombok spécifiques pour éviter @Data à cause de passwordHash dans toString()
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"passwordHash", "role"})
@EqualsAndHashCode(exclude = {"passwordHash", "role"})
@EntityListeners(AuditingEntityListener.class)
public class User implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Integer userId;

    @Column(name = "username", unique = true, nullable = false, length = 50)
    private String username;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @ManyToOne(fetch = FetchType.EAGER) 
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    @Column(name = "first_name", length = 100)
    private String firstName;

    @Column(name = "last_name", length = 100)
    private String lastName;

    @Column(name = "email", unique = true, nullable = false, length = 100)
    private String email;

    // Champ pour UserDetails
    @Column(name = "enabled", nullable = false)
    private boolean enabled = true;

    @Column(name = "account_expired", nullable = false)
    private boolean accountExpired = false;

    @Column(name = "account_locked", nullable = false)
    private boolean accountLocked = false;

    @Column(name = "credentials_expired", nullable = false)
    private boolean credentialsExpired = false;

    // --- Champs d'Audit ---
    @CreatedDate
    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @LastModifiedDate
    @Column(name = "date_modification", nullable = false)
    private LocalDateTime dateModification;

    // Pour @PreAuthorize
    // MappedBy indique que la relation est gérée par le champ 'user' dans l'entité TaxPayer
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private TaxPayer taxPayer;

    // --- Implémentation des méthodes de UserDetails ---

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if (this.role == null) {
            return Collections.emptyList();
        }
        // Convention Spring Security: les noms de rôles commencent souvent par "ROLE_"
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + this.role.getRoleName().toUpperCase()));
    }

    @Override
    public String getPassword() {
        // Cette méthode est requise par UserDetails et doit retourner le mot de passe haché
        return this.passwordHash;
    }

    @Override
    public String getUsername() {
        // Cette méthode est requise par UserDetails et doit retourner le nom d'utilisateur utilisé pour l'authentification
        return this.username;
    }

    @Override
    public boolean isAccountNonExpired() {
        // Indique si le compte de l'utilisateur n'a pas expiré.
        // Retourne true si vous ne gérez pas l'expiration des comptes.
        return !this.accountExpired;
    }

    @Override
    public boolean isAccountNonLocked() {
        // Indique si l'utilisateur n'est pas verrouillé.
        // Retourne true si vous ne gérez pas le verrouillage des comptes.
        return !this.accountLocked;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        // Indique si les identifiants (mot de passe) n'ont pas expiré.
        // Retourne true si vous ne gérez pas l'expiration des identifiants.
        return !this.credentialsExpired;
    }

    @Override
    public boolean isEnabled() {
        // Indique si l'utilisateur est activé ou désactivé.
        // Utilise le champ 'enabled' que nous venons d'ajouter.
        return this.enabled;
    }

    // Optionnel : Getteur pour le nom du rôle
    public String getRoleName() {
        return this.role != null ? this.role.getRoleName() : null;
    }
}