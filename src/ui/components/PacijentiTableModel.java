/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ui.components;

import domain.Grad;
import domain.Pacijent;
import domain.Pol;
import java.time.LocalDate;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/**
 *
 * @author PC
 */
public class PacijentiTableModel extends AbstractTableModel {

    private List<Pacijent> pacijenti;
    private String[] columnNames = {"ID", "Ime i prezime", "Datum rođenja", "Pol", "Starost", "Grad"};
    private Class[] columnClasses = {Long.class, String.class, LocalDate.class, Pol.class, int.class, Grad.class};

    public PacijentiTableModel(List<Pacijent> pacijenti) {
        this.pacijenti = pacijenti;
    }
    
    
    
    @Override
    public int getRowCount() {
        return pacijenti.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Pacijent pacijent = pacijenti.get(rowIndex);
        return switch(columnIndex){
            case 0 -> pacijent.getIdPacijenta();
            case 1 -> pacijent.getIme() + " " + pacijent.getPrezime();
            case 2 -> pacijent.getDatumRodjenja();
            case 3 -> pacijent.getPol();
            case 4 -> pacijent.getGodine();
            case 5 -> pacijent.getGrad().getNaziv();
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
    
    
    public Pacijent getPacijent(int row){
        return pacijenti.get(row);
    }
}
