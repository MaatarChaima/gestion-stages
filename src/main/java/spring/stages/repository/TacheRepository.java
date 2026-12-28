package spring.stages.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Tache;

public interface TacheRepository extends JpaRepository<Tache, Long> {}
