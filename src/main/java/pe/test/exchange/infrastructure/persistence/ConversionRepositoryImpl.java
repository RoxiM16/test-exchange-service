package pe.test.exchange.infrastructure.persistence;

import org.springframework.stereotype.Repository;
import pe.test.exchange.domain.model.Conversion;
import pe.test.exchange.domain.repository.ConversionRepository;

@Repository
public class ConversionRepositoryImpl
        implements ConversionRepository {

    private final JpaConversionRepository jpaRepository;

    public ConversionRepositoryImpl(
            JpaConversionRepository jpaRepository) {

        this.jpaRepository = jpaRepository;
    }

    @Override
    public Conversion save(Conversion conversion) {

        return jpaRepository.save(conversion);
    }
}