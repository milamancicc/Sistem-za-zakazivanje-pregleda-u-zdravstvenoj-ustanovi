/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package repository;
import domain.Doktor;
import domain.Grad;
import domain.Pacijent;
import domain.Pol;
import domain.Pregled;
import domain.SpecijalistickiPodaci;
import domain.Specijalizacija;
import domain.StavkaPregleda;
import domain.Usluga;
import domain.filter.PacijentFilter;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import repository.db.ConnectionUtil;

/**
 *
 * @author PC
 */
public class DatabaseRepository {
    private Connection connection;
    
    public void connect() throws Exception{
        try {
            connection = DriverManager.getConnection(ConnectionUtil.getInstance().getUrl(), ConnectionUtil.getInstance().getUser(), ConnectionUtil.getInstance().getPassword());
            connection.setAutoCommit(false);
        } catch (Exception ex) {
            throw ex;
        }
    }
    
    
    public void disconnect() throws Exception{
        try{
            if(connection != null && !connection.isClosed())
                connection.close();
        }catch(Exception ex){
            throw ex;
        }
    }
    public void commit() throws Exception{
        try{
            if(connection != null && !connection.isClosed())
                connection.commit();
        }catch(Exception ex){
            throw ex;
        }
    }
    public void rollback() throws Exception{
        try{
            if(connection != null && !connection.isClosed())
                connection.rollback();
        }catch(Exception ex){
            throw ex;
        }
    }
    
    
    public Doktor prijaviDoktor(String korisnickoIme) throws Exception{
        try{
            String query = "SELECT * FROM doktor WHERE korisnickoIme = ?";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setString(1, korisnickoIme);
            ResultSet rs = ps.executeQuery();
            while(rs.next()){
            Doktor d = new Doktor();
                d.setIdDoktora(rs.getLong("idDoktora"));
                d.setIme(rs.getString("ime"));
                d.setPrezime(rs.getString("prezime"));
                d.setZvanje(rs.getString("zvanje"));
                d.setKontakt(rs.getString("kontakt"));
                d.setEmail(rs.getString("email"));
                d.setKorisnickoIme(rs.getString("korisnickoIme"));
                d.setLozinka(rs.getString("lozinka"));
                return d;
            }
            return null;
        }catch(Exception ex){
            throw new Exception("Greška prilikom čitanja podataka iz baze.");
        }
    }
    
    public void promeniDoktor(Doktor doktor) throws Exception{
        try{
            String query = "UPDATE doktor SET ime = ?, prezime = ?, zvanje = ?, kontakt = ?, email = ?, korisnickoIme = ? WHERE idDoktora = ?";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setString(1, doktor.getIme());
            ps.setString(2, doktor.getPrezime());
            ps.setString(3, doktor.getZvanje());
            ps.setString(4, doktor.getKontakt());
            ps.setString(5, doktor.getEmail());
            ps.setString(6, doktor.getKorisnickoIme());
            ps.setLong(7, doktor.getIdDoktora());
            ps.execute();
        }catch(Exception ex){
            throw new Exception("Greška prilikom pokušaja promene doktora u bazi.");
        }
                    
    }
    
