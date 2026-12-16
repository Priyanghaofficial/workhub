package workhub.entity;

public class Plant extends Entity {
    private String plantName;
    private String city;

    public Plant() {
    }

    public Plant(int id, String plantName, String city) {
        setId(id);
        setPlantName(plantName);
        setCity(city);
    }

    public int getPlantId() {
        return getId();
    }

    public void setPlantId(int id) {
        setId(id);
    }

    public String getPlantName() {
        return plantName;
    }

    public void setPlantName(String plantName) {
        this.plantName = plantName;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    @Override
    public String toString() {
        return "Plant #" + getId() + " | plantName=" + plantName + " | city=" + city;
    }
}
