/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ui.components;

import domain.Usluga;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/**
 *
 * @author PC
 */
public class UslugeTableModel extends AbstractTableModel {

    private List<Usluga> usluge;
    private String[] columnNames = {"ID", "Naziv", "Opis", "Procenjeno trajanje", "Napomena za pacijenta"};
    private Class[] columnClasses = {Long.class, String.class, String.class, Integer.class, String.class};

    public UslugeTableModel(List<Usluga> usluge) {
        this.usluge = usluge;
    }
    
    
    
    @Override
    public int getRowCount() {
        return usluge.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Usluga usluga = usluge.get(rowIndex);
        return switch(columnIndex){
            case 0 -> usluga.getIdUsluge();
            case 1 -> usluga.getNaziv();
            case 2 -> usluga.getOpis();
            case 3 -> usluga.getProcenjenoTrajanje();
            case 4 -> usluga.getNapomenaZaPacijenta();
            default -> "n/a";
        };
    }

    @Override
    public String getColumnName(int column) {
        return columnNames[column]; // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return columnClasses[columnIndex]; // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return !(columnIndex == 0);
    }

    @Override
    public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
        Usluga usluga = usluge.get(rowIndex);
        switch(columnIndex){
            case 1: 
                usluga.setNaziv((String) aValue);
                break;
            case 2: 
                usluga.setOpis((String) aValue);
                break;
            case 3: 
                usluga.setProcenjenoTrajanje((Integer)aValue);
                break;
            case 4: 
                usluga.setNapomenaZaPacijenta((String) aValue);
                break;
            default:
                throw new AssertionError();
        }
    }
    
    public Usluga getRow(int row){
        return usluge.get(row);
    }
    
    
}