    public Doktor pretraziDoktor(Doktor doktor) throws Exception{
        try{
            String query = "SELECT * FROM doktor WHERE idDoktora = " + doktor.getIdDoktora();
            Statement statement = connection.createStatement();
            ResultSet rs = statement.executeQuery(query);
            Doktor dok = new Doktor();
            if(rs.next()){
                dok.setIdDoktora(rs.getLong("idDoktora"));
                dok.setEmail(rs.getString("email"));
                dok.setIme(rs.getString("ime"));
                dok.setKontakt(rs.getString("kontakt"));
                dok.setKorisnickoIme(rs.getString("korisnickoIme"));
                dok.setPrezime(rs.getString("prezime"));
                dok.setZvanje(rs.getString("zvanje"));
            }
            return dok;
        }catch(Exception ex){
            throw new Exception("Greška prilikom pretraživanja doktora u bazi.");
        }
    }
    
    
    public List<Pregled> vratiListuPregled(Doktor doktor) throws Exception{
        try{
            String query = "SELECT * FROM pregled p INNER JOIN pacijent pa ON p.idPacijenta = pa.idPacijenta WHERE p.idDoktora = ? ORDER BY p.datumIVreme ASC";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setLong(1, doktor.getIdDoktora());
            ResultSet rs = ps.executeQuery();
            List<Pregled> pregledi = new ArrayList<>();
            while(rs.next()){
                Pregled p = new Pregled();
                p.setIdPregleda(rs.getLong("idPregleda"));
                
                Timestamp ts = rs.getTimestamp("datumIVreme");
                if(ts != null)
                    p.setDatumIVreme(ts.toLocalDateTime());
                
                p.setOznakaOrdinacije(rs.getString("oznakaOrdinacije"));
                p.setBrojUsluga(rs.getInt("brojUsluga"));
                p.setUkupnoTrajanje(rs.getInt("ukupnoTrajanje"));
                p.setNapomena(rs.getString("napomena"));
                p.setDoktor(doktor);
                
                Pacijent pacijent = new Pacijent();
                pacijent.setIdPacijenta(rs.getLong("idPacijenta"));
                pacijent.setIme(rs.getString("ime"));
                pacijent.setPrezime(rs.getString("prezime"));
                pacijent.setDatumRodjenja(rs.getDate("datumRodjenja").toLocalDate());
                pacijent.setPol(Pol.valueOf(rs.getString("pol")));
                pacijent.setGodine(rs.getInt("godine"));
                pacijent.setKontakt(rs.getString("kontakt"));
                pacijent.setGodine(rs.getInt("godine"));
                
                p.setPacijent(pacijent);
                pregledi.add(p);
            }
            return pregledi;
        }catch(Exception ex){
            throw new Exception("Greška prilikom učitavanja liste pregleda iz baze.");
        }
    }
    
    public List<Pregled> vratiListuPregled(String pretraga, LocalDate datum, int trajanjeOd, int trajanjeDo, Pacijent pacijent, Doktor doktor) throws Exception{
        try{
            String query = "SELECT * FROM pregled INNER JOIN pacijent p ON pregled.idPacijenta = p.idPacijenta WHERE " + 
                    "(? IS NULL OR "
                    + "CAST(idPregleda AS CHAR) LIKE ? OR "
                    + "LOWER(oznakaOrdinacije) LIKE ?) AND "
                    + "(? IS NULL OR DATE(datumIVreme) = ?) "
                    + "AND ukupnoTrajanje >= ? AND "
                    + "ukupnoTrajanje <= ? AND "
                    + "(? IS NULL OR pregled.idPacijenta = ?) AND "
                    + "(? IS NULL OR idDoktora = ?) "
                    + "ORDER BY pregled.datumIVreme ASC";
            PreparedStatement ps = connection.prepareStatement(query);
            String pattern = (pretraga != null) ? pretraga + "%" : null;
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            if(datum != null){
                ps.setDate(4, Date.valueOf(datum));
                ps.setDate(5, Date.valueOf(datum));
            }else{
                ps.setNull(4, Types.DATE);
                ps.setNull(5, Types.DATE);
            }
            ps.setInt(6, trajanjeOd);
            ps.setInt(7, trajanjeDo);
            Long idPacijenta = (pacijent != null) ? pacijent.getIdPacijenta() : null;
            Long idDoktora = (doktor != null) ? doktor.getIdDoktora(): null;
            if(idPacijenta != null){
                ps.setLong(8, idPacijenta);
                ps.setLong(9, idPacijenta);
            }
            else{
                ps.setNull(8, Types.BIGINT);
                ps.setNull(9, Types.BIGINT);
            }
            if(idDoktora != null){
                ps.setLong(10, idDoktora);
                ps.setLong(11, idDoktora);
            }
            else{
                ps.setNull(10, Types.BIGINT);
                ps.setNull(11, Types.BIGINT);
            }
            
            ResultSet rs = ps.executeQuery();
            List<Pregled> pregledi = new ArrayList<>();
            
            while(rs.next()){
                Pregled pregled = new Pregled();
                pregled.setIdPregleda(rs.getLong("idPregleda"));
                pregled.setDatumIVreme(rs.getTimestamp("datumIVreme").toLocalDateTime());
                pregled.setOznakaOrdinacije(rs.getString("oznakaOrdinacije"));
                pregled.setBrojUsluga(rs.getInt("brojUsluga"));
                pregled.setUkupnoTrajanje(rs.getInt("ukupnoTrajanje"));
                pregled.setNapomena(rs.getString("napomena"));
                pregled.setDoktor(doktor);
                Pacijent pac = new Pacijent();
                pac.setIdPacijenta(rs.getLong("idPacijenta"));
                pac.setIme(rs.getString("ime"));
                pac.setPrezime(rs.getString("prezime"));
                pregled.setPacijent(pac);
                
                pregledi.add(pregled);
            }
            return pregledi;
            
        }catch(Exception ex){
            throw new Exception("Greška prilikom pretraživanja pregleda po filterima.");
        }
    }
    
    
    public Pregled ubaciPregled(Pregled pregled) throws Exception{
        try{
            String query = "INSERT INTO pregled (datumIVreme, oznakaOrdinacije, brojUsluga, ukupnoTrajanje, napomena, idDoktora, idPacijenta) VALUES (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
            ps.setTimestamp(1, Timestamp.valueOf(pregled.getDatumIVreme()));
            ps.setString(2, pregled.getOznakaOrdinacije());
            ps.setInt(3, pregled.getBrojUsluga());
            ps.setInt(4, pregled.getUkupnoTrajanje());
            ps.setString(5, pregled.getNapomena());
            ps.setLong(6, pregled.getDoktor().getIdDoktora());
            ps.setLong(7, pregled.getPacijent().getIdPacijenta());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if(rs.next())
                pregled.setIdPregleda(rs.getLong(1));
            return pregled;
        }catch(Exception ex){
            throw ex;
        }
    }
    
