package com.dogarmy;

public enum DogCommand {
    SIT, STAND, ATTACK, RECALL;

    public static DogCommand byId(int id) {
        DogCommand[] v = values();
        return id >= 0 && id < v.length ? v[id] : null;
    }
}
