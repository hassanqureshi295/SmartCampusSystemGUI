package gui.panels;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import main.CampusSystem;
import model.facility.Library;
import model.facility.Cafeteria;
import model.facility.Hostel;
import model.base.Facility;
import service.Permission;
import java.awt.*;

/**
 * Facility CRUD panel.
 * canEdit=true → Admin only.
 */
public class FacilityPanel extends JPanel {

    private final CampusSystem system;
    private final boolean canEdit;

    private JTextField idField, nameField, locationField, maintenanceField, extraField;
    private JLabel extraLabel;
    private JComboBox<String> typeCombo;
    private JButton addButton, deleteButton, refreshButton, toggleButton;
    private JTable table;
    private DefaultTableModel tableModel;

    public FacilityPanel(CampusSystem system, boolean canEdit) {
        this.system  = system;
        this.canEdit = canEdit;
        initComponents();
        buildLayout();
        loadData();
    }

    private void initComponents() {
        idField          = new JTextField(10);
        nameField        = new JTextField(10);
        locationField    = new JTextField(10);
        maintenanceField = new JTextField(10);
        extraField       = new JTextField(10);
        extraLabel       = new JLabel("Seating Capacity:");
        typeCombo        = new JComboBox<>(new String[]{"Library","Cafeteria","Hostel"});
        typeCombo.addActionListener(e ->
            extraLabel.setText("Hostel".equals(typeCombo.getSelectedItem()) ? "Total Rooms:" : "Seating Capacity:"));

        addButton     = new JButton("Add Facility");
        deleteButton  = new JButton("Delete Selected");
        refreshButton = new JButton("Refresh");
        toggleButton  = new JButton("Toggle Availability");

        addButton.setEnabled(canEdit); deleteButton.setEnabled(canEdit); toggleButton.setEnabled(canEdit);

        String[] cols = {"ID","Name","Location","Type","Status","Maintenance Cost","Op. Cost","Available"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        addButton.addActionListener(e -> addFacility());
        deleteButton.addActionListener(e -> deleteFacility());
        refreshButton.addActionListener(e -> loadData());
        toggleButton.addActionListener(e -> toggleAvailability());
    }

    private void buildLayout() {
        setLayout(new BorderLayout(8,8));
        setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JLabel title = new JLabel("Facility Management");
        title.setFont(title.getFont().deriveFont(Font.BOLD,16f));
        add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Add New Facility"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets=new Insets(3,5,3,5); g.fill=GridBagConstraints.HORIZONTAL;

        Object[][] rows = {
            {"Facility ID:",idField}, {"Name:",nameField}, {"Location:",locationField},
            {"Type:",typeCombo}, {"Maintenance Cost:",maintenanceField}
        };
        for (int i=0;i<rows.length;i++) {
            g.gridx=0;g.gridy=i;g.weightx=0; form.add(new JLabel((String)rows[i][0]),g);
            g.gridx=1;g.weightx=1;            form.add((Component)rows[i][1],g);
        }
        g.gridx=0;g.gridy=rows.length;g.weightx=0; form.add(extraLabel,g);
        g.gridx=1;g.weightx=1;                      form.add(extraField,g);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT,4,0));
        btnRow.add(addButton); btnRow.add(deleteButton); btnRow.add(toggleButton); btnRow.add(refreshButton);
        g.gridx=0;g.gridy=rows.length+1;g.gridwidth=2; form.add(btnRow,g);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("All Facilities"));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, form, scroll);
        split.setDividerLocation(260); split.setResizeWeight(0.4);
        add(split, BorderLayout.CENTER);
    }

    private void addFacility() {
        if (!system.getAccessManager().requirePermission(this, Permission.ADMIN_FACILITY)) return;
        try {
            String id=idField.getText().trim(), name=nameField.getText().trim(), loc=locationField.getText().trim();
            String type=(String)typeCombo.getSelectedItem();
            double mCost=Double.parseDouble(maintenanceField.getText().trim());
            int extra=Integer.parseInt(extraField.getText().trim());

            if(id.isEmpty()||name.isEmpty()){warn("ID and Name required.");return;}
            for(Facility f:system.getFacilityRepo().getAll()) if(f.getEntityId().equalsIgnoreCase(id)){warn("Duplicate ID.");return;}

            switch(type){
                case "Library":   system.getFacilityRepo().add(new Library(id,name,loc,"ACTIVE",mCost,0,true,extra)); break;
                case "Cafeteria": system.getFacilityRepo().add(new Cafeteria(id,name,loc,"ACTIVE",mCost,0,true,extra,150.0)); break;
                case "Hostel":    system.getFacilityRepo().add(new Hostel(id,name,loc,"ACTIVE",mCost,0,true,extra)); break;
            }
            clearFields(); loadData(); info(type+" added.");
        } catch(NumberFormatException ex){warn("Maintenance Cost and Capacity must be numbers.");}
    }

    private void deleteFacility() {
        if (!system.getAccessManager().requirePermission(this, Permission.ADMIN_FACILITY)) return;
        int row=table.getSelectedRow();
        if(row<0){warn("Select a facility.");return;}
        String id=(String)tableModel.getValueAt(row,0);
        for(Facility f:system.getFacilityRepo().getAll()){
            if(f.getEntityId().equals(id)){
                if(confirm("Delete "+f.getName()+"?")){
                    system.getFacilityRepo().remove(f); loadData(); info("Facility deleted.");
                }
                return;
            }
        }
    }

    private void toggleAvailability() {
        if (!system.getAccessManager().requirePermission(this, Permission.ADMIN_FACILITY)) return;
        int row=table.getSelectedRow();
        if(row<0){warn("Select a facility.");return;}
        String id=(String)tableModel.getValueAt(row,0);
        for(Facility f:system.getFacilityRepo().getAll()){
            if(f.getEntityId().equals(id)){
                f.setAvailability(!f.checkAvailability());
                f.updateStatus(f.checkAvailability()?"ACTIVE":"CLOSED");
                loadData(); return;
            }
        }
    }

    public void loadData() {
        tableModel.setRowCount(0);
        for(Facility f:system.getFacilityRepo().getAll()){
            tableModel.addRow(new Object[]{
                f.getEntityId(), f.getName(), f.getLocation(),
                f.getClass().getSimpleName(), f.getStatus(),
                String.format("%.2f",f.getMaintenanceCost()),
                String.format("%.2f",f.calculateOperationalCost()),
                f.checkAvailability()?"Yes":"No"
            });
        }
    }

    private void clearFields(){for(JTextField fi:new JTextField[]{idField,nameField,locationField,maintenanceField,extraField})fi.setText("");}
    private void warn(String m){JOptionPane.showMessageDialog(this,m,"Warning",JOptionPane.WARNING_MESSAGE);}
    private void info(String m){JOptionPane.showMessageDialog(this,m,"Info",JOptionPane.INFORMATION_MESSAGE);}
    private boolean confirm(String m){return JOptionPane.showConfirmDialog(this,m,"Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION;}
}