    public void promeniPregled(Pregled pregled) throws Exception{
        try{
            String query = "UPDATE pregled SET datumIVreme = ?, oznakaOrdinacije = ?, brojUsluga = ?, ukupnoTrajanje = ?, napomena = ?, idPacijenta = ? WHERE idPregleda = ?";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setTimestamp(1, Timestamp.valueOf(pregled.getDatumIVreme()));
            ps.setString(2, pregled.getOznakaOrdinacije());
            ps.setInt(3, pregled.getBrojUsluga());
            ps.setInt(4, pregled.getUkupnoTrajanje());
            ps.setString(5, pregled.getNapomena());
            ps.setLong(6, pregled.getPacijent().getIdPacijenta());
            ps.setLong(7, pregled.getIdPregleda());
            ps.execute();
        }catch(Exception ex){
            throw new Exception("Greška prilikom ažuriranja pregleda u bazi.");
        }
    }
    
    public Pregled pretraziPregled(Pregled pregled, Doktor doktor) throws Exception{
        try{
            String query = "SELECT * FROM pregled INNER JOIN pacijent ON pregled.idPacijenta = pacijent.idPacijenta WHERE idPregleda = " + pregled.getIdPregleda();
            Statement statement = connection.createStatement();
            ResultSet rs = statement.executeQuery(query);
            
            while(rs.next()){
                pregled.setIdPregleda(rs.getLong("idPregleda"));
                pregled.setDatumIVreme(rs.getTimestamp("datumIVreme").toLocalDateTime());
                pregled.setOznakaOrdinacije(rs.getString("oznakaOrdinacije"));
                pregled.setBrojUsluga(rs.getInt("brojUsluga"));
                pregled.setUkupnoTrajanje(rs.getInt("ukupnoTrajanje"));
                pregled.setNapomena(rs.getString("napomena"));
                pregled.setDoktor(doktor);
                Pacijent pac = new Pacijent();
                pac.setIdPacijenta(rs.getLong("idPacijenta"));
                pac.setIme(rs.getString("ime"));
                pac.setPrezime(rs.getString("prezime"));
                pregled.setPacijent(pac);
            }
            return pregled;
        }catch(Exception ex){
            throw new Exception("Greška prilikom pretrage traženog pregleda.");
        }
    }
    
    public Pacijent ubaciPacijent(Pacijent pacijent) throws Exception{
        try{
            String query = "INSERT INTO pacijent (ime, prezime, datumRodjenja, pol, godine, kontakt, zipkod) VALUES (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, pacijent.getIme());
            ps.setString(2, pacijent.getPrezime());
            ps.setDate(3, Date.valueOf(pacijent.getDatumRodjenja()));
            ps.setString(4, pacijent.getPol().toString());
            ps.setInt(5, pacijent.getGodine());
            ps.setString(6, pacijent.getKontakt());
            ps.setLong(7, pacijent.getGrad().getZipkod());
            
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if(rs.next())
                pacijent.setIdPacijenta(rs.getLong(1));
            return pacijent;
        }catch(Exception ex){
            throw new Exception("Greška prilikom ubacivanja pacijenta u bazu.");
        }
    }
    
