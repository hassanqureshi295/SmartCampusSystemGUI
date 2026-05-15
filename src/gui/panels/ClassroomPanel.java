package gui.panels;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import main.CampusSystem;
import model.academic.Classroom;
import service.Permission;
import java.awt.*;

/**
 * NEW: CRUD panel for Classrooms (Admin only).
 * Shows all rooms, allows adding, deleting, and marking rooms available/unavailable.
 */
public class ClassroomPanel extends JPanel {

    private final CampusSystem system;
    private final boolean canEdit;

    private JTextField idField, nameField, locationField, capacityField, costField;
    private JComboBox<String> typeCombo;
    private JButton addButton, deleteButton, refreshButton, toggleButton;
    private JTable table;
    private DefaultTableModel tableModel;

    public ClassroomPanel(CampusSystem system, boolean canEdit) {
        this.system  = system;
        this.canEdit = canEdit;
        initComponents();
        buildLayout();
        loadData();
    }

    private void initComponents() {
        idField       = new JTextField(10);
        nameField     = new JTextField(10);
        locationField = new JTextField(10);
        capacityField = new JTextField(10);
        costField     = new JTextField(10);
        typeCombo     = new JComboBox<>(new String[]{"Lecture Room","Computer Lab","Classroom","Seminar Hall"});

        addButton     = new JButton("Add Classroom");
        deleteButton  = new JButton("Delete Selected");
        refreshButton = new JButton("Refresh");
        toggleButton  = new JButton("Toggle Availability");

        addButton.setEnabled(canEdit); deleteButton.setEnabled(canEdit); toggleButton.setEnabled(canEdit);

        String[] cols = {"ID","Name","Location","Type","Capacity","Equipment Cost","Available","Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        addButton.addActionListener(e -> addClassroom());
        deleteButton.addActionListener(e -> deleteClassroom());
        refreshButton.addActionListener(e -> loadData());
        toggleButton.addActionListener(e -> toggleAvailability());
    }

    private void buildLayout() {
        setLayout(new BorderLayout(8,8));
        setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JLabel title = new JLabel("Classroom Management");
        title.setFont(title.getFont().deriveFont(Font.BOLD,16f));
        add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Add New Classroom"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets=new Insets(3,5,3,5); g.fill=GridBagConstraints.HORIZONTAL;

        String[] lbl = {"Room ID:","Name:","Location:","Type:","Capacity:","Equipment Cost:"};
        Object[] cmp = {idField,nameField,locationField,typeCombo,capacityField,costField};
        for (int i=0;i<lbl.length;i++){
            g.gridx=0;g.gridy=i;g.weightx=0; form.add(new JLabel(lbl[i]),g);
            g.gridx=1;g.weightx=1;            form.add((Component)cmp[i],g);
        }
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT,4,0));
        btnRow.add(addButton); btnRow.add(deleteButton); btnRow.add(toggleButton); btnRow.add(refreshButton);
        g.gridx=0;g.gridy=lbl.length;g.gridwidth=2; form.add(btnRow,g);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("All Classrooms"));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, form, scroll);
        split.setDividerLocation(240); split.setResizeWeight(0.35);
        add(split, BorderLayout.CENTER);
    }

    private void addClassroom() {
        if (!system.getAccessManager().requirePermission(this, Permission.ADMIN_CLASSROOM)) return;
        try {
            String id=idField.getText().trim(), name=nameField.getText().trim(), loc=locationField.getText().trim();
            String type=(String)typeCombo.getSelectedItem();
            int cap=Integer.parseInt(capacityField.getText().trim());
            double cost=Double.parseDouble(costField.getText().trim());
            if(id.isEmpty()||name.isEmpty()){warn("ID and Name required.");return;}
            for(Classroom r:system.getClassroomRepo().getAll()) if(r.getEntityId().equalsIgnoreCase(id)){warn("Duplicate ID.");return;}
            system.getClassroomRepo().add(new Classroom(id,name,loc,"ACTIVE",30,2,cost,cap,type));
            clearFields(); loadData(); info("Classroom added.");
        } catch(NumberFormatException ex){warn("Capacity and Cost must be numbers.");}
    }

    private void deleteClassroom() {
        if (!system.getAccessManager().requirePermission(this, Permission.ADMIN_CLASSROOM)) return;
        int row=table.getSelectedRow();
        if(row<0){warn("Select a classroom.");return;}
        String id=(String)tableModel.getValueAt(row,0);
        for(Classroom r:system.getClassroomRepo().getAll()){
            if(r.getEntityId().equals(id)){
                if(r.getCurrentCourse()!=null){warn("Room is in use by a course. Free it first.");return;}
                if(confirm("Delete "+r.getName()+"?")){
                    system.getClassroomRepo().remove(r); loadData(); info("Classroom deleted.");
                }
                return;
            }
        }
    }

    private void toggleAvailability() {
        if (!system.getAccessManager().requirePermission(this, Permission.ADMIN_CLASSROOM)) return;
        int row=table.getSelectedRow();
        if(row<0){warn("Select a classroom.");return;}
        String id=(String)tableModel.getValueAt(row,0);
        for(Classroom r:system.getClassroomRepo().getAll()){
            if(r.getEntityId().equals(id)){
                if (r.isAvailable()) {
                    if (r.getCurrentCourse() != null && system.getScheduler() != null) {
                        system.getScheduler().handleClassroomFailure(r);
                    } else {
                        r.markUnavailable();
                        r.updateStatus("INACTIVE");
                    }
                } else {
                    r.markAvailable();
                    r.updateStatus("ACTIVE");
                }
                loadData();
                return;
            }
        }
    }

    public void loadData() {
        tableModel.setRowCount(0);
        for(Classroom r:system.getClassroomRepo().getAll()){
            tableModel.addRow(new Object[]{
                r.getEntityId(), r.getName(), r.getLocation(),
                r.getRoomType(), r.getCapacity(),
                String.format("%.0f",r.getEquipmentCost()),
                r.isAvailable()?"Yes":"No",
                r.getStatus()
            });
        }
    }

    private void clearFields(){for(JTextField f:new JTextField[]{idField,nameField,locationField,capacityField,costField})f.setText("");}
    private void warn(String m){JOptionPane.showMessageDialog(this,m,"Warning",JOptionPane.WARNING_MESSAGE);}
    private void info(String m){JOptionPane.showMessageDialog(this,m,"Info",JOptionPane.INFORMATION_MESSAGE);}
    private boolean confirm(String m){return JOptionPane.showConfirmDialog(this,m,"Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION;}
}
