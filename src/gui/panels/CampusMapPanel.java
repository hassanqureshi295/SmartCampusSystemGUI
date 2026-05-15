package gui.panels;

import javax.swing.*;
import main.CampusSystem;
import model.academic.Classroom;
import model.base.Facility;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Visual campus map drawn with Graphics2D.
 * Shows Classrooms and Facilities as colour-coded tiles.
 */
public class CampusMapPanel extends JPanel {

    private final CampusSystem system;

    private static final Color COLOR_ACTIVE   = new Color(102,187,106);
    private static final Color COLOR_INACTIVE = new Color(239,83,80);
    private static final Color COLOR_BUSY     = new Color(255,167,38);
    private static final Color COLOR_UNKNOWN  = new Color(158,158,158);

    private static final int CARD_W = 165;
    private static final int CARD_H = 72;
    private static final int PAD    = 20;
    private static final int GAP    = 14;
    private static final int COLS   = 4;

    private record Tile(String id, String name, String type, String status) {}

    public CampusMapPanel(CampusSystem system) {
        this.system = system;
        setBackground(new Color(245,247,250));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        List<Tile> rooms = new ArrayList<>();
        List<Tile> facs  = new ArrayList<>();

        for (Classroom cr : system.getClassroomRepo().getAll())
            rooms.add(new Tile(cr.getEntityId(), cr.getName(), cr.getRoomType(),
                    cr.isAvailable() ? "ACTIVE" : "BUSY"));

        for (Facility f : system.getFacilityRepo().getAll())
            facs.add(new Tile(f.getEntityId(), f.getName(), f.getClass().getSimpleName(),
                    f.checkAvailability() ? "ACTIVE" : "CLOSED"));

        int y = 60;
        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2.setColor(new Color(55,65,81));
        g2.drawString("Classrooms & Labs", PAD, y - 8);
        y = drawSection(g2, rooms, PAD, y) + 24;

        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2.setColor(new Color(55,65,81));
        g2.drawString("Facilities", PAD, y);
        y += 14;
        drawSection(g2, facs, PAD, y);

        drawLegend(g2);
    }

    private int drawSection(Graphics2D g2, List<Tile> tiles, int sx, int sy) {
        int col=0, x=sx, y=sy, maxY=sy;
        for (Tile t : tiles) {
            Color fill = color(t.status());
            g2.setColor(fill);
            g2.fillRoundRect(x,y,CARD_W,CARD_H,12,12);
            g2.setColor(fill.darker()); g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(x,y,CARD_W,CARD_H,12,12);

            // type small label
            g2.setColor(new Color(80,80,80)); g2.setFont(new Font("SansSerif",Font.PLAIN,10));
            g2.drawString(t.type(), x+8, y+14);

            // id badge top-right
            g2.setColor(fill.darker().darker());
            String idStr = t.id();
            g2.drawString(idStr, x+CARD_W-g2.getFontMetrics().stringWidth(idStr)-6, y+14);

            // name
            g2.setColor(Color.BLACK); g2.setFont(new Font("SansSerif",Font.BOLD,13));
            g2.drawString(trunc(t.name(),20), x+8, y+36);

            // status pill
            g2.setColor(fill.darker()); g2.setFont(new Font("SansSerif",Font.PLAIN,10));
            g2.drawString(t.status(), x+8, y+56);

            maxY=Math.max(maxY,y+CARD_H);
            if(++col>=COLS){col=0;x=sx;y+=CARD_H+GAP;}else x+=CARD_W+GAP;
        }
        if(col>0) maxY=Math.max(maxY,y+CARD_H);
        return maxY+10;
    }

    private Color color(String s) {
        if (s==null) return COLOR_UNKNOWN;
        return switch (s.toUpperCase()) {
            case "ACTIVE"               -> COLOR_ACTIVE;
            case "INACTIVE","CLOSED"    -> COLOR_INACTIVE;
            case "BUSY","EMERGENCY"     -> COLOR_BUSY;
            default                     -> COLOR_UNKNOWN;
        };
    }

    private void drawLegend(Graphics2D g2) {
        int lx=getWidth()-185, ly=10;
        g2.setColor(new Color(240,240,250)); g2.fillRoundRect(lx,ly,170,84,8,8);
        g2.setColor(new Color(180,180,200)); g2.drawRoundRect(lx,ly,170,84,8,8);
        g2.setFont(new Font("SansSerif",Font.BOLD,11)); g2.setColor(Color.DARK_GRAY);
        g2.drawString("Legend", lx+8, ly+15);
        row(g2,COLOR_ACTIVE,  "Active",            lx+8,ly+31);
        row(g2,COLOR_BUSY,    "Busy / Emergency",  lx+8,ly+47);
        row(g2,COLOR_INACTIVE,"Closed / Inactive", lx+8,ly+63);
        row(g2,COLOR_UNKNOWN, "Unknown",            lx+8,ly+79);
    }

    private void row(Graphics2D g2, Color c, String l, int x, int y) {
        g2.setColor(c); g2.fillRoundRect(x,y-9,14,10,4,4);
        g2.setColor(Color.DARK_GRAY); g2.setFont(new Font("SansSerif",Font.PLAIN,11));
        g2.drawString(l, x+18, y);
    }

    private String trunc(String s, int max) {
        if (s==null) return "";
        return s.length()>max ? s.substring(0,max-1)+"…" : s;
    }

    @Override
    public Dimension getPreferredSize() {
        int tiles = system.getClassroomRepo().size() + system.getFacilityRepo().size();
        int rows  = (int) Math.ceil(tiles / (double) COLS);
        int h     = 80 + rows * (CARD_H + GAP) + 160;
        return new Dimension(700, Math.max(h, 420));
    }
}