    public void promeniPacijent(Pacijent pacijent) throws Exception{
        try{
            String query = "UPDATE pacijent SET ime = ?, prezime = ?, datumRodjenja = ?, pol = ?, godine = ?, kontakt = ?, zipkod = ? WHERE idPacijenta = ?";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setString(1, pacijent.getIme());
            ps.setString(2, pacijent.getPrezime());
            ps.setDate(3, Date.valueOf(pacijent.getDatumRodjenja()));
            ps.setString(4, pacijent.getPol().toString());
            ps.setInt(5, pacijent.getGodine());
            ps.setString(6, pacijent.getKontakt());
            ps.setLong(7, pacijent.getGrad().getZipkod());
            ps.setLong(8, pacijent.getIdPacijenta());
            
            ps.execute();
        }catch(Exception ex){
            throw new Exception("Greška prilikom ažuriranja podataka pacijenta u bazi.");
        }
    }
    
    public Pacijent pretraziPacijent(Pacijent pacijent) throws Exception{
        try{
            String query = "SELECT * from pacijent p INNER JOIN grad ON p.zipkod = grad.zipkod WHERE idPacijenta = ?";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setLong(1, pacijent.getIdPacijenta());
            ResultSet rs = ps.executeQuery();
            if(rs.next()){
                pacijent.setIdPacijenta(rs.getLong("idPacijenta"));
                pacijent.setIme(rs.getString("ime"));
                pacijent.setPrezime(rs.getString("prezime"));
                pacijent.setDatumRodjenja(rs.getDate("datumRodjenja").toLocalDate());
                pacijent.setGodine(rs.getInt("godine"));
                pacijent.setKontakt(rs.getString("kontakt"));
                pacijent.setPol(Pol.valueOf(rs.getString("pol")));
                Grad grad = new Grad();
                grad.setZipkod(rs.getLong("p.zipkod"));
                grad.setNaziv(rs.getString("grad.naziv"));
                pacijent.setGrad(grad);
            }
            return pacijent;
        }catch(Exception ex){
            throw new Exception("Greška prilikom pretraživanja pacijenta iz baze.");
        }
    }
    
    
    public List<Pacijent> vratiListuSviPacijent() throws Exception{
        try{
            String query = "SELECT * FROM pacijent INNER JOIN grad ON pacijent.zipkod = grad.zipkod";
            Statement statement = connection.createStatement();
            ResultSet rs = statement.executeQuery(query);
            List<Pacijent> pacijenti = new ArrayList<>();
            while(rs.next()){
                Pacijent pacijent = new Pacijent();
                pacijent.setIdPacijenta(rs.getLong("idPacijenta"));
                pacijent.setIme(rs.getString("ime"));
                pacijent.setPrezime(rs.getString("prezime"));
                pacijent.setDatumRodjenja(rs.getDate("datumRodjenja").toLocalDate());
                pacijent.setPol(Pol.valueOf(rs.getString("pol")));
                pacijent.setGodine(rs.getInt("godine"));
                pacijent.setKontakt(rs.getString("kontakt"));
                
                Grad grad = new Grad();
                grad.setZipkod(rs.getLong("zipkod"));
                grad.setNaziv(rs.getString("naziv"));
                
                pacijent.setGrad(grad);
                
                pacijenti.add(pacijent);
            }
            return pacijenti;
        }catch(Exception ex){
            throw new Exception("Greška prilikom učitavanja liste pacijenata iz baze.");
        }
    }
    
    public List<Usluga> vratiListuSviUsluga() throws Exception{
        try{
            String query = "SELECT * FROM usluga";
            Statement statement = connection.createStatement();
            ResultSet rs = statement.executeQuery(query);
            List<Usluga> usluge = new ArrayList<>();
            while(rs.next()){
                Usluga usluga = new Usluga();
                usluga.setIdUsluge(rs.getLong("idUsluge"));
                usluga.setNaziv(rs.getString("naziv"));
                usluga.setOpis(rs.getString("opis"));
                usluga.setProcenjenoTrajanje(rs.getInt("procenjenoTrajanje"));
                usluga.setNapomenaZaPacijenta(rs.getString("napomenaZaPacijenta"));
                
                usluge.add(usluga);
            }
            return usluge;
        }catch(Exception ex){
            throw new Exception("Greška prilikom učitavanja liste usluga iz baze.");
        }
    }
    
