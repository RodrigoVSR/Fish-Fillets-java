package interfaces;

public interface Weightable {
    enum Weight { LIGHT, HEAVY}
    Weight getWeight();
}
