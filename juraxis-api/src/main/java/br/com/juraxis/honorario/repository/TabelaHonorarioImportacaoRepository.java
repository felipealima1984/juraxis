package br.com.juraxis.honorario.repository;

import br.com.juraxis.honorario.domain.TabelaHonorarioImportacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TabelaHonorarioImportacaoRepository extends JpaRepository<TabelaHonorarioImportacao, UUID> {

    List<TabelaHonorarioImportacao> findByTenantIdOrderByCriadoEmDesc(UUID tenantId);
}