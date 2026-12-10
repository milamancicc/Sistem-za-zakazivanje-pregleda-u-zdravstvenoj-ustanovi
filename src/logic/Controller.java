/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logic;

import domain.Doktor;
import domain.Grad;
import domain.Pacijent;
import domain.Pregled;
import domain.SpecijalistickiPodaci;
import domain.Specijalizacija;
import domain.StavkaPregleda;
import domain.Usluga;
import domain.filter.PacijentFilter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import repository.DatabaseRepository;
import java.sql.SQLIntegrityConstraintViolationException;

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
            databaseRepository.disconnect();
        }
        
    }
    
    public void promeniDoktor(Doktor doktor) throws Exception{
        if(doktor == null)
            throw new Exception("Podaci o doktoru nisu prosleđeni.");
        if(doktor.getIdDoktora() == null)
            throw new Exception("Id doktora nije prosleđen");
        if(doktor.getIme() == null || doktor.getIme().isEmpty())
            throw new Exception("Ime doktora je obavezno.");
        if(doktor.getPrezime()== null || doktor.getPrezime().isEmpty())
            throw new Exception("Prezime doktora je obavezno.");
        if(doktor.getKorisnickoIme()== null || doktor.getKorisnickoIme().isEmpty())
            throw new Exception("Korisničko ime doktora je obavezno.");
        try{
            databaseRepository.connect();
            databaseRepository.promeniDoktor(doktor);
            databaseRepository.commit();
        }catch(Exception ex){
            databaseRepository.rollback();
            throw ex;
        }finally{
            databaseRepository.disconnect();
        }
    }
    
    public Doktor pretraziDoktor(Doktor doktor) throws Exception{
        if(doktor == null)
            throw new Exception("Podaci o doktoru nisu prosleđeni.");
        if(doktor.getIdDoktora() == null)
            throw new Exception("Id doktora nije prosleđen");
        try{
            databaseRepository.connect();
            return databaseRepository.pretraziDoktor(doktor);
        }catch(Exception ex){
            throw ex;
        }finally{
            databaseRepository.disconnect();
        }
    }
    
    public List<Pregled> vratiListuPregled(Doktor doktor) throws Exception{
        try{
            databaseRepository.connect();
            return databaseRepository.vratiListuPregled(doktor);
        }finally{
            databaseRepository.disconnect();
        }
    }
    
    public List<Pregled> vratiListuPregled(String pretraga, LocalDate datum, int trajanjeOd, int trajanjeDo, Pacijent pacijent, Doktor doktor) throws Exception{
        if(pretraga == null || pretraga.isEmpty())
            pretraga = null;
        List<Pregled> pregledi = null;
        try{
            databaseRepository.connect();
            pregledi = databaseRepository.vratiListuPregled(pretraga, datum, trajanjeOd, trajanjeDo, pacijent, doktor);
            return pregledi;
        }catch(Exception ex){
            throw ex;
        }finally{
            databaseRepository.disconnect();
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
        if(LocalDateTime.now().isAfter(pregled.getDatumIVreme()))
            throw new Exception("Datum mora biti u budućnosti.");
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
    
    public Pregled pretraziPregled(Pregled pregled, Doktor doktor) throws Exception{
        try{
            databaseRepository.connect();
            return databaseRepository.pretraziPregled(pregled, doktor);
        }catch(Exception ex){
            throw ex;
        }finally{
            databaseRepository.disconnect();
        }
    }
    
    public Pregled promeniPregled(Pregled pregled, List<StavkaPregleda> stavkePregleda) throws Exception{
        if(pregled == null)
            throw new Exception("Podaci o pregledu nisu prosleđeni.");
        if(pregled.getPacijent() == null)
            throw new Exception("Morate izabrati pacijenta.");
        if(pregled.getOznakaOrdinacije() == null || pregled.getOznakaOrdinacije().isEmpty())
            throw new Exception("Morate uneti oznaku ordinacije.");
        if(pregled.getDatumIVreme() == null)
            throw new Exception("Morate izabrati datum i vreme pregleda.");
        if(LocalDateTime.now().isAfter(pregled.getDatumIVreme()))
            throw new Exception("Datum mora biti u budućnosti.");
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
    
    public Pacijent ubaciPacijent(Pacijent pacijent) throws Exception{
        if(pacijent == null)
            throw new Exception("Podaci o pacijentu nisu prosleđeni.");
        if(pacijent.getIme() == null || pacijent.getIme().isEmpty())
            throw new Exception("Ime pacijenta je obavezno polje");
        if(pacijent.getPrezime()== null || pacijent.getPrezime().isEmpty())
            throw new Exception("Prezime pacijenta je obavezno polje");
        if(pacijent.getDatumRodjenja()== null)
            throw new Exception("Datum rođenja pacijenta je obavezno polje");
        if(pacijent.getDatumRodjenja().isAfter(LocalDate.now()))
            throw new Exception("Nevalidan datum rođenja.");
        if(pacijent.getPol()== null)
            throw new Exception("Pol pacijenta je obavezno polje");
        if(pacijent.getIme() == null || pacijent.getIme().isEmpty())
            throw new Exception("Ime pacijenta je obavezno polje");
        if(pacijent.getGrad() == null)
            throw new Exception("Niste izabrali grad.");
        int godine = (int) ChronoUnit.YEARS.between(pacijent.getDatumRodjenja(), LocalDate.now());
        if(godine > 120)
            throw new Exception("Nevalidan datum rođenja");
        pacijent.setGodine(godine);
        
        try{
            databaseRepository.connect();
            databaseRepository.ubaciPacijent(pacijent);
            databaseRepository.commit();
            return pacijent;
        }catch(Exception ex){
            databaseRepository.rollback();
            throw ex;
        }finally{
            databaseRepository.disconnect();
        }
    }
    
    public void promeniPacijent(Pacijent pacijent) throws Exception{
        if(pacijent == null)
            throw new Exception("Podaci o pacijentu nisu prosleđeni.");
        if(pacijent.getIdPacijenta() == null)
            throw new Exception("ID pacijenta je obavezan.");
        if(pacijent.getIme() == null || pacijent.getIme().isEmpty())
            throw new Exception("Ime pacijenta je obavezno polje");
        if(pacijent.getPrezime()== null || pacijent.getPrezime().isEmpty())
            throw new Exception("Prezime pacijenta je obavezno polje");
        if(pacijent.getDatumRodjenja()== null)
            throw new Exception("Datum rođenja pacijenta je obavezno polje");
        if(pacijent.getDatumRodjenja().isAfter(LocalDate.now()))
            throw new Exception("Nevalidan datum rođenja.");
        if(pacijent.getPol()== null)
            throw new Exception("Pol pacijenta je obavezno polje");
        if(pacijent.getIme() == null || pacijent.getIme().isEmpty())
            throw new Exception("Ime pacijenta je obavezno polje");
        if(pacijent.getGrad() == null)
            throw new Exception("Niste izabrali grad.");
        int godine = (int) ChronoUnit.YEARS.between(pacijent.getDatumRodjenja(), LocalDate.now());
        if(godine > 120)
            throw new Exception("Nevalidan datum rođenja");
        pacijent.setGodine(godine);
        
        try{
            databaseRepository.connect();
            databaseRepository.promeniPacijent(pacijent);
            databaseRepository.commit();
        }catch(Exception ex){
            databaseRepository.rollback();
            throw ex;
        }finally{
            databaseRepository.disconnect();
        }
    }
    
    public Pacijent pretraziPacijent(Pacijent pacijent) throws Exception{
        if(pacijent == null)
            throw new Exception("Pacijent je null");
        if(pacijent.getIdPacijenta() == null)
            throw new Exception("Nije prosleđen ID pacijenta");
        try{
            databaseRepository.connect();
            return databaseRepository.pretraziPacijent(pacijent);
        }catch(Exception ex){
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
            databaseRepository.disconnect();
        }
    }
    
    public List<Usluga> vratiListuSviUsluga() throws Exception{
        try{
            databaseRepository.connect();
            return databaseRepository.vratiListuSviUsluga();
        }finally{
            databaseRepository.disconnect();
        }
    }
    
    public void ubaciUsluga(Usluga usluga) throws Exception{
        if(usluga.getNaziv() == null || usluga.getNaziv().isEmpty())
            throw new Exception("Naziv usluge je obavezan.");
        try{
            databaseRepository.connect();
            databaseRepository.ubaciUsluga(usluga);
            databaseRepository.commit();
        }catch(Exception ex){
            databaseRepository.rollback();
            throw ex;
        }finally{
            databaseRepository.disconnect();
        }
    }
    
    public void obrisiUsluga(Usluga usluga) throws Exception{
        try{
            databaseRepository.connect();
            databaseRepository.obrisiUsluga(usluga);
            databaseRepository.commit();
        }catch(Exception ex){
            databaseRepository.rollback();
            throw ex;
        }finally{
            databaseRepository.disconnect();
        }
    }
    
    public void promeniUsluga(Usluga usluga) throws Exception{
        try{
            databaseRepository.connect();
            databaseRepository.promeniUsluga(usluga);
            databaseRepository.commit();
        }catch(Exception ex){
            databaseRepository.rollback();
            throw ex;
        }finally{
            databaseRepository.disconnect();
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
    
    public void promeniStavkaPregleda(StavkaPregleda stavkaPregleda) throws Exception{
        try{
            databaseRepository.connect();
            databaseRepository.promeniStavkaPregleda(stavkaPregleda);
            databaseRepository.commit();
        }catch(Exception ex){
            databaseRepository.rollback();
            throw ex;
        }finally{
            databaseRepository.disconnect();
        }
    }
    
    public void obrisiStavkaPregleda(StavkaPregleda stavkaPregleda) throws Exception{
        try{
            databaseRepository.connect();
            databaseRepository.obrisiStavkaPregleda(stavkaPregleda);
            databaseRepository.commit();
        }catch(Exception ex){
            databaseRepository.rollback();
            throw ex;
        }finally{
            databaseRepository.disconnect();
        }
    }
    
    public List<StavkaPregleda> vratiListuStavkaPregleda(Pregled pregled) throws Exception{
        try{
            databaseRepository.connect();
            List<StavkaPregleda> stavke = databaseRepository.vratiListuStavkaPregleda(pregled);
            return stavke;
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
            return gradovi;
        }catch(Exception ex){
            throw ex;
        }finally{
            databaseRepository.disconnect();
        }
    }
    
    public List<Grad> vratiListuGrad(String kriterijum) throws Exception{
        try{
            databaseRepository.connect();
            List<Grad> gradovi = databaseRepository.vratiListuGrad(kriterijum);
            return gradovi;
        }catch(Exception ex){
            throw ex;
        }finally{
            databaseRepository.disconnect();
        }
    }
    
    public void ubaciGrad(Grad grad) throws Exception{
        if(grad.getNaziv() == null || grad.getNaziv().isEmpty())
            throw new Exception("Niste uneli naziv grada.");
        if(grad.getZipkod() == null)
            throw new Exception("Niste uneli zipkod");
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
        if(grad.getNaziv() == null || grad.getNaziv().isEmpty())
            throw new Exception("Niste uneli naziv grada.");
        if(grad.getZipkod() == null)
            throw new Exception("Niste uneli zipkod");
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
            return pacijenti;
        }catch(Exception ex){
            throw ex;
        }finally{
            databaseRepository.disconnect();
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
    
    public List<Specijalizacija> vratiListuSviSpecijalizacija() throws Exception{
        try{
            databaseRepository.connect();
            return databaseRepository.vratiListuSviSpecijalizacija();
        }catch(Exception ex){
            throw ex;
        }finally{
            databaseRepository.disconnect();
        }
    }
    
    public List<Specijalizacija> vratiListuSpecijalizacija(String kriterijum) throws Exception{
        try{
            databaseRepository.connect();
            return databaseRepository.vratiListuSpecijalizacija(kriterijum);
        }catch(Exception ex){
            throw ex;
        }finally{
            databaseRepository.disconnect();
        }
    }
    
    public void ubaciSpecijalizacija(Specijalizacija specijalizacija) throws Exception{
        if(specijalizacija == null)
            throw new Exception("Podaci o specijalizaciji nisu prosleđeni.");
        if(specijalizacija.getNaziv() == null || specijalizacija.getNaziv().isEmpty())
            throw new Exception("Naziv specijalizacije je obavezan");
        try{
            databaseRepository.connect();
            databaseRepository.ubaciSpecijalizacija(specijalizacija);
            databaseRepository.commit();
        }catch(Exception ex){
            databaseRepository.rollback();
            throw ex;
        }finally{
            databaseRepository.disconnect();
        }
        
    }
    
    public void obrisiSpecijalizacija(Specijalizacija specijalizacija) throws Exception{
        if(specijalizacija == null)
            throw new Exception("Podaci o specijalizaciji nisu prosleđeni.");
        if(specijalizacija.getIdSpecijalizacije() == null)
            throw new Exception("Nije prosleđen id specijalizacije za brisanje.");
        try{
            databaseRepository.connect();
            databaseRepository.obrisiSpecijalizacija(specijalizacija);
            databaseRepository.commit();
        }catch(Exception ex){
            databaseRepository.rollback();
            throw ex;
        }finally{
            databaseRepository.disconnect();
        }
    }
    
    public void promeniSpecijalizacija(Specijalizacija specijalizacija) throws Exception{
        if(specijalizacija == null)
            throw new Exception("Podaci o specijalizaciji nisu prosleđeni.");
        if(specijalizacija.getIdSpecijalizacije() == null)
            throw new Exception("Nije prosleđen id specijalizacije za menjanje.");
        if(specijalizacija.getNaziv() == null || specijalizacija.getNaziv().isEmpty())
            throw new Exception("Naziv specijalizacije je obavezan");
        try{
            databaseRepository.connect();
            databaseRepository.promeniSpecijalizacija(specijalizacija);
            databaseRepository.commit();
        }catch(Exception ex){
            databaseRepository.rollback();
            throw ex;
        }finally{
            databaseRepository.disconnect();
        }
    }
    
    public List<SpecijalistickiPodaci> vratiListuSpecijalistickiPodaci(Doktor doktor) throws Exception{
        if(doktor == null)
            throw new Exception("Podaci o doktoru nisu prosleđeni.");
        if(doktor.getIdDoktora() == null)
            throw new Exception("Nije prosleđen id doktora.");
        try{
            databaseRepository.connect();
            return databaseRepository.vratiListuSpecijlistickiPodaci(doktor);
        }catch(Exception ex){
            throw ex;
        }finally{
            databaseRepository.disconnect();
        }
    }
    
    public void ubaciSpecijalistickiPodaci(SpecijalistickiPodaci specijalistickiPodaci) throws Exception{
        if(specijalistickiPodaci == null)
            throw new Exception("Nisu prosleđeni specijalistički podaci.");
        if(specijalistickiPodaci.getDoktor()== null)
            throw new Exception("Nije prosleđen doktor.");
        if(specijalistickiPodaci.getSpecijalizacija() == null)
            throw new Exception("Nije odabrana specijalizacija.");
        if(specijalistickiPodaci.getDoktor().getIdDoktora() == null)
            throw new Exception("Nije prosleđen id doktora");
        if(specijalistickiPodaci.getSpecijalizacija().getIdSpecijalizacije()== null)
            throw new Exception("Nije prosleđen id specijalizacije");
        if(specijalistickiPodaci.getGodinaPostizanja() > LocalDate.now().getYear())
            throw new Exception("Neispravna godina postizanja.");
        try{
            databaseRepository.connect();
            databaseRepository.ubaciSpecijalistickiPodaci(specijalistickiPodaci);
            databaseRepository.commit();
        }catch(Exception ex){
            databaseRepository.rollback();
            throw ex;
        }finally{
            databaseRepository.disconnect();
        }
    }
    
    public void obrisiSpecijalistickiPodaci(SpecijalistickiPodaci specijalistickiPodaci) throws Exception{
        if(specijalistickiPodaci == null)
            throw new Exception("Nisu prosleđeni specijalistički podaci.");
        if(specijalistickiPodaci.getDoktor()== null)
            throw new Exception("Nije prosleđen doktor.");
        if(specijalistickiPodaci.getSpecijalizacija() == null)
            throw new Exception("Nije odabrana specijalizacija.");
        if(specijalistickiPodaci.getDoktor().getIdDoktora() == null)
            throw new Exception("Nije prosleđen id doktora");
        if(specijalistickiPodaci.getSpecijalizacija().getIdSpecijalizacije()== null)
            throw new Exception("Nije prosleđen id specijalizacije");
        
        try{
            databaseRepository.connect();
            databaseRepository.obrisiSpecijalistickiPodaci(specijalistickiPodaci);
            databaseRepository.commit();
        }catch(Exception ex){
            databaseRepository.rollback();
            throw ex;
        }finally{
            databaseRepository.disconnect();
        }
    }
    
    public void promeniSpecijalistickiPodaci(SpecijalistickiPodaci specijalistickiPodaci) throws Exception{
        if(specijalistickiPodaci == null)
            throw new Exception("Nisu prosleđeni specijalistički podaci.");
        if(specijalistickiPodaci.getDoktor()== null)
            throw new Exception("Nije prosleđen doktor.");
        if(specijalistickiPodaci.getSpecijalizacija() == null)
            throw new Exception("Nije odabrana specijalizacija.");
        if(specijalistickiPodaci.getDoktor().getIdDoktora() == null)
            throw new Exception("Nije prosleđen id doktora");
        if(specijalistickiPodaci.getSpecijalizacija().getIdSpecijalizacije()== null)
            throw new Exception("Nije prosleđen id specijalizacije");
        if(specijalistickiPodaci.getGodinaPostizanja() > LocalDate.now().getYear())
            throw new Exception("Neispravna godina postizanja.");
        try{
            databaseRepository.connect();
            databaseRepository.promeniSPecijalistickiPodaci(specijalistickiPodaci);
            databaseRepository.commit();
        }catch(Exception ex){
            databaseRepository.rollback();
            throw ex;
        }finally{
            databaseRepository.disconnect();
        }
    }
}
