
import domain.Grad;
import logic.Controller;
import ui.form.DodajGradForm;
import ui.form.GradForm;
import ui.form.KreirajPregledForm;
import ui.form.LoginForm;
import ui.form.MainForm;
import ui.form.PacijentDetaljiForm;
import ui.form.PacijentiForm;
import ui.util.PacijentDetaljiFormMod;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */

/**
 *
 * @author PC
 */
public class App {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) throws Exception {
        // TODO code application logic here
//        new LoginForm().setVisible(true);
        new MainForm(Controller.getInstance().prijaviDoktor("mm1", "lozinka")).setVisible(true);
    }
    
}
