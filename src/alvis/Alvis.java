/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package alvis;

import gui.*;
import javax.swing.UIManager;
import javax.swing.UIManager.LookAndFeelInfo;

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
	public void setDataModel(AlvisDataModel model) {
		this.dataModel=model;
		frmMain.init();		
		frmMain.dataModelChanged();
//		this.dataModel.fireInitialisationEvents();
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
//		UIManager.put("background", Color.RED);		
//		UIManager.put("control", new Color(233,236,242));
//		UIManager.put("desktop", new Color(233,236,242));
//		UIManager.put("scrollbar", new Color(233,236,242));		
//		UIManager.put("nimbusBlueGrey", new Color(204,211,224));	
//		UIManager.put("control", new Color(204,211,224));

		try {
			for (LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
				if ("Nimbus".equals(info.getName())) {
					UIManager.setLookAndFeel(info.getClassName());
					break;
				}
			}
		} catch (Exception e) {
		// If Nimbus is not available, you can set the GUI to another look and feel.
		}		
		
		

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
