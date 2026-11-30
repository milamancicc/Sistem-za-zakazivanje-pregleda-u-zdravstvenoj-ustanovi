/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ui.components;

import domain.Grad;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/**
 *
 * @author PC
 */
public class GradoviTableModel extends AbstractTableModel {

    List<Grad> gradovi;
    String[] columnNames = {"zipkod", "Naziv grada"};
    Class[] columnClasses = {Long.class, String.class};

    public GradoviTableModel(List<Grad> gradovi) {
        this.gradovi = gradovi;
    }
    
       
    @Override
    public int getRowCount() {
        return gradovi.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Grad grad = gradovi.get(rowIndex);
        return switch(columnIndex){
            case 0 -> grad.getZipkod();
            case 1 -> grad.getNaziv();
            default -> "n/a";
        };
    }

    @Override
    public String getColumnName(int column) {
        return columnNames[column];
    }
    
    
    
}
