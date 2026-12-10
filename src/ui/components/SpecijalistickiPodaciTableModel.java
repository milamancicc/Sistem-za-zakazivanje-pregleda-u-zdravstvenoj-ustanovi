/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ui.components;

import domain.SpecijalistickiPodaci;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;
import javax.swing.table.AbstractTableModel;
import logic.Controller;

/**
 *
 * @author PC
 */
public class SpecijalistickiPodaciTableModel extends AbstractTableModel{

    private List<SpecijalistickiPodaci> podaci;
    private String[] columnNames = {"Naziv", "Opis", "Godina postizanja"};
    private Class[] columnClasses = {String.class, String.class, Integer.class};

    public SpecijalistickiPodaciTableModel(List<SpecijalistickiPodaci> podaci) {
        this.podaci = podaci;
    }
    
    
    
    @Override
    public int getRowCount() {
        return podaci.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        SpecijalistickiPodaci sp = podaci.get(rowIndex);
        return switch(columnIndex){
            case 0 -> sp.getSpecijalizacija().getNaziv();
            case 1 -> sp.getSpecijalizacija().getOpis();
            case 2 -> sp.getGodinaPostizanja();
            default -> "n/a";
        };
    }

    @Override
    public String getColumnName(int column) {
        return columnNames[column];
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return columnClasses[columnIndex];
    }
    
    public SpecijalistickiPodaci getSP(int row){
        return podaci.get(row);
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return columnIndex == 2;
    }
    
    

    @Override
    public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
        if(aValue == null){
            JOptionPane.showMessageDialog(null, "Niste upisali vrednost", "Greška", JOptionPane.ERROR_MESSAGE);
            return;
        }
        SpecijalistickiPodaci sp = podaci.get(rowIndex);
        int staraVr = sp.getGodinaPostizanja();
        switch (columnIndex) {
            case 2:
                sp.setGodinaPostizanja((int) aValue);
            {
                try {
                    Controller.getInstance().promeniSpecijalistickiPodaci(sp);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
                    sp.setGodinaPostizanja(staraVr);
                }
            }
                break;

            default:
                throw new AssertionError();
        }
        
        
    }
    
    
    
}
