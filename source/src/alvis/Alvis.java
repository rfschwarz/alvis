/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package alvis;

import com.general.gui.fileHistory.FileHistory;
import gui.MainFrame;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;
import javax.swing.UIManager;
import javax.swing.UIManager.LookAndFeelInfo;

/**
 *
 * @author Roland Schwarz (rfs32@cam.ac.uk)
 */
public class Alvis {
	public static final String HISTORY_FILENAME="alvis.history";
	AlvisDataLogic dataLogic;
    private static Alvis _INSTANCE=null;
    private MainFrame frmMain;
    private AlvisDataModel dataModel;
	AlvisSettings settings;

	private Alvis() {
		this.settings = new AlvisSettings();
	}
	/**
	 * @return the settings
	 */
	public AlvisSettings getSettings() {
		return settings;
	}
    public enum AlignmentFormat {
            FASTA,
            CLUSTAL
    }

    private static Alvis getInstance() {
        if (_INSTANCE == null) {
            _INSTANCE = new Alvis();
        }
        return _INSTANCE;
    }
	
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
	}

	/**
	 * @return the dataLogic
	 */
	public AlvisDataLogic getDataLogic() {
		return dataLogic;
	}
	
    
    public MainFrame getMainFrame() {
        return frmMain;
    }
    
    public void run() {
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
		
		loadSettings();
		
        frmMain = new MainFrame(this);           		
        setDataModel(new AlvisDataModel());
        frmMain.setVisible(true);
    }
    
	private void loadSettings() {
		// load properties
		String home = System.getProperty("user.home");
		Properties fileHistory = new Properties();
		try {
			fileHistory.load(new FileInputStream(home+"/"+HISTORY_FILENAME));
			FileHistory.getInstance().fromProperties(fileHistory);
		} catch (IOException ex) {}
	}
	
	private void saveSettings() {
		// save properties
		String home = System.getProperty("user.home");
		Properties fileHistory = FileHistory.getInstance().toProperties();
		try {
			fileHistory.store(new FileOutputStream(home+"/"+HISTORY_FILENAME), "Alvis file history");
		} catch (IOException ex) {}
	}
	
    public void exit() {
		saveSettings();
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
