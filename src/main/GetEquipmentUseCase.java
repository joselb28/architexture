package equipment.application;

import equipment.domain.EquipmentRepository;
import shared.domain.DomainException;

public class GetEquipmentUseCase {
    private final EquipmentRepository repository;
    private final EquipmentOutputMapper mapper;

    public GetEquipmentUseCase(EquipmentRepository repository, EquipmentOutputMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public EquipmentOutput execute(GetEquipmentQuery query) {
        return repository.findById(query.equipmentId())
                .map(mapper::toOutput)
                .orElseThrow(() -> DomainException.notFound("EQUIPMENT_NOT_FOUND",
                        "L'équipement " + query.equipmentId() + " n'existe pas."));
    }
}
