package br.com.juraxis.honorario.repository;

import br.com.juraxis.honorario.domain.TabelaHonorario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface TabelaHonorarioRepository extends JpaRepository<TabelaHonorario, UUID> {

    Optional<TabelaHonorario> findByTenantIdAndAtivoTrue(UUID tenantId);

    Optional<TabelaHonorario> findByTenantIdAndSeccionalAndAtivoTrue(UUID tenantId, String seccional);
}