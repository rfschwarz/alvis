/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package alvis;

import gui.*;

/**
 *
 * @author rfs
 */
public class Alvis {

    /**
     * @return the dataModel
     */
    public AlvisDataModel getDataModel() {
        return dataModel;
    }
    public enum AlignmentFormat {
            FASTA,
            CLUSTAL
    }

    public enum AlignmentType {
            DNA,
            RNA,
            AminoAcid,
            Custom
    };
    
    private static Alvis _INSTANCE=null;
    private MainFrame frmMain;
    private AlvisDataModel dataModel;
    
    public static Alvis getInstance() {
        if (_INSTANCE == null) {
            _INSTANCE = new Alvis();
        }
        return _INSTANCE;
    }
    
    public MainFrame getMainFrame() {
        return frmMain;
    }
    /**
     *
     */
    public Alvis() {
    }
    
    public void run() {
        dataModel = new AlvisDataModel();
        frmMain = new MainFrame();           
        this.frmMain.setVisible(true);
    }
    
    public void exit() {
        System.exit(0);
    }
    
    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // TODO code application logic here
        Alvis myAlvis = getInstance();
        myAlvis.run();
    }
    
}
