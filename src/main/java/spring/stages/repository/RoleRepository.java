package spring.stages.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Role;

public interface RoleRepository extends JpaRepository<Role, String> {}