    public void ubaciUsluga(Usluga usluga) throws Exception{
        try{
            String query = "INSERT INTO usluga (naziv, opis, procenjenoTrajanje, napomenaZaPacijenta) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setString(1, usluga.getNaziv());
            ps.setString(2, usluga.getOpis());
            ps.setInt(3, usluga.getProcenjenoTrajanje());
            ps.setString(4, usluga.getNapomenaZaPacijenta());
            ps.execute();
        }catch(Exception ex){
            throw new Exception("Greška prilikom ubacivajna usluge i bazu.");
        }
    }
    
    public void obrisiUsluga(Usluga usluga) throws Exception{
        try{
            String query = "DELETE FROM usluga WHERE idUsluge = " + usluga.getIdUsluge();
            Statement statement = connection.createStatement();
            statement.execute(query);
        }catch(Exception ex){
            throw new Exception("Greška prilikom brisanja stavke iz baze.");
        }
    }
    
    public void promeniUsluga(Usluga usluga) throws Exception{
        try{
            String query = "UPDATE usluga SET naziv = ?, opis = ?, procenjenoTrajanje = ?, napomenaZaPacijenta = ? WHERE idUsluge = ?";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setString(1, usluga.getNaziv());
            ps.setString(2, usluga.getOpis());
            ps.setInt(3, usluga.getProcenjenoTrajanje());
            ps.setString(4, usluga.getNapomenaZaPacijenta());
            ps.setLong(5, usluga.getIdUsluge());
            ps.execute();
        }catch(Exception ex){
            throw new Exception("Greška prilikom ažuriranja usluge u bazi.");
        }
    }
    
    
    public void ubaciStavkaPregleda(StavkaPregleda stavkaPregleda) throws Exception{
        try{
            String query = "INSERT INTO stavkapregleda (idPregleda, rb, simptomi, napomena, hitnost, idUsluge) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setLong(1, stavkaPregleda.getPregled().getIdPregleda());
            ps.setLong(2, stavkaPregleda.getRb());
            ps.setString(3, stavkaPregleda.getSimptomi());
            ps.setString(4, stavkaPregleda.getNapomena());
            ps.setBoolean(5, stavkaPregleda.isHitnost());
            ps.setLong(6, stavkaPregleda.getUsluga().getIdUsluge());
            ps.execute();
        }catch(Exception ex){
            throw ex;
        }
    }
    
    public void promeniStavkaPregleda(StavkaPregleda stavkaPregleda) throws Exception{
        try{
            String query = "UPDATE stavkapregleda SET simptomi = ?, napomena = ?, hitnost = ? WHERE (idPregleda = ? AND rb = ?)";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setString(1, stavkaPregleda.getSimptomi());
            ps.setString(2, stavkaPregleda.getNapomena());
            ps.setBoolean(3, stavkaPregleda.isHitnost());
            ps.setLong(4, stavkaPregleda.getPregled().getIdPregleda());
            ps.setLong(5, stavkaPregleda.getRb());
            ps.execute();
        }catch(Exception ex){
            throw new Exception("Greška prilikom ažuriranja stavke pregleda u bazi.");
        }
    }
    
    public void obrisiStavkaPregleda(StavkaPregleda stavkaPregleda) throws Exception{
        try{
            String query = "DELETE FROM stavkapregleda WHERE idPregleda = ? AND rb = ?";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setLong(1, stavkaPregleda.getPregled().getIdPregleda());
            ps.setLong(2, stavkaPregleda.getRb());
            ps.execute();
        }catch(Exception ex){
            throw new Exception("Greška pri brisanju stavke iz baze.");
        }
    }
    
