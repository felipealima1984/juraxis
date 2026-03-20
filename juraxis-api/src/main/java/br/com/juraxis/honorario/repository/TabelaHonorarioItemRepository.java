package br.com.juraxis.honorario.repository;

import br.com.juraxis.honorario.domain.TabelaHonorarioItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TabelaHonorarioItemRepository extends JpaRepository<TabelaHonorarioItem, UUID> {
    // Note que mudei para UUID para bater com sua Entity
    Optional<TabelaHonorarioItem> findByIdAndTabelaId(UUID id, UUID tabelaId);

    @Query("SELECT i FROM TabelaHonorarioItem i JOIN i.tabela t WHERE t.tenantId = :tenantId AND t.seccional = :seccional AND t.ativo = true")
    List<TabelaHonorarioItem> findByTenantIdAndSeccional(@Param("tenantId") UUID tenantId, @Param("seccional") String seccional);
}