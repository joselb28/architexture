package equipment.application;

import equipment.domain.EquipmentRepository;

import java.util.List;

public class ListEquipmentUseCase {
    private final EquipmentRepository repository;
    private final EquipmentOutputMapper mapper;

    public ListEquipmentUseCase(EquipmentRepository repository, EquipmentOutputMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public List<EquipmentOutput> execute() {
        return repository.findAll().stream().map(mapper::toOutput).toList();
    }
}