    public List<StavkaPregleda> vratiListuStavkaPregleda(Pregled pregled) throws Exception{
        try{
            String query = "SELECT * FROM stavkapregleda INNER JOIN usluga ON stavkapregleda.idUsluge = usluga.idUsluge WHERE idPregleda = ?";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setLong(1, pregled.getIdPregleda());
            ResultSet rs = ps.executeQuery();
            List<StavkaPregleda> stavke = new ArrayList<>();
            while(rs.next()){
                StavkaPregleda sp = new StavkaPregleda();
                sp.setPregled(pregled);
                sp.setRb(rs.getLong("rb"));
                sp.setSimptomi(rs.getString("simptomi"));
                sp.setNapomena(rs.getString("napomena"));
                sp.setHitnost(rs.getBoolean("hitnost"));
                Usluga usluga = new Usluga();
                usluga.setIdUsluge(rs.getLong("usluga.idUsluge"));
                usluga.setNapomenaZaPacijenta(rs.getString("napomenaZaPacijenta"));
                usluga.setNaziv(rs.getString("naziv"));
                usluga.setOpis(rs.getString("opis"));
                usluga.setProcenjenoTrajanje(rs.getInt("procenjenoTrajanje"));
                sp.setUsluga(usluga);
                stavke.add(sp);
            }
            return stavke;
        }catch(Exception ex){
            throw new Exception("Greška prilikom učitavanja stavki pregleda iz baze.");
        }
    }
    
    public List<Grad> vratiListuSviGrad() throws Exception{
        try{
            String query = "SELECT * FROM grad";
            Statement statement = connection.createStatement();
            ResultSet rs = statement.executeQuery(query);
            List<Grad> gradovi = new ArrayList<>();
            while(rs.next()){
                Grad grad = new Grad();
                grad.setZipkod(rs.getLong("zipkod"));
                grad.setNaziv(rs.getString("naziv"));
                gradovi.add(grad);
            }
            return gradovi;
        }catch(Exception ex){
            throw ex;
        }
    }
   
    public List<Grad> vratiListuGrad(String kriterijum) throws Exception{
        try{
            String query = "SELECT * FROM grad WHERE LOWER(naziv) LIKE ? OR LOWER(zipkod) LIKE ?";
            PreparedStatement ps = connection.prepareStatement(query);
            String pattern = kriterijum + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ResultSet rs = ps.executeQuery();
            List<Grad> gradovi = new ArrayList<>();
            while(rs.next()){
                Grad grad = new Grad();
                grad.setNaziv(rs.getString("naziv"));
                grad.setZipkod(rs.getLong("zipkod"));
                gradovi.add(grad);
            }
            return gradovi;
        }catch(Exception ex){
            throw new Exception("Greška prilikom pretraživanja gradova u bazi.");
        }
    }
    
    public void ubaciGrad(Grad grad) throws Exception{
        try{
            String query = "INSERT INTO grad (zipkod, naziv) VALUES (?,?)";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setLong(1, grad.getZipkod());
            ps.setString(2, grad.getNaziv());
            ps.execute();
        }catch(SQLIntegrityConstraintViolationException ex){
            throw ex;
        }
        catch(Exception ex){
            throw new Exception("Greška prilikom ubacivanja grada u bazu.");
        }
    }
    
    
    public void promeniGrad(Grad grad, String naziv, Long zipkod) throws Exception{
        try{
            String query = "UPDATE grad SET naziv = ?, zipkod = ? WHERE zipkod = ?";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setString(1, naziv);
            ps.setLong(2, zipkod);
            ps.setLong(3, grad.getZipkod());
            ps.execute();
        }catch(SQLIntegrityConstraintViolationException ex){
            throw ex;
        }catch(Exception ex){
            throw new Exception("Greška prilikom ažuriranja podataka o gradu u bazi.");
        }
    }
    
