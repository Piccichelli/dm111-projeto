package br.inatel.pos.dm111.vfp.persistance.promotion;

import br.inatel.pos.dm111.vfp.persistance.ValeFoodRepository;

import java.util.List;
import java.util.concurrent.ExecutionException;

public interface PromotionRepository extends ValeFoodRepository<Promotion> {
    List<Promotion> getByCategory(String category) throws ExecutionException, InterruptedException;
}
