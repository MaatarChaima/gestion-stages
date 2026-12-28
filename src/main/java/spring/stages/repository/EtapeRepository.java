package spring.stages.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Etape;

public interface EtapeRepository extends JpaRepository<Etape, Long> {}