    public void obrisiGrad(Grad grad) throws Exception{
        try{
            String query = "DELETE FROM grad WHERE zipkod = ?";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setLong(1, grad.getZipkod());
            ps.execute();
        }catch(Exception ex){
            throw ex;
        }
    }
    
    
    public List<Pacijent> vratiListuPacijent(PacijentFilter filter) throws Exception{
        try{
            String query = "SELECT * FROM pacijent INNER JOIN grad ON pacijent.zipkod = grad.zipkod WHERE "
                    + "(? IS NULL OR "
                    + "CAST(pacijent.idPacijenta AS CHAR) LIKE ? OR "
                    + "LOWER(pacijent.ime) LIKE ? OR "
                    + "LOWER(pacijent.prezime) LIKE ?) AND "
                    + "(? IS NULL OR CAST(grad.zipkod AS CHAR) LIKE ?) "
                    + "AND (? IS NULL OR pacijent.pol = ?) AND "
                    + "pacijent.godine >= ? AND "
                    + "pacijent.godine <= ?";
            String kriterijum = (filter.getTekst() == null) ? null : (filter.getTekst() + "%");
            String zipkod = (filter.getZipkod() == null) ? null : (filter.getZipkod() + "%");
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setString(1, kriterijum);
            ps.setString(2, kriterijum);
            ps.setString(3, kriterijum);
            ps.setString(4, kriterijum);
            ps.setString(5, zipkod);
            ps.setString(6, zipkod);
            ps.setString(7, filter.getPol());
            ps.setString(8, filter.getPol());
            ps.setInt(9, filter.getGodineOd());
            ps.setInt(10, filter.getGodineDo());
            
            ResultSet rs = ps.executeQuery();
            List<Pacijent> pacijenti = new ArrayList<>();
            while(rs.next()){
                Pacijent p = new Pacijent();
                p.setIdPacijenta(rs.getLong("idPacijenta"));
                p.setIme(rs.getString("ime"));
                p.setPrezime(rs.getString("prezime"));
                p.setDatumRodjenja(rs.getDate("datumRodjenja").toLocalDate());
                p.setGodine(rs.getInt("godine"));
                Grad grad = new Grad();
                grad.setNaziv(rs.getString("naziv"));
                grad.setZipkod(rs.getLong("zipkod"));
                p.setGrad(grad);
                p.setKontakt(rs.getString("kontakt"));
                p.setPol(Pol.valueOf(rs.getString("pol")));
                pacijenti.add(p);
            }
            return pacijenti;
        }catch(Exception ex){
            throw new Exception("Greška prilikom učitavanja liste filtriranih pacijenata iz baze.");
        }
    }
    
    
    public void obrisiPacijent(Pacijent pacijent) throws Exception{
        try{
            String query = "DELETE FROM pacijent WHERE idPacijenta = ?";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setLong(1, pacijent.getIdPacijenta());
            ps.execute();
        }catch(Exception ex){
            throw new Exception("Greška prilikom brisanja pacijenta iz baze.");
        }
    }
    
    public List<Specijalizacija> vratiListuSviSpecijalizacija() throws Exception{
        try{
            String query = "SELECT * FROM specijalizacija";
            Statement statement = connection.createStatement();
            ResultSet rs = statement.executeQuery(query);
            List<Specijalizacija> specijalizacije = new ArrayList<>();
            while(rs.next()){
                Specijalizacija s = new Specijalizacija();
                s.setIdSpecijalizacije(rs.getLong("idSpecijalizacije"));
                s.setNaziv(rs.getString("naziv"));
                s.setOpis(rs.getString("opis"));
                specijalizacije.add(s);
            }
            return specijalizacije;
        }catch(Exception ex){
            throw new Exception("Greška prilikom učitavanja liste specijalizacija iz baze.");
        }
    }
    
    public List<Specijalizacija> vratiListuSpecijalizacija(String kriterijum) throws Exception{
        String pattern = kriterijum + "%";
        try{
            String query = "SELECT * FROM specijalizacija WHERE "
                    + "? IS NULL OR "
                    + "CAST(idSpecijalizacije AS CHAR) LIKE ? OR "
                    + "LOWER(naziv) LIKE ?";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ResultSet rs = ps.executeQuery();
            List<Specijalizacija> specijalizacije = new ArrayList<>();
            while(rs.next()){
                Specijalizacija s = new Specijalizacija();
                s.setIdSpecijalizacije(rs.getLong("idSpecijalizacije"));
                s.setNaziv(rs.getString("naziv"));
                s.setOpis(rs.getString("opis"));
                specijalizacije.add(s);
            }
            return specijalizacije;
        }catch(Exception ex){
            throw new Exception("Greška prilikom učitavanja filtrirane liste specijalizacija iz baze.");
        }
    }
    
    public void ubaciSpecijalizacija(Specijalizacija specijalizacija) throws Exception{
        try{
            String query = "INSERT INTO specijalizacija (naziv, opis) VALUES (?, ?)";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setString(1, specijalizacija.getNaziv());
            ps.setString(2, specijalizacija.getOpis());
            ps.execute();
        }catch(Exception ex){
            ex.printStackTrace();
            throw new Exception("Greška prilikom ubacivanja specijalizacije u bazu.");
        }
    }
    
