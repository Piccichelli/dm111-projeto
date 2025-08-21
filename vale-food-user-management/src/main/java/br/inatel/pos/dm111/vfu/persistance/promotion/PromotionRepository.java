package br.inatel.pos.dm111.vfu.persistance.promotion;

import br.inatel.pos.dm111.vfu.persistance.ValeFoodRepository;

import java.util.List;
import java.util.concurrent.ExecutionException;

public interface PromotionRepository extends ValeFoodRepository<Promotion> {
    List<Promotion> getByCategory(String category) throws ExecutionException, InterruptedException;
}
