/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package domain;

import java.util.Objects;

/**
 *
 * @author PC
 */
public class StavkaPregleda {
    private Pregled pregled;
    private Long rb;
    private String simptomi;
    private String napomena;
    private boolean hitnost;
    private Usluga usluga;

    public StavkaPregleda() {
    }

    public Pregled getPregled() {
        return pregled;
    }

    public void setPregled(Pregled pregled) {
        this.pregled = pregled;
    }

    public Usluga getUsluga() {
        return usluga;
    }

    public void setUsluga(Usluga usluga) {
        this.usluga = usluga;
    }

    public String getSimptomi() {
        return simptomi;
    }

    public void setSimptomi(String simptomi) {
        this.simptomi = simptomi;
    }

    public String getNapomena() {
        return napomena;
    }

    public void setNapomena(String napomena) {
        this.napomena = napomena;
    }

    public boolean isHitnost() {
        return hitnost;
    }

    public void setHitnost(boolean hitnost) {
        this.hitnost = hitnost;
    }

    public Long getRb() {
        return rb;
    }

    public void setRb(Long rb) {
        this.rb = rb;
    }

    @Override
    public int hashCode() {
        int hash = 5;
        hash = 47 * hash + Objects.hashCode(this.pregled);
        hash = 47 * hash + Objects.hashCode(this.rb);
        return hash;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        final StavkaPregleda other = (StavkaPregleda) obj;
        if (!Objects.equals(this.pregled, other.pregled)) {
            return false;
        }
        return Objects.equals(this.rb, other.rb);
    }
    
    
    
}
