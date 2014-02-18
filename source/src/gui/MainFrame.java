/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui;

import gui.actions.ActionFileOpen;
import gui.actions.ActionFileSave;
import gui.actions.ActionBundleAutoRedraw;
import gui.actions.ActionBundleRedraw;
import gui.actions.ActionFileOpenHistory;
import gui.actions.ActionBundleExport;
import gui.actions.ActionImportAlignment;
import gui.actions.ActionViewGroupings;
import gui.actions.ActionBundleShowConsensus;
import gui.actions.ActionOptionsColors;
import gui.actions.ActionFileClose;
import gui.actions.ActionFileExit;
import alvis.*;
import com.general.containerModel.CollectionEvent;
import com.general.containerModel.CollectionListener;
import com.general.containerModel.impl.MapListenerDecorator;
import com.general.gui.controls.JStatusBar;
import com.general.gui.progress.DefaultProgressable;
import com.general.gui.progress.ProgressView;
import com.general.gui.progress.Progressable;
import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import de.biozentrum.bioinformatik.sequence.Sequence;
import gui.actions.ActionFileExportFisherScores;
import gui.actions.ActionGroupsAutoAssign;
import gui.sequencebundle.JSequenceBundle;
import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;
import java.util.Map;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.BorderFactory;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

/**
 *
 * @author rfs
 */
public final class MainFrame extends javax.swing.JFrame {
    MultipleAlignmentPanelExtension alignmentPanel;
	SequenceGroupsPanel groupsPanel;
	
    JSequenceBundle bundlesView;
	JScrollPane scrBundles;
    JSplitPane splitMain;
    JPanel panMain;
	JStatusBar stbStatus;
	ProgressView progressView;
	ActionBundleExport actionBundleExport;
	ActionFileSave actionFileSave;
	StatusBarManager barManager;
	AlignmentPropertyHandler alignmentPropertyHandler;
	SequenceGroupsPropertyHandler sequenceGroupsPropertyHandler;
	GroupColorsPropertyHandler groupColorsPropertyHandler;
	private ActionBundleRedraw actionBundleRedraw;
	private final JMenuItem[] mnuFileOpenHistory = new JMenuItem[4];
	
    /**
     * Creates new form MainFrame
     */
    public MainFrame() {
		init();
	}

