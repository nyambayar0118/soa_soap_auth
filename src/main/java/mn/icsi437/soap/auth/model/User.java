package mn.icsi437.soap.auth.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
/**
 * Model class for the registered user
 */
public class User {

    @Id
    /**
     * ID number of the user data
     */
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    /**
     * Username of the registered user
     */
    private String username;

    @Column(nullable = false)
    /**
     * Password of the registered user
     */
    private String password;

    @Column(nullable = false, unique = true)
    /**
     * Email of the registered user
     */
    private String email;

    @Column(nullable = false)
    /**
     * Access role of the registered user
     */
    private String role; // ROLE_USER or ROLE_ADMIN
}