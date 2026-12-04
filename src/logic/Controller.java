/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logic;

import domain.Doktor;
import domain.Grad;
import domain.Pacijent;
import domain.Pregled;
import domain.StavkaPregleda;
import domain.Usluga;
import domain.filter.PacijentFilter;
import java.util.List;
import repository.DatabaseRepository;

/**
 *
 * @author PC
 */
public class Controller {
    private DatabaseRepository databaseRepository;
    private static Controller instance;

    public Controller() {
        databaseRepository = new DatabaseRepository();
    }
    
    public static Controller getInstance(){
        if(instance == null)
            return new Controller();
        return instance;
    }
    
    public Doktor prijaviDoktor(String korisnickoIme, String lozinka) throws Exception{
        if(korisnickoIme == null || korisnickoIme.isEmpty())
                throw new Exception("Nije uneto korisničko ime.");
            if(lozinka == null || lozinka.isEmpty())
                throw new Exception("Nije uneta lozinka.");
        try{
            databaseRepository.connect();
            Doktor doktor = databaseRepository.prijaviDoktor(korisnickoIme);
            
            if(doktor == null){
                throw new Exception("Ne postoji doktor sa korisnickim imenom: " + korisnickoIme);            
            }
            if(!doktor.getLozinka().equals(lozinka)){
                throw new Exception("Netačna lozinka.");
            }
            return doktor;
        }finally{
            try{
                databaseRepository.disconnect();
            }catch(Exception ex){
            }
        }
        
    }
    
    public List<Pregled> vratiListuPregled(Doktor doktor) throws Exception{
        try{
            databaseRepository.connect();
            return databaseRepository.vratiListuPregled(doktor);
        }finally{
            try{
                databaseRepository.disconnect();
            }catch(Exception ex){
            }
        }
    }
    
    public Pregled ubaciPregled(Pregled pregled) throws Exception{
        if(pregled == null)
            throw new Exception("Podaci o pregledu nisu prosleđeni.");
        if(pregled.getPacijent() == null)
            throw new Exception("Morate izabrati pacijenta.");
        if(pregled.getOznakaOrdinacije() == null || pregled.getOznakaOrdinacije().isEmpty())
            throw new Exception("Morate uneti oznaku ordinacije.");
        if(pregled.getDatumIVreme() == null)
            throw new Exception("Morate izabrati datum i vreme pregleda.");
        try{
            databaseRepository.connect();
            databaseRepository.ubaciPregled(pregled);
            databaseRepository.commit();
            return pregled;
        }catch(Exception ex){
            databaseRepository.rollback();
            throw ex;
        }finally{
            databaseRepository.disconnect();            
        }
    }
    
    public Pregled promeniPregled(Pregled pregled, List<StavkaPregleda> stavkePregleda) throws Exception{
        if(pregled == null)
            throw new Exception("Podaci o pregledu nisu prosleđeni.");
        int brojUsluga = 0;
        int ukupnoTrajanje = 0;
        
        if(stavkePregleda != null && !stavkePregleda.isEmpty()){
            brojUsluga = stavkePregleda.size();
            for(StavkaPregleda sp: stavkePregleda){
                if(sp != null && sp.getUsluga() != null)
                    ukupnoTrajanje += sp.getUsluga().getProcenjenoTrajanje();
            }
        }
        pregled.setBrojUsluga(brojUsluga);
        pregled.setUkupnoTrajanje(ukupnoTrajanje);
        try{
            databaseRepository.connect();
            databaseRepository.promeniPregled(pregled);
            databaseRepository.commit();
            return pregled;
        }catch(Exception ex){
            databaseRepository.rollback();
            throw ex;
        }finally{
            databaseRepository.disconnect();
        }
    }    
    
    public List<Pacijent> vratiListuSviPacijent() throws Exception{
        try{
            databaseRepository.connect();
            return databaseRepository.vratiListuSviPacijent();
        }finally{
            try{
                databaseRepository.disconnect();
            }catch(Exception ex){
            }
        }
    }
    
    public List<Usluga> vratiListuSviUsluga() throws Exception{
        try{
            databaseRepository.connect();
            return databaseRepository.vratiListuSviUsluga();
        }finally{
            try{
                databaseRepository.disconnect();
            }catch(Exception ex){
            }
        }
    }
    
    public void ubaciStavkaPregleda(StavkaPregleda stavkaPregleda) throws Exception{
        try{
            databaseRepository.connect();
            databaseRepository.ubaciStavkaPregleda(stavkaPregleda);
            databaseRepository.commit();
        }catch(Exception ex){
            throw ex;
        }finally{
            databaseRepository.disconnect();
        }
    }
    
    public List<Grad> vratiListuSviGrad() throws Exception{
        try{
            databaseRepository.connect();
            List<Grad> gradovi = databaseRepository.vratiListuSviGrad();
            databaseRepository.disconnect();
            return gradovi;
        }catch(Exception ex){
            throw ex;
        }
    }
    
    public List<Grad> pretraziGrad(String kriterijum) throws Exception{
        try{
            databaseRepository.connect();
            List<Grad> gradovi = databaseRepository.pretraziGrad(kriterijum);
            databaseRepository.disconnect();
            return gradovi;
        }catch(Exception ex){
            throw ex;
        }
    }
    
    public void ubaciGrad(Grad grad) throws Exception{
        try{
            databaseRepository.connect();
            databaseRepository.ubaciGrad(grad);
            databaseRepository.commit();
        }catch(Exception ex){
            databaseRepository.rollback();
            throw ex;
        }finally{
            databaseRepository.disconnect();
        }
    }
    
    
    public void promeniGrad(Grad grad, String naziv, Long zipkod) throws Exception{
        try{
            databaseRepository.connect();
            databaseRepository.promeniGrad(grad, naziv, zipkod);
            databaseRepository.commit();
        }catch(Exception ex){
            databaseRepository.rollback();
            throw ex;
        }finally{
            databaseRepository.disconnect();
        }
    }
    
    public void obrisiGrad(Grad grad) throws Exception{
        try{
            databaseRepository.connect();
            databaseRepository.obrisiGrad(grad);
            databaseRepository.commit();
        }catch(Exception ex){
            databaseRepository.rollback();
            throw ex;
        }finally{
            databaseRepository.disconnect();
        }
    }
    
    
    public List<Pacijent> vratiListuPacijent(PacijentFilter filter) throws Exception{
        try{
            databaseRepository.connect();
            
            if(filter.getTekst() == null || filter.getTekst().isEmpty()){
                filter.setTekst(null);
            }
            
            if(filter.getZipkod() == null || filter.getZipkod().isEmpty())
                filter.setZipkod(null);
            
            if(filter.getPol() == null || filter.getPol().equalsIgnoreCase("svi") || filter.getPol().isEmpty())
                filter.setPol(null);
            
            if(filter.getGodineOd() > filter.getGodineDo()){
                throw new Exception("Neispravan unos godina starosti.");
            }
            
            List<Pacijent> pacijenti = databaseRepository.vratiListuPacijent(filter);
            databaseRepository.disconnect();
            return pacijenti;
        }catch(Exception ex){
            throw ex;
        }
    }
    
    public void obrisiPacijent(Pacijent pacijent) throws Exception{
        try{
            databaseRepository.connect();
            databaseRepository.obrisiPacijent(pacijent);
            databaseRepository.commit();
        }catch(Exception ex){
            databaseRepository.rollback();
            throw ex;
        }finally{
            databaseRepository.disconnect();
        }
    }
}
