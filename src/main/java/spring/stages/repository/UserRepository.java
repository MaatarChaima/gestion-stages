package spring.stages.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.User;

public interface UserRepository extends JpaRepository<User, String> {}