	public void init() {
		this.addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosed(WindowEvent e) {
				Alvis.getInstance().exit();
			}
		});
		barManager = new StatusBarManager();
		alignmentPropertyHandler = new AlignmentPropertyHandler();
		sequenceGroupsPropertyHandler = new SequenceGroupsPropertyHandler();
		groupColorsPropertyHandler = new GroupColorsPropertyHandler();
		
		this.getContentPane().removeAll();
        initComponents(); // generated code
        myInitComponents(); // my custom code
		
		barManager.registerListeners();
	}
	
    private void myInitComponents() {
		progressView=new ProgressView(this);
		progressView.getContentPane().setBackground(GUIConstants.BACKGROUND_COLOR);
		progressView.setBorder(BorderFactory.createLineBorder(GUIConstants.BORDER_COLOR));
		panMain = new JPanel(new BorderLayout());
		groupsPanel = new SequenceGroupsPanel(Alvis.getInstance().getDataModel().getAlignment(), Alvis.getInstance().getDataModel().getSequenceGroups(), Alvis.getInstance().getDataModel().getColorModel());
        mnuFileExit.setAction(new ActionFileExit());
        mnuImportAlignment.setAction(new ActionImportAlignment());
        mnuViewGroupings.setAction(new ActionViewGroupings(panMain, groupsPanel));
		mnuFileOpen.setAction(new ActionFileOpen());
		actionFileSave = new ActionFileSave();
		actionFileSave.setEnabled(false);
		mnuFileSave.setAction(actionFileSave);
		mnuFileClose.setAction(new ActionFileClose());
		actionBundleExport = new ActionBundleExport();
		mnuBundleExport.setAction(actionBundleExport);
		mnuOptionsColors.setAction(new ActionOptionsColors());
		for (int i=0;i<mnuFileOpenHistory.length;i++) {
			mnuFileOpenHistory[i]=new JMenuItem(new ActionFileOpenHistory(i));
			mnuFileHistory.add(mnuFileOpenHistory[i]);
		}
		mnuGroupsAutoAssign.setAction(new ActionGroupsAutoAssign());
		mnuFileExportFisherScores.setAction(new ActionFileExportFisherScores());
		
		JPanel southPanel = new JPanel(new BorderLayout());
		stbStatus = new JStatusBar(3, JStatusBar.ALIGN_LEFT);
		stbStatus.setPaneInfo(JStatusBar.ALL_PANES, JStatusBar.BORDER_STYLE_ETCHED, JStatusBar.AUTO_WIDTH);
		southPanel.add(stbStatus, BorderLayout.CENTER);
		panMain.add(southPanel, BorderLayout.SOUTH);
        getContentPane().add(panMain);
		progressView.setAnchor(panMain, ProgressView.ANCHOR_BOTTOM | ProgressView.ANCHOR_INSIDE_X | ProgressView.ANCHOR_INSIDE_Y | ProgressView.ANCHOR_RIGHT);
		
		splitMain = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
		splitMain.setResizeWeight(0.75);
		splitMain.setDividerSize(8);
		alignmentPanel = new MultipleAlignmentPanelExtension();
		alignmentPanel.getAlignmentView().setLogoHeight(60);  
		alignmentPanel.getSplitPane().addPropertyChangeListener(JSplitPane.DIVIDER_LOCATION_PROPERTY, new PropertyChangeListener(){
			@Override
			public void propertyChange(PropertyChangeEvent evt) {
				adjustBundleIndent();
			}
		});
		alignmentPanel.setColorModel(Alvis.getInstance().getDataModel().getColorModel());
		
		splitMain.setBottomComponent(alignmentPanel);
		bundlesView = new JSequenceBundle(AlvisDataModel.GAP_CHAR, alignmentPanel.getAlignmentView().getCharBoxSize()+2);
		scrBundles = new JScrollPane(bundlesView, JScrollPane.VERTICAL_SCROLLBAR_ALWAYS, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		scrBundles.getHorizontalScrollBar().setModel(alignmentPanel.getAlignmentScrollPane().getHorizontalScrollBar().getModel());
		splitMain.setTopComponent(scrBundles);
		actionBundleExport.setSequenceBundle(bundlesView);	
		actionBundleExport.setEnabled(false);
		actionBundleRedraw = new ActionBundleRedraw(bundlesView);
		mnuBundleRedraw.setAction(actionBundleRedraw);
		actionBundleRedraw.setEnabled(false);
		mnuBundleConsensus.setAction(new ActionBundleShowConsensus(bundlesView));
		mnuBundleAutoRedraw.setAction(new ActionBundleAutoRedraw(bundlesView));
		progressView.addModel(bundlesView.getProgressModel());		
		
		adjustBundleIndent();
		pack();
		
		mnuFile.add(new AbstractAction(){
			@Override
			public void actionPerformed(ActionEvent e) {
				final DefaultProgressable prog = new DefaultProgressable();
				prog.setIndeterminate(false);
				prog.setStatusText("test");
				prog.setMinimum(0);
				prog.setMaximum(100);
				addProgressable(prog);
				prog.setState(Progressable.STATE_RUNNING);								
				SwingWorker<Object,Integer> test = new SwingWorker<Object,Integer>() {
					
					@Override
					protected Object doInBackground() throws Exception {
						for (int i=0;i<=100;i++){
							Thread.sleep(500);
							publish(i);							
						}
						return null;
					}

					@Override
					protected void process(List<Integer> chunks) {
						prog.setValue(chunks.get(0));
					}

					
					@Override
					protected void done() {
						prog.setState(Progressable.STATE_IDLE);
						removeProgressable(prog);
					}
				};
				test.execute();
			}
			
		});
		
    }
    
	private void adjustBundleIndent() {
		JSplitPane split = alignmentPanel.getSplitPane();
		int offsetX = split.getDividerLocation() + split.getDividerSize()/2;        
		bundlesView.setBundleIndent(offsetX);
	}
	
	public void addProgressable(Progressable model) {
		progressView.addModel(model);
	}
	public void removeProgressable(Progressable model){
		progressView.removeModel(model);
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
			actionBundleRedraw.setEnabled(false);
		} else {
			mnuGroupsAutoAssign.setAction(new ActionGroupsAutoAssign());
			barManager.registerListeners();
			barManager.update();
			
			actionBundleExport.setEnabled(true);
			actionFileSave.setEnabled(true);
			actionBundleRedraw.setEnabled(true);
			
			alignmentPanel.setAlignment(msa);
			alignmentPanel.validate();
			alignmentPanel.setSequenceGroups(Alvis.getInstance().getDataModel().getSequenceGroups()); 
			alignmentPanel.setColorModel(Alvis.getInstance().getDataModel().getColorModel());
			
			bundlesView.setAutomaticRedraw(false);
			bundlesView.setAlignment(msa);
			bundlesView.setSequenceGroups(Alvis.getInstance().getDataModel().getSequenceGroups());
			bundlesView.setSequenceBundleColorModel(Alvis.getInstance().getDataModel().getColorModel());
			bundlesView.setSequenceSelectionModel(alignmentPanel.getNameList().getSelectionModel()); 
			bundlesView.setAlignmentSelectionModel(alignmentPanel.getAlignmentView().getSelectionModel());
			bundlesView.setAutomaticRedraw(true);
			bundlesView.redraw();
	
			groupsPanel.setSequences(Alvis.getInstance().getDataModel().getAlignment());
			groupsPanel.setSequenceGroups(Alvis.getInstance().getDataModel().getSequenceGroups());
			groupsPanel.setSequenceBundleColorModel(Alvis.getInstance().getDataModel().getColorModel());

			panMain.add(splitMain, BorderLayout.CENTER);
			panMain.validate();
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
        mnuFileHistory = new javax.swing.JMenu();
        mnuFileSave = new javax.swing.JMenuItem();
        mnuFileClose = new javax.swing.JMenuItem();
        jSeparator1 = new javax.swing.JPopupMenu.Separator();
        mnuImportAlignment = new javax.swing.JMenuItem();
        mnuFileExportFisherScores = new javax.swing.JMenuItem();
        jSeparator2 = new javax.swing.JPopupMenu.Separator();
        mnuFileExit = new javax.swing.JMenuItem();
        mnuBundle = new javax.swing.JMenu();
        mnuBundleConsensus = new javax.swing.JCheckBoxMenuItem();
        mnuBundleAutoRedraw = new javax.swing.JCheckBoxMenuItem();
        mnuBundleRedraw = new javax.swing.JMenuItem();
        jSeparator3 = new javax.swing.JPopupMenu.Separator();
        mnuBundleExport = new javax.swing.JMenuItem();
        mnuGroups = new javax.swing.JMenu();
        mnuGroupsAutoAssign = new javax.swing.JMenuItem();
        mnuOptions = new javax.swing.JMenu();
        mnuOptionsColors = new javax.swing.JMenuItem();
        mnuView = new javax.swing.JMenu();
        mnuViewGroupings = new javax.swing.JCheckBoxMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Alvis");
        setPreferredSize(new java.awt.Dimension(1024, 768));

        mnuFile.setText("File");

        mnuFileOpen.setText("Open...");
        mnuFile.add(mnuFileOpen);

        mnuFileHistory.setText("Open recent file...");
        mnuFile.add(mnuFileHistory);

        mnuFileSave.setText("Save...");
        mnuFile.add(mnuFileSave);

        mnuFileClose.setText("Close");
        mnuFile.add(mnuFileClose);
        mnuFile.add(jSeparator1);

        mnuImportAlignment.setText("Import Alignment...");
        mnuFile.add(mnuImportAlignment);

        mnuFileExportFisherScores.setText("Export Fisher scores...");
        mnuFile.add(mnuFileExportFisherScores);
        mnuFile.add(jSeparator2);

        mnuFileExit.setText("Exit");
        mnuFile.add(mnuFileExit);

        mnuMain.add(mnuFile);

        mnuBundle.setText("Bundle");

        mnuBundleConsensus.setText("Show consensus");
        mnuBundle.add(mnuBundleConsensus);

        mnuBundleAutoRedraw.setSelected(true);
        mnuBundleAutoRedraw.setText("Auto redraw");
        mnuBundle.add(mnuBundleAutoRedraw);

        mnuBundleRedraw.setText("Redraw");
        mnuBundle.add(mnuBundleRedraw);
        mnuBundle.add(jSeparator3);

        mnuBundleExport.setText("Export as PNG...");
        mnuBundle.add(mnuBundleExport);

        mnuMain.add(mnuBundle);

        mnuGroups.setText("Groups");

        mnuGroupsAutoAssign.setText("Auto assign...");
        mnuGroups.add(mnuGroupsAutoAssign);

        mnuMain.add(mnuGroups);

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
    private javax.swing.JPopupMenu.Separator jSeparator3;
    private javax.swing.JMenu mnuBundle;
    private javax.swing.JCheckBoxMenuItem mnuBundleAutoRedraw;
    private javax.swing.JCheckBoxMenuItem mnuBundleConsensus;
    private javax.swing.JMenuItem mnuBundleExport;
    private javax.swing.JMenuItem mnuBundleRedraw;
    private javax.swing.JMenu mnuFile;
    private javax.swing.JMenuItem mnuFileClose;
    private javax.swing.JMenuItem mnuFileExit;
    private javax.swing.JMenuItem mnuFileExportFisherScores;
    private javax.swing.JMenu mnuFileHistory;
    private javax.swing.JMenuItem mnuFileOpen;
    private javax.swing.JMenuItem mnuFileSave;
    private javax.swing.JMenu mnuGroups;
    private javax.swing.JMenuItem mnuGroupsAutoAssign;
    private javax.swing.JMenuItem mnuImportAlignment;
    private javax.swing.JMenuBar mnuMain;
    private javax.swing.JMenu mnuOptions;
    private javax.swing.JMenuItem mnuOptionsColors;
    private javax.swing.JMenu mnuView;
    private javax.swing.JCheckBoxMenuItem mnuViewGroupings;
    // End of variables declaration//GEN-END:variables

	private class GroupColorsPropertyHandler implements PropertyChangeListener {

		GroupColorsPropertyHandler() {
			Alvis.getInstance().getDataModel().addPropertyChangeListener(AlvisDataModel.PROPERTY_COLOR_MODEL, this);
		}
		
		@Override
		public void propertyChange(PropertyChangeEvent evt) {
			bundlesView.setSequenceBundleColorModel(Alvis.getInstance().getDataModel().getColorModel());
			groupsPanel.setSequenceBundleColorModel(Alvis.getInstance().getDataModel().getColorModel());
			alignmentPanel.setColorModel(Alvis.getInstance().getDataModel().getColorModel());
		}
	}
	
	private class SequenceGroupsPropertyHandler implements PropertyChangeListener, CollectionListener {

		SequenceGroupsPropertyHandler() {
			Alvis.getInstance().getDataModel().addPropertyChangeListener(AlvisDataModel.PROPERTY_SEQUENCE_GROUPS, this);
			MapListenerDecorator.getInstance(Alvis.getInstance().getDataModel().getSequenceGroups()).addCollectionListener(this);
		}

		@Override
		public void propertyChange(PropertyChangeEvent evt) {
			// sequence groups can also change on their own (currently never happens)
			bundlesView.setSequenceGroups(Alvis.getInstance().getDataModel().getSequenceGroups());
			groupsPanel.setSequenceGroups(Alvis.getInstance().getDataModel().getSequenceGroups());
			alignmentPanel.setSequenceGroups(Alvis.getInstance().getDataModel().getSequenceGroups());
		}

		private void processEvent(CollectionEvent e) {
			if (!e.getValueIsAdjusting()) {
				Map<Sequence, Integer> groups = (Map)e.getSource();
				bundlesView.setSequenceGroups(groups);
				alignmentPanel.setSequenceGroups(groups);
				// don't update groupsPanel here, it listens for events by itself
			}
		}

		@Override
		public void itemAdded(CollectionEvent e) {
			processEvent(e);
		}

		@Override
		public void itemRemoved(CollectionEvent e) {
			processEvent(e);		
		}

		@Override
		public void itemChanged(CollectionEvent e) {
			processEvent(e);		
		}

		@Override
		public void collectionChanged(CollectionEvent e) {
			processEvent(e);		
		}
	}

	private class AlignmentPropertyHandler implements PropertyChangeListener{

		AlignmentPropertyHandler() {
			Alvis.getInstance().getDataModel().addPropertyChangeListener(AlvisDataModel.PROPERTY_ALIGNMENT, this);
		}
				
		@Override
		public void propertyChange(PropertyChangeEvent evt) {
			MultipleAlignment newvalue = (MultipleAlignment)evt.getNewValue();								
			if (newvalue==null) {
				actionBundleExport.setEnabled(false);
				actionFileSave.setEnabled(false);
				actionBundleRedraw.setEnabled(false);
			} else {
				actionBundleExport.setEnabled(true);
				actionFileSave.setEnabled(true);
				actionBundleRedraw.setEnabled(true);
				bundlesView.setAutomaticRedraw(false);

				alignmentPanel.setAlignment(newvalue);
				alignmentPanel.validate();
				bundlesView.setAlignment(newvalue);

				// sync selection models
				bundlesView.setSequenceSelectionModel(alignmentPanel.getNameList().getSelectionModel()); 
				bundlesView.setAlignmentSelectionModel(alignmentPanel.getAlignmentView().getSelectionModel());

				panMain.add(splitMain, BorderLayout.CENTER);
				panMain.validate();
				bundlesView.setAutomaticRedraw(true);
				bundlesView.redraw();
			}
			groupsPanel.setSequences(newvalue);			
		}
	}

	private final class StatusBarManager implements PropertyChangeListener, ListSelectionListener{
		public StatusBarManager() {
		}
		
		public void registerListeners() {
	        Alvis.getInstance().getDataModel().addPropertyChangeListener(AlvisDataModel.PROPERTY_ALIGNMENT, this);
			if (alignmentPanel!=null) {
				alignmentPanel.getNameList().addListSelectionListener(this);			
			}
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
			if (alignmentPanel!=null) {
				int selectionCount = alignmentPanel.getNameList().getSelectedIndices().length;
				if (selectionCount>0) {
					stbStatus.setPaneText(2, selectionCount + " sequence" + (selectionCount>1?"s":"") + " selected");
				} else {
					stbStatus.setPaneText(2, "");
				}
			}
		}
	}
}
