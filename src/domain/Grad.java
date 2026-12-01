/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package domain;

/**
 *
 * @author PC
 */
public class Grad {
    private Long zipkod;
    private String naziv;

    public Grad() {
    }

    public Long getZipkod() {
        return zipkod;
    }

    public void setZipkod(Long zipkod) {
        this.zipkod = zipkod;
    }

    public String getNaziv() {
        return naziv;
    }

    public void setNaziv(String naziv) {
        this.naziv = naziv;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(zipkod);
        sb.append(", ").append(naziv);
        return sb.toString();
    }

    
    
}
