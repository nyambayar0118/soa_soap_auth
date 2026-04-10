package mn.icsi437.soap.auth.repository;

import mn.icsi437.soap.auth.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repository interface for generating the database CRUD operations automatically via JPA
 */
public interface UserRepository extends JpaRepository<User, Long> {

	/**
	 * Custom method for getting user info via the username
	 * @param username The username of the user that will be queried
	 * @return User model object found
	 */
    Optional<User> findByUsername(String username);

    /**
     * Custom method for getting user info via the email
     * @param email The email of the user that will be queried
     * @return User model object found
     */
    Optional<User> findByEmail(String email);
}