/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui;

import actions.*;
import alvis.*;
import com.general.gui.controls.JStatusBar;
import com.general.gui.progress.ProgressView;
import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import de.biozentrum.bioinformatik.sequence.Sequence;
import gui.sequencebundles.JSequenceBundle;
import gui.sequencebundles.SequenceBundleColorModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Map;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JViewport;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

/**
 *
 * @author rfs
 */
public final class MainFrame extends javax.swing.JFrame {
    MultipleAlignmentPanelExtension alignmentPanel;
    JSequenceBundle bundlesView;
	JScrollPane scrBundles;
    JSplitPane splitMain;
    JPanel panMain;
	JStatusBar stbStatus;
	private SequenceBundleAlignmentViewManager viewManager;
	SequenceGroupsPanel panGroups;
	ProgressView progressView=new ProgressView();
	ActionBundleExport actionBundleExport;
	ActionFileSave actionFileSave;
	StatusBarManager barManager;
	
    /**
     * Creates new form MainFrame
     */
    public MainFrame() {
		init();
	}

	public void init() {
		this.getContentPane().removeAll();
        initComponents(); // generated code
        myInitComponents(); // my custom code
	}
	
    private void myInitComponents() {
		panMain = new JPanel(new BorderLayout());
		panGroups = new SequenceGroupsPanel();
        mnuFileExit.setAction(new ActionFileExit());
        mnuImportAlignment.setAction(new ActionImportAlignment());
        mnuViewGroupings.setAction(new ActionViewGroupings(panMain, panGroups));
		mnuFileOpen.setAction(new ActionFileOpen());
		actionFileSave = new ActionFileSave();
		actionFileSave.setEnabled(false);
		mnuFileSave.setAction(actionFileSave);
		mnuFileClose.setAction(new ActionFileClose());
		actionBundleExport = new ActionBundleExport();
		mnuBundleExport.setAction(actionBundleExport);
		mnuOptionsColors.setAction(new ActionOptionsColors());
		
		JPanel southPanel = new JPanel(new BorderLayout());
		stbStatus = new JStatusBar(3, JStatusBar.ALIGN_LEFT);
		stbStatus.setPaneInfo(JStatusBar.ALL_PANES, JStatusBar.BORDER_STYLE_ETCHED, JStatusBar.AUTO_WIDTH);
		southPanel.add(stbStatus, BorderLayout.CENTER);
		southPanel.add(progressView,  BorderLayout.EAST);
		panMain.add(southPanel, BorderLayout.SOUTH);
        getContentPane().add(panMain);

		splitMain = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
		splitMain.setResizeWeight(0.75);
		splitMain.setDividerSize(8);
		alignmentPanel = new MultipleAlignmentPanelExtension();
		alignmentPanel.getAlignmentView().setLogoHeight(60);                    
		splitMain.setBottomComponent(alignmentPanel);
		bundlesView = new JSequenceBundle(AlvisDataModel.GAP_CHAR, alignmentPanel.getAlignmentView().getCharBoxSize()+2);
		scrBundles = new JScrollPane(bundlesView, JScrollPane.VERTICAL_SCROLLBAR_ALWAYS, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		scrBundles.getHorizontalScrollBar().setModel(alignmentPanel.getAlignmentScrollPane().getHorizontalScrollBar().getModel());
		splitMain.setTopComponent(scrBundles);
		viewManager = new SequenceBundleAlignmentViewManager();
		actionBundleExport.setSequenceBundle(bundlesView);	
		actionBundleExport.setEnabled(false);
		progressView.setModel(bundlesView.getProgressModel());		
		barManager = new StatusBarManager();
		Alvis.getInstance().getDataModel().addPropertyChangeListener(AlvisDataModel.PROPERTY_ALIGNMENT, barManager);
		pack();
		
		// Only initialize the component if there is data to show, so listen for change in the data model
        Alvis.getInstance().getDataModel().addPropertyChangeListener(AlvisDataModel.PROPERTY_ALIGNMENT, new PropertyChangeListener() {
            @Override
            public void propertyChange(PropertyChangeEvent evt) {
				if (evt.getNewValue()==null) {
					actionBundleExport.setEnabled(false);
					actionFileSave.setEnabled(false);
				} else {
					// every time the alignment changes, the sequence groups will change too
					MultipleAlignment newvalue = (MultipleAlignment)evt.getNewValue();					
					actionBundleExport.setEnabled(true);
					actionFileSave.setEnabled(true);
					bundlesView.setAutomaticRedraw(false);
					viewManager.setAlignment(newvalue);
					viewManager.setSequenceGroups(Alvis.getInstance().getDataModel().getSequenceGroups(), Alvis.getInstance().getDataModel().getColorModel());
					panGroups.setSequenceGroups(Alvis.getInstance().getDataModel().getSequenceGroups(), Alvis.getInstance().getDataModel().getColorModel());			
					panMain.add(splitMain, BorderLayout.CENTER);
					panMain.validate();
					bundlesView.setAutomaticRedraw(true);
					bundlesView.redraw();
				}
            }
        });
		
		Alvis.getInstance().getDataModel().addPropertyChangeListener(AlvisDataModel.PROPERTY_SEQUENCE_GROUPS, new PropertyChangeListener() {
			@Override
			public void propertyChange(PropertyChangeEvent evt) {
				// sequence groups can also change on their own (currently never happens)
				bundlesView.setAutomaticRedraw(false);
				viewManager.setSequenceGroups(Alvis.getInstance().getDataModel().getSequenceGroups(), Alvis.getInstance().getDataModel().getColorModel());
				panGroups.setSequenceGroups(Alvis.getInstance().getDataModel().getSequenceGroups(), Alvis.getInstance().getDataModel().getColorModel());
				bundlesView.setAutomaticRedraw(true);				
				bundlesView.redraw();
			}
		});

		Alvis.getInstance().getDataModel().addPropertyChangeListener(AlvisDataModel.PROPERTY_COLOR_MODEL, new PropertyChangeListener() {
			@Override
			public void propertyChange(PropertyChangeEvent evt) {
				bundlesView.setAutomaticRedraw(false);				
				viewManager.setSequenceGroups(Alvis.getInstance().getDataModel().getSequenceGroups(), Alvis.getInstance().getDataModel().getColorModel());
				panGroups.setSequenceGroups(Alvis.getInstance().getDataModel().getSequenceGroups(), Alvis.getInstance().getDataModel().getColorModel());
				bundlesView.setAutomaticRedraw(true);				
				bundlesView.redraw();
			}
		});
		
    }
    
	/**
	 * This method is called only if the whole data model changes. We cannot process that through normal events
	 * because that would lead to multiple redraws on the sequence bundle which is very expensive.
	 */
	public void dataModelChanged() {
		MultipleAlignment msa = Alvis.getInstance().getDataModel().getAlignment();
		if (msa==null) {
			actionBundleExport.setEnabled(false);	
			actionFileSave.setEnabled(false);
		} else {
			barManager = new StatusBarManager();
			barManager.update();
			actionBundleExport.setEnabled(true);
			actionFileSave.setEnabled(true);
			bundlesView.setAutomaticRedraw(false);
			viewManager.setAlignment(msa);
			viewManager.setSequenceGroups(Alvis.getInstance().getDataModel().getSequenceGroups(), Alvis.getInstance().getDataModel().getColorModel());
			panGroups.setSequenceGroups(Alvis.getInstance().getDataModel().getSequenceGroups(), Alvis.getInstance().getDataModel().getColorModel());
			panMain.add(splitMain, BorderLayout.CENTER);
			panMain.validate();
			bundlesView.setAutomaticRedraw(true);
			bundlesView.redraw();
		}
	}
    
    /**
     * This method is called from within the constructor to initialise the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        mnuMain = new javax.swing.JMenuBar();
        mnuFile = new javax.swing.JMenu();
        mnuFileOpen = new javax.swing.JMenuItem();
        mnuFileSave = new javax.swing.JMenuItem();
        mnuFileClose = new javax.swing.JMenuItem();
        jSeparator1 = new javax.swing.JPopupMenu.Separator();
        mnuImportAlignment = new javax.swing.JMenuItem();
        jSeparator2 = new javax.swing.JPopupMenu.Separator();
        mnuFileExit = new javax.swing.JMenuItem();
        mnuBundle = new javax.swing.JMenu();
        mnuBundleExport = new javax.swing.JMenuItem();
        mnuOptions = new javax.swing.JMenu();
        mnuOptionsColors = new javax.swing.JMenuItem();
        mnuView = new javax.swing.JMenu();
        mnuViewGroupings = new javax.swing.JCheckBoxMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Alvis");
        setPreferredSize(new java.awt.Dimension(1024, 768));

        mnuFile.setText("File");

        mnuFileOpen.setText("Open...");
        mnuFile.add(mnuFileOpen);

        mnuFileSave.setText("Save...");
        mnuFile.add(mnuFileSave);

        mnuFileClose.setText("Close");
        mnuFile.add(mnuFileClose);
        mnuFile.add(jSeparator1);

        mnuImportAlignment.setText("Import Alignment...");
        mnuFile.add(mnuImportAlignment);
        mnuFile.add(jSeparator2);

        mnuFileExit.setText("Exit");
        mnuFile.add(mnuFileExit);

        mnuMain.add(mnuFile);

        mnuBundle.setText("Bundle");

        mnuBundleExport.setText("Export as PNG...");
        mnuBundle.add(mnuBundleExport);

        mnuMain.add(mnuBundle);

        mnuOptions.setText("Options");

        mnuOptionsColors.setText("Colors...");
        mnuOptions.add(mnuOptionsColors);

        mnuMain.add(mnuOptions);

        mnuView.setText("View");

        mnuViewGroupings.setText("Groupings");
        mnuView.add(mnuViewGroupings);

        mnuMain.add(mnuView);

        setJMenuBar(mnuMain);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPopupMenu.Separator jSeparator1;
    private javax.swing.JPopupMenu.Separator jSeparator2;
    private javax.swing.JMenu mnuBundle;
    private javax.swing.JMenuItem mnuBundleExport;
    private javax.swing.JMenu mnuFile;
    private javax.swing.JMenuItem mnuFileClose;
    private javax.swing.JMenuItem mnuFileExit;
    private javax.swing.JMenuItem mnuFileOpen;
    private javax.swing.JMenuItem mnuFileSave;
    private javax.swing.JMenuItem mnuImportAlignment;
    private javax.swing.JMenuBar mnuMain;
    private javax.swing.JMenu mnuOptions;
    private javax.swing.JMenuItem mnuOptionsColors;
    private javax.swing.JMenu mnuView;
    private javax.swing.JCheckBoxMenuItem mnuViewGroupings;
    // End of variables declaration//GEN-END:variables


	private class SequenceBundleAlignmentViewManager {
		public SequenceBundleAlignmentViewManager() {
			matchAlignmentPanelSliderPosition();
			setupListeners();
		}

		private void setupListeners() {
			alignmentPanel.getSplitPane().addPropertyChangeListener(JSplitPane.DIVIDER_LOCATION_PROPERTY, new PropertyChangeListener(){
				@Override
				public void propertyChange(PropertyChangeEvent evt) {
					matchAlignmentPanelSliderPosition();
				}
			});

		}

		private void matchAlignmentPanelSliderPosition() {
			JSplitPane split = alignmentPanel.getSplitPane();
			int offsetX = split.getDividerLocation() + split.getDividerSize()/2;        
			bundlesView.setBundleIndent(offsetX);
		}

		public void setAlignment(MultipleAlignment alignment) {
			alignmentPanel.setAlignment(alignment);
			alignmentPanel.validate();
			bundlesView.setAlignment(alignment);
			// sync selection models
			bundlesView.setSequenceSelectionModel(alignmentPanel.getNameList().getSelectionModel()); 
			bundlesView.setAlignmentSelectionModel(alignmentPanel.getAlignmentView().getSelectionModel());
		}

		public void setSequenceGroups(Map<Sequence,Integer> groups, SequenceBundleColorModel groupColors) {
			alignmentPanel.setSequenceGroups(groups, groupColors);
			bundlesView.setSequenceGroups(groups);
			bundlesView.setBundleColorModel(groupColors);
		}
	}

	private class StatusBarManager implements PropertyChangeListener, ListSelectionListener{
		public StatusBarManager() {
	        Alvis.getInstance().getDataModel().addPropertyChangeListener(this);
			alignmentPanel.getNameList().addListSelectionListener(this);			
		}
		@Override
		public void propertyChange(PropertyChangeEvent evt) {
			update();
		}
		
		@Override
		public void valueChanged(ListSelectionEvent e) {
			update();
		}
		
		public void update() {
			MultipleAlignment newvalue = Alvis.getInstance().getDataModel().getAlignment();
			if (newvalue!=null) {
				stbStatus.setPaneText(0, newvalue.getSequenceCount() + " sequences");
				stbStatus.setPaneText(1, newvalue.getLength() + " columns");
			}
			int selectionCount = alignmentPanel.getNameList().getSelectedIndices().length;
			if (selectionCount>0) {
				stbStatus.setPaneText(2, selectionCount + " sequence" + (selectionCount>1?"s":"") + " selected");
			} else {
				stbStatus.setPaneText(2, "");
			}
		}
	}
}
