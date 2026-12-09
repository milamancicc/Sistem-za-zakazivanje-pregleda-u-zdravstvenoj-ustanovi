/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ui.components;

import domain.Specijalizacija;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/**
 *
 * @author PC
 */
public class SpecijalizacijeTableModel extends AbstractTableModel {

    private List<Specijalizacija> specijalizacije;
    private String[] columnNames = {"ID", "Naziv", "Opis"};
    private Class[] columnClasses = {Long.class, String.class, String.class};

    public SpecijalizacijeTableModel(List<Specijalizacija> specijalizacije) {
        this.specijalizacije = specijalizacije;
    }
    
    
    
    @Override
    public int getRowCount() {
        return specijalizacije.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Specijalizacija specijalizacija = specijalizacije.get(rowIndex);
        return switch(columnIndex){
            case 0 -> specijalizacija.getIdSpecijalizacije();
            case 1 -> specijalizacija.getNaziv();
            case 2 -> specijalizacija.getOpis();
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
    
    
    
}
