package br.com.juraxis.honorario.repository;

import br.com.juraxis.honorario.domain.TabelaHonorarioItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TabelaHonorarioItemRepository extends JpaRepository<TabelaHonorarioItem, UUID> {

    List<TabelaHonorarioItem> findByTabelaIdOrderByOrdem(UUID tabelaId);
}