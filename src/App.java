
import logic.Controller;
import ui.form.DoktorForm;
import ui.form.MainForm;
import ui.form.SpecijalizacijeForm;
import ui.form.UslugeForm;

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
//new DoktorForm(null, true, Controller.getInstance().prijaviDoktor("mm1", "lozinka")).setVisible(true);
    }
    
}
