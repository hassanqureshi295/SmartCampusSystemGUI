package service;

import model.service.TransportService;

public class TransportManager {

    public boolean addRoute(TransportService service, String route) {

        if (service == null || route == null || route.isEmpty()) {
            System.out.println("Invalid input");
            return false;
        }

        service.addRoute(route);
        return true;
    }

    public boolean removeRoute(TransportService service, String route) {

        if (service == null || route == null || route.isEmpty()) {
            System.out.println("Invalid input");
            return false;
        }

        service.removeRoute(route);
        return true;
    }

    public void startService(TransportService service) {

        if (service != null) {
            service.startService();
        }
    }

    public void stopService(TransportService service) {

        if (service != null) {
            service.stopService();
        }
    }

    public String getSchedule(TransportService service) {

        if (service != null) {
            service.generateSchedule();
        }

        return "Service is null";
    }

    public void displayDetails(TransportService service) {

        if (service != null) {
            System.out.println(service.toString());
        }
    }
}