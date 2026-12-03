package com.neurokore.bootcamp.elias.beer.service;

import com.neurokore.bootcamp.elias.beer.dtos.BeerDTO;
import com.neurokore.bootcamp.elias.beer.entities.BeerEntity;
import com.neurokore.bootcamp.elias.beer.repository.BeerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Implementación de {@link BeerService} sobre {@link BeerRepository}.
 *
 * <p>Solo {@code save} está implementado; el resto de operaciones están pendientes.</p>
 *
 * @author NeuroKore
 */
@Service
public class BeerServiceImpl implements BeerService {

    private final BeerRepository beerRepository;

    /**
     * Construye el servicio con sus dependencias.
     *
     * @param beerRepository repositorio de cervezas {@link BeerRepository}
     */
    public BeerServiceImpl(BeerRepository beerRepository) {
        this.beerRepository = beerRepository;
    }

    /**
     * Registra una cerveza persistiendo su entidad {@link BeerEntity}.
     *
     * @param beerDTO datos de la cerveza {@link BeerDTO}
     * @return la cerveza registrada {@link BeerDTO}
     */
    @Override
    public BeerDTO save(BeerDTO beerDTO) {
        BeerEntity entitySaved = beerRepository.save(toEntity(beerDTO));
        return toDTO(entitySaved);
    }

    /**
     * Convierte un {@link BeerDTO} en su {@link BeerEntity}.
     *
     * @param dto DTO de origen
     * @return entidad con los datos del DTO
     */
    private BeerEntity toEntity(BeerDTO dto) {
        BeerEntity entity = new BeerEntity();
        entity.setId(dto.getId());
        entity.setBrand(dto.getBrand());
        entity.setCompany(dto.getCompany());
        entity.setType(dto.getType());
        entity.setColor(dto.getColor());
        entity.setMililiters(dto.getMililiters());
        entity.setAbv(dto.getAbv());
        entity.setFlavour(dto.getFlavour());
        entity.setOlor(dto.getOlor());
        entity.setPaisDeOrigen(dto.getPaisOrigen());
        return entity;
    }

    /**
     * Convierte una {@link BeerEntity} en su {@link BeerDTO}.
     *
     * @param entity entidad de origen
     * @return DTO con los datos de la entidad
     */
    private BeerDTO toDTO(BeerEntity entity) {
        BeerDTO dto = new BeerDTO();
        dto.setId(entity.getId());
        dto.setBrand(entity.getBrand());
        dto.setCompany(entity.getCompany());
        dto.setType(entity.getType());
        dto.setColor(entity.getColor());
        dto.setMililiters(entity.getMililiters());
        dto.setAbv(entity.getAbv());
        dto.setFlavour(entity.getFlavour());
        dto.setOlor(entity.getOlor());
        dto.setPaisOrigen(entity.getPaisDeOrigen());
        return dto;
    }

    /**
     * Actualiza una cerveza. Pendiente de implementar: retorna {@code null}.
     *
     * @param beerDTO datos actualizados {@link BeerDTO}
     * @return {@code null} hasta que se implemente
     */
    @Override
    public BeerDTO update(BeerDTO beerDTO) {
        return null;
    }

    /**
     * Elimina una cerveza. Pendiente de implementar: retorna {@code null}.
     *
     * @param beerDTO cerveza a eliminar {@link BeerDTO}
     * @return {@code null} hasta que se implemente
     */
    @Override
    public BeerDTO delete(BeerDTO beerDTO) {
        return null;
    }

    /**
     * Obtiene todas las cervezas. Pendiente de implementar: retorna lista vacía.
     *
     * @return lista vacía hasta que se implemente
     */
    @Override
    public List<BeerDTO> findAll() {
        return List.of();
    }

    /**
     * Obtiene una cerveza por identificador. Pendiente de implementar: retorna {@code null}.
     *
     * @param id identificador de la cerveza
     * @return {@code null} hasta que se implemente
     */
    @Override
    public BeerDTO findById(long id) {
        return null;
    }
}
