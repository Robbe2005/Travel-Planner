package be.uantwerpen.sd.project;

public interface Observer {
    void update(String event, Object payload);
}