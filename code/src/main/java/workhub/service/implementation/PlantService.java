package workhub.service.implementation;

import workhub.dao.*;
import workhub.service.*;

import java.util.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import workhub.entity.*;
import workhub.exception.*;

public class PlantService extends Service<Plant> implements IPlantService {

    public PlantService(Store<Plant> store) {
        super(store, "Plant");
    }

    public Plant getPlantById(int id) {
        return find(id);
    }

    public List<Plant> getAllPlants() {
        return store.all();
    }

    public Plant addPlant(Plant item) {
        item.setId(0);
        return add(item);
    }

    public void updatePlant(Plant item) {
        update(item);
    }

    public void deletePlant(int id) {
        delete(id);
    }


}
