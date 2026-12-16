package workhub.service;

import java.util.List;
import workhub.entity.Plant;

public interface IPlantService {
    Plant getPlantById(int id);
    List<Plant> getAllPlants();
    Plant addPlant(Plant item);
    void updatePlant(Plant item);
    void deletePlant(int id);
}
