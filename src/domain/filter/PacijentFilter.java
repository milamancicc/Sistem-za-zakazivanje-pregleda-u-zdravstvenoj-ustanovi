/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package domain.filter;

/**
 *
 * @author PC
 */
public class PacijentFilter {
    private String tekst = null;
    private String pol = null;
    private String zipkod = null;
    private int godineOd = 0;
    private int godineDo = 120;

    public String getZipkod() {
        return zipkod;
    }

    public void setZipkod(String zipkod) {
        this.zipkod = zipkod;
    }
    

    public String getTekst() {
        return tekst;
    }

    public void setTekst(String tekst) {
        this.tekst = tekst;
    }

    public String getPol() {
        return pol;
    }

    public void setPol(String pol) {
        this.pol = pol;
    }

    public int getGodineOd() {
        return godineOd;
    }

    public void setGodineOd(int godineOd) {
        this.godineOd = godineOd;
    }

    public int getGodineDo() {
        return godineDo;
    }

    public void setGodineDo(int godineDo) {
        this.godineDo = godineDo;
    }
    
    
    
}