    public void obrisiSpecijalizacija(Specijalizacija specijalizacija) throws Exception{
        try{
            String query = "DELETE FROM specijalizacija WHERE idSpecijalizacije = " + specijalizacija.getIdSpecijalizacije();
            Statement statement = connection.createStatement();
            statement.execute(query);
        }catch(Exception ex){
            throw new Exception("Greška prilkom brisanja specijalizacije iz baze.");
        }
    }
    
    public void promeniSpecijalizacija(Specijalizacija specijalizacija) throws Exception{
        try{
            String query = "UPDATE specijalizacija SET naziv = ?, opis = ? WHERE idSpecijalizacije = ?";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setString(1, specijalizacija.getNaziv());
            ps.setString(2, specijalizacija.getOpis());
            ps.setLong(3, specijalizacija.getIdSpecijalizacije());
            ps.execute();
        }catch(Exception ex){
            throw new Exception("Greška prilikom promene specijalizacije u bazi.");
        }
    }
    
    public List<SpecijalistickiPodaci> vratiListuSpecijlistickiPodaci(Doktor doktor) throws Exception{
        try{
            String query = "SELECT * FROM specijalistickipodaci sp INNER JOIN specijalizacija s ON sp.idSpecijalizacije = s.idSpecijalizacije WHERE idDoktora = " + doktor.getIdDoktora();
            Statement statement = connection.createStatement();
            ResultSet rs = statement.executeQuery(query);
            List<SpecijalistickiPodaci> podaci = new ArrayList<>();
            while(rs.next()){
                SpecijalistickiPodaci sp = new SpecijalistickiPodaci();
                sp.setDoktor(doktor);
                sp.setGodinaPostizanja(rs.getInt("godinaPostizanja"));
                Specijalizacija specijalizacija = new Specijalizacija();
                specijalizacija.setIdSpecijalizacije(rs.getLong("s.idSpecijalizacije"));
                specijalizacija.setNaziv(rs.getString("s.naziv"));
                specijalizacija.setOpis(rs.getString("s.opis"));
                sp.setSpecijalizacija(specijalizacija);
                podaci.add(sp);
            }
            return podaci;
        }catch(Exception ex){
            throw new Exception("Greška prilikom učitavanja specijalističkih podataka konkretnog doktora iz baze.");
        }
    }
    
    public void ubaciSpecijalistickiPodaci(SpecijalistickiPodaci specijalistickiPodaci) throws Exception{
        try{
            String query = "INSERT INTO specijalistickipodaci (idDoktora, idSpecijalizacije, godinaPostizanja) VALUES (?, ?, ?)";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setLong(1, specijalistickiPodaci.getDoktor().getIdDoktora());
            ps.setLong(2, specijalistickiPodaci.getSpecijalizacija().getIdSpecijalizacije());
            ps.setInt(3, specijalistickiPodaci.getGodinaPostizanja());
            ps.execute();
        }catch(Exception ex){
            throw new Exception("Greša prilikom ubacivanja specijalističkog podatka u bazu.");
        }
    }
    
    public void obrisiSpecijalistickiPodaci(SpecijalistickiPodaci specijalistickiPodaci) throws Exception{
        try{
            String query = "DELETE FROM specijalistickipodaci WHERE idDoktora = ? AND idSpecijalizacije = ?";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setLong(1, specijalistickiPodaci.getDoktor().getIdDoktora());
            ps.setLong(2, specijalistickiPodaci.getSpecijalizacija().getIdSpecijalizacije());
            ps.execute();
        }catch(Exception ex){
            throw new Exception("Greška prilikom brisanja specijalističkih podataka.");
        }
    }
    
    public void promeniSPecijalistickiPodaci(SpecijalistickiPodaci specijalistickiPodaci) throws Exception{
        try{
            String query = "UPDATE specijalistickipodaci SET godinaPostizanja = ? WHERE idDoktora = ? AND idSpecijalizacije = ?";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setInt(1, specijalistickiPodaci.getGodinaPostizanja());
            ps.setLong(2, specijalistickiPodaci.getDoktor().getIdDoktora());
            ps.setLong(3, specijalistickiPodaci.getSpecijalizacija().getIdSpecijalizacije());
            ps.execute();
        }catch(Exception ex){
            throw new Exception("Greška prilikom promene specijalističkog podatka.");
        }
    }
}
