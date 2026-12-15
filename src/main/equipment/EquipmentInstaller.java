package equipment;

import equipment.api.EquipmentResource;
import equipment.application.*;
import equipment.domain.EquipmentRepository;
import equipment.infra.InMemoryEquipmentRepository;
import org.glassfish.jersey.server.ResourceConfig;

public class EquipmentInstaller {
    private final EquipmentRepository repository = new InMemoryEquipmentRepository();

    public EquipmentRepository repository() { return repository; }

    public void install(ResourceConfig resourceConfig) {
        EquipmentOutputMapper mapper = new EquipmentOutputMapper();
        resourceConfig.register(new EquipmentResource(
                new ListEquipmentUseCase(repository, mapper),
                new GetEquipmentUseCase(repository, mapper)));
    }
}
