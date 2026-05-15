package service;

import interfaces.Reportable;
import java.util.ArrayList;

public class ReportManager {

    private ArrayList<Reportable> items = new ArrayList<>();

    public void addItems(Reportable r){
        items.add(r);
    }

    public void generateAllReports(){
        for(Reportable r : items){
            r.generateReport();
        }
    }

    public void clearReports(){
        items.clear();
    }
}