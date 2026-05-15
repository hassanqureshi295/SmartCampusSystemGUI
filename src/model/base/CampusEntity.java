package model.base;

import java.io.Serializable;

public abstract class CampusEntity implements Serializable {
    protected String entityId;
    protected String name;
    protected String location;
    protected String status;

    protected static int totalEntities = 0;

    protected CampusEntity(String entityId, String name, String location, String status) {
        this.entityId = entityId;
        this.name     = name;
        this.location = location;
        this.status   = status;
        totalEntities++;
    }

    // ---- abstract ----
    public abstract double calculateOperationalCost();

    // ---- common getters ----
    public String getEntityId()  { return entityId; }
    public String getName()      { return name;     }
    public String getLocation()  { return location; }
    public String getStatus()    { return status;   }

    public void updateStatus(String status) { this.status = status; }

    public static int getTotalEntities()   { return totalEntities; }
    public static void decrementEntities() { if (totalEntities>0) totalEntities--; }

    @Override
    public String toString() {
        return entityId + " | " + name + " | " + location + " | " + status;
    }
}
