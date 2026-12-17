package com.campuspulse.repository;

import com.campuspulse.model.Role;
import com.campuspulse.model.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Spring Data writes the SQL for us from the method names.
 * Example: findByEmailIgnoreCase -> SELECT * FROM users WHERE LOWER(email) = LOWER(?)
 */
public interface UserRepository extends JpaRepository<User, Long> {

	Optional<User> findByEmailIgnoreCase(String email);

	boolean existsByEmailIgnoreCase(String email);

	boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

	long countByRole(Role role);

	@Query("""
			select u from User u
			where lower(u.fullName) like lower(concat('%', :q, '%'))
			   or lower(u.email) like lower(concat('%', :q, '%'))
			   or lower(u.department) like lower(concat('%', :q, '%'))
			   or u.role = :role
			""")
	List<User> search(@Param("q") String q, @Param("role") Role role);
}
