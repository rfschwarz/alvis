/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package alvis;

import com.general.gui.actions.DefaultActionFactory;
import com.general.gui.fileHistory.FileHistory;
import gui.*;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.UIManager.LookAndFeelInfo;

/**
 *
 * @author rfs
 */
public class Alvis {
	public static final String HISTORY_FILENAME="alvis.history";
	private AlvisDataLogic dataLogic;
	
    /**
     * @return the dataModel
     */
    public AlvisDataModel getDataModel() {
        return dataModel;
    }
	public void setDataModel(AlvisDataModel model) {
		this.dataModel=model;
		this.dataLogic = new AlvisDataLogic(this);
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
		
		// load properties
		String home = System.getProperty("user.home");
		Properties fileHistory = new Properties();
		try {
			fileHistory.load(new FileInputStream(home+"/"+HISTORY_FILENAME));
			FileHistory.getInstance().fromProperties(fileHistory);
		} catch (IOException ex) {}

        dataModel = new AlvisDataModel();
		dataLogic = new AlvisDataLogic(this);
        frmMain = new MainFrame();           
        frmMain.setVisible(true);
    }
    
    public void exit() {
		// save properties
		String home = System.getProperty("user.home");
		Properties fileHistory = FileHistory.getInstance().toProperties();
		try {
			fileHistory.store(new FileOutputStream(home+"/"+HISTORY_FILENAME), "Alvis file history");
		} catch (IOException ex) {}
		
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
