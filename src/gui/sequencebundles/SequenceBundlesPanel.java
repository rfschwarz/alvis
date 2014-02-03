/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.sequencebundles;

import com.general.containerModel.CollectionAdapter;
import com.general.containerModel.CollectionEvent;
import com.general.containerModel.CollectionListener;
import com.general.containerModel.impl.MapListenerDecorator;
import gui.sequencebundles.event.GridPoint;
import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import gui.sequencebundles.event.SequenceBundlesMouseListener;
import gui.sequencebundles.event.SequenceBundlesMouseEvent;
import de.biozentrum.bioinformatik.alignment.selection.AlignmentSelectionModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.image.BufferedImage;
import javax.swing.DefaultListSelectionModel;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.event.EventListenerList;
import com.general.gui.layers.WaitLayerUI;
import de.biozentrum.bioinformatik.sequence.Sequence;
import de.biozentrum.bioinformatik.sequence.SequenceAlphabet;
import gui.TransferableSequences;
import gui.sequencebundles.event.DefaultGridSelectionModel;
import gui.sequencebundles.event.GridSelectionModel;
import gui.sequencebundles.tooltip.SBToolTipPanel;
import gui.sequencebundles.tooltip.SBToolTipFactory;
import java.awt.AWTEvent;
import java.awt.Image;
import java.awt.Point;
import java.awt.datatransfer.Transferable;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JComponent;
import javax.swing.JLayer;
import javax.swing.JToolTip;
import javax.swing.ToolTipManager;
import javax.swing.TransferHandler;
import static javax.swing.TransferHandler.COPY;
import prefuse.util.ui.JCustomTooltip;
import res.AlvisResources;

/**
 *
 * @author rfs
 */
public class SequenceBundlesPanel extends JPanel {
    private final JLabel lblImageBundles = new SequenceBundlesImageViewer();
	private final JLabel lblImageLegend = new SequenceBundlesImageViewer();
	private SequenceBundlesRenderer renderer=null;
	private final EventListenerList listenerList = new EventListenerList();
	protected boolean isSelectionEnabled=true;
	protected GridPoint lastMouseGridPoint=GridPoint.invalidGridPoint();
	protected GridPoint currentMouseGridPoint=GridPoint.invalidGridPoint();
	protected final GridSelectionModel gridSelectionModel = new DefaultGridSelectionModel();
	protected ListSelectionModel sequenceSelectionModel = new DefaultListSelectionModel();
	protected AlignmentSelectionModel alignmentSelectionModel = null;
	private final JScrollPane scrBundles;
	private final JScrollPane scrLegend;
	private final JSplitPane splMain = new JSplitPane();
	private final WaitLayerUI<JSplitPane> waitLayerUI = new WaitLayerUI<>(AWTEvent.MOUSE_EVENT_MASK | AWTEvent.MOUSE_MOTION_EVENT_MASK);
	private SBToolTipPanel ttColHeader = SBToolTipFactory.createColHeaderToolTipPanel(SequenceBundlesPanel.this);
	private final SBToolTipPanel ttGridCell = SBToolTipFactory.createGridCellToolTipPanel(SequenceBundlesPanel.this);
	private SequenceBundlesEventManager eventManager;
	
	Map<Sequence, Integer> sequenceGroups;
	AbstractLegendRenderer legendRenderer;	
    final char gapChar;
	MultipleAlignment alignment;
	SequenceAlphabet alphabet;
	
	public SequenceBundlesPanel(char gapChar, int cellWidth){
		this(null, null, gapChar, cellWidth);
	}
	
    public SequenceBundlesPanel(MultipleAlignment alignment, Map<Sequence,Integer> sequenceGroups, char gapChar, int cellWidth) {
        this.gapChar = gapChar;
		this.scrBundles= new JScrollPane(lblImageBundles);
		this.scrLegend=new JScrollPane(lblImageLegend);
		this.eventManager = new SequenceBundlesEventManager(this);
		this.sequenceGroups=sequenceGroups;
		if (this.sequenceGroups==null) {
			this.sequenceGroups = new HashMap<>();
		}
        init();
		setAlignment(alignment);
		renderer =  new SequenceBundlesRenderer(this);						
		renderer.setCellWidth(cellWidth);
    }
	
    private void init() {
		ToolTipManager.sharedInstance().registerComponent(lblImageBundles);
		ToolTipManager.sharedInstance().registerComponent(lblImageLegend);
		ToolTipManager.sharedInstance().setInitialDelay(100);
		ToolTipManager.sharedInstance().setDismissDelay(5000);
		ToolTipManager.sharedInstance().setReshowDelay(0);
		this.lblImageBundles.setBackground(Color.WHITE);
		this.lblImageLegend.setBackground(Color.WHITE);
		this.setBackground(Color.WHITE);
		this.scrBundles.setBackground(Color.WHITE);
		this.scrBundles.getViewport().setBackground(Color.WHITE);
        this.scrBundles.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		this.scrBundles.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
		this.scrBundles.setBorder(null);
		this.scrLegend.getViewport().setBackground(Color.WHITE);
        this.scrLegend.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		this.scrLegend.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
		this.scrLegend.setBorder(null);
		this.scrBundles.setVerticalScrollBar(this.scrLegend.getVerticalScrollBar());
        this.lblImageBundles.setHorizontalAlignment(SwingConstants.LEFT);
		this.lblImageBundles.setVerticalAlignment(SwingConstants.TOP);
		this.lblImageBundles.setTransferHandler(new SequenceTransferHandler());
        this.lblImageLegend.setHorizontalAlignment(SwingConstants.LEFT);
		this.lblImageLegend.setVerticalAlignment(SwingConstants.TOP);
		this.splMain.setDividerSize(0);
		this.setLayout(new BorderLayout());
		this.splMain.setLeftComponent(this.scrLegend);
		this.splMain.setRightComponent(this.scrBundles);
		this.add(new JLayer<>(this.splMain, waitLayerUI), BorderLayout.CENTER);
		
		this.lblImageLegend.addMouseListener(new MouseAdapter(){
			@Override
			public void mouseClicked(MouseEvent e) {
				GridPoint p = renderer.pixelToGrid(e.getPoint());	
				p.x=GridPoint.HEADER;
				fireSequenceBundlesGridClickedEvent(new SequenceBundlesMouseEvent(e, p));
			}
		});

		this.lblImageBundles.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				GridPoint p = renderer.pixelToGrid(e.getPoint());	
				fireSequenceBundlesGridClickedEvent(new SequenceBundlesMouseEvent(e, p));
			}
			
			@Override
			public void mouseExited(MouseEvent e) {
				if (lastMouseGridPoint.isValidGridPoint()) {
					fireSequenceBundlesGridCellLeft(new SequenceBundlesMouseEvent(e, lastMouseGridPoint));
				}
				lastMouseGridPoint=GridPoint.invalidGridPoint();
			}
			
		});
		
		this.lblImageBundles.addMouseMotionListener(new MouseMotionAdapter() {
			@Override
			public void mouseMoved(MouseEvent e) {
				GridPoint p = renderer.pixelToGrid(e.getPoint());
				if (!p.equals(lastMouseGridPoint)) { // 
					if (lastMouseGridPoint.isValidGridPoint()) {
						fireSequenceBundlesGridCellLeft(new SequenceBundlesMouseEvent(e, lastMouseGridPoint));
					}
					if (p.isValidGridPoint()) { // grid position valid and has changed
						fireSequenceBundlesGridCellEntered(new SequenceBundlesMouseEvent(e, p));
					}
				}
				lastMouseGridPoint=p;
			}

			@Override
			public void mouseDragged(MouseEvent e) {
				JComponent c = (JComponent)e.getSource();
				TransferHandler h = c.getTransferHandler();
				h.exportAsDrag(c, e, TransferHandler.COPY);
			}
		});
        
		this.lblImageLegend.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e){
				currentMouseGridPoint = new GridPoint(GridPoint.HEADER, renderer.pixelToGrid(e.getPoint()).y);
			}
			@Override
			public void mouseExited(MouseEvent e){
				currentMouseGridPoint = new GridPoint(GridPoint.invalidGridPoint());
			}
			
		});
		
		this.gridSelectionModel.addGridSelectionListener(eventManager.gridSelectionListener);
		this.addSequenceBundlesMouseListener(eventManager.mouseEventListener); // fires selection events
		setSequenceSelectionModel(new DefaultListSelectionModel());
	}

	protected void updateSelectionLayer() {
		renderer.renderSelectionMarkers(gridSelectionModel.cellSelectionIterator());
		composeAndShowImages();

	}
	
	public void setBundlesIndent(int indent){
		//renderer.setBundleIndent(indent);
		splMain.setDividerLocation(indent);
	}
	
    public void redraw() {
		waitLayerUI.start();
		BaseLayerRenderWorker renderWorker = new BaseLayerRenderWorker();
		renderWorker.execute();
    }
	
	void drawSelectedBundles(int[] selection) {
		if (renderer!=null) { // before we can select anything we need to have drawn something
			SelectionLayerRenderWorker renderWorker = new SelectionLayerRenderWorker(selection);
			renderWorker.execute();
		}
	}
	
	private void fillToRight(Graphics2D g, BufferedImage img, int offset) {
		for (int i=0;i<Math.ceil((float)renderer.getDrawingAreaWidth()/img.getWidth());i++) {
			g.drawImage(img, offset + i * img.getWidth(),0, null);
		}
	}
	
	void composeAndShowImages() {
		// draw main bundles image
		BufferedImage img = new BufferedImage(renderer.getDrawingAreaWidth(), renderer.getDrawingAreaHeight(), BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = img.createGraphics();
		fillToRight(g, renderer.getBackgroundImageHorizontalLines(),0);
		fillToRight(g, renderer.getBackgroundImageVerticalLines(), 0);		
		g.drawImage(renderer.getBackgroundImageColumnHeader(), 0,0, null);
		g.drawImage(renderer.getSequenceImage(),0,0,null);
		g.drawImage(renderer.getSelectedSequenceImage(),0,0,null);
		g.drawImage(renderer.getSelectionMarkerLayer(),0,0,null);
		if (currentMouseGridPoint.isWithinGridPoint()) {
			int x = renderer.columnToXLeft(currentMouseGridPoint.x);
			int y = renderer.rowToYTop(currentMouseGridPoint.y);
			g.drawImage(renderer.getSelectionCaret(), x , y, null);
		}
		g.dispose();
		
		this.lblImageBundles.setHorizontalAlignment(SwingConstants.LEFT);
		this.lblImageBundles.setVerticalAlignment(SwingConstants.TOP); // important for computing coordinates
		this.lblImageBundles.setText("");
		this.lblImageBundles.setIcon(new ImageIcon(img));

		// draw legend image
		BufferedImage img2 = new BufferedImage(renderer.getDrawingAreaWidth(), renderer.getDrawingAreaHeight(), BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2 = img2.createGraphics();
		fillToRight(g2, renderer.getBackgroundImageHorizontalLines(), renderer.OFFSET_X);
		g2.drawImage(renderer.getBackgroundImageLegend(), 0,0,null);
		g2.dispose();
		
		this.lblImageLegend.setHorizontalAlignment(SwingConstants.LEFT);
		this.lblImageLegend.setVerticalAlignment(SwingConstants.TOP); // important for computing coordinates
		this.lblImageLegend.setText("");
		this.lblImageLegend.setIcon(new ImageIcon(img2));
		
		//System.out.println("compose");
	}
	
	// event support
	public void addSequenceBundlesMouseListener(SequenceBundlesMouseListener listener) {
	  listenerList.add(SequenceBundlesMouseListener.class, listener);
	}
	public void removeSequenceBundlesMouseListener(SequenceBundlesMouseListener listener) {
	  listenerList.remove(SequenceBundlesMouseListener.class, listener);
	}
  
	void fireSequenceBundlesGridClickedEvent(SequenceBundlesMouseEvent evt) {
		Object[] listeners = listenerList.getListenerList();
		for (int i = 0; i < listeners.length; i = i+2) {
			if (listeners[i] == SequenceBundlesMouseListener.class) {
				((SequenceBundlesMouseListener) listeners[i+1]).sequenceBundleGridClicked(evt);
			}
		}
	}	

	void fireSequenceBundlesGridCellEntered(SequenceBundlesMouseEvent evt) {
		Object[] listeners = listenerList.getListenerList();
		for (int i = 0; i < listeners.length; i = i+2) {
			if (listeners[i] == SequenceBundlesMouseListener.class) {
				((SequenceBundlesMouseListener) listeners[i+1]).sequenceBundleGridCellEntered(evt);
			}
		}
	}	

	void fireSequenceBundlesGridCellLeft(SequenceBundlesMouseEvent evt) {
		Object[] listeners = listenerList.getListenerList();
		for (int i = 0; i < listeners.length; i = i+2) {
			if (listeners[i] == SequenceBundlesMouseListener.class) {
				((SequenceBundlesMouseListener) listeners[i+1]).sequenceBundleGridCellLeft(evt);
			}
		}
	}	

	public void clearSelection() {
		gridSelectionModel.clearSelection();
		sequenceSelectionModel.clearSelection();
		if (alignmentSelectionModel!=null) {
			alignmentSelectionModel.deselectAll();
		}
	}


	/**
	 * @return the isSelectionEnabled
	 */
	public boolean isIsSelectionEnabled() {
		return isSelectionEnabled;
	}

	/**
	 * @param isSelectionEnabled the isSelectionEnabled to set
	 */
	public void setIsSelectionEnabled(boolean isSelectionEnabled) {
		if (!isSelectionEnabled && this.isSelectionEnabled) {
			clearSelection();
		}
		this.isSelectionEnabled = isSelectionEnabled;
	}

	/**
	 * @return the sequenceSelectionModel
	 */
	public ListSelectionModel getSequenceSelectionModel() {
		return sequenceSelectionModel;
	}

	/**
	 * @param sequenceSelectionModel the sequenceSelectionModel to set
	 */
	public void setSequenceSelectionModel(ListSelectionModel lsm) {
		this.sequenceSelectionModel = lsm;
		sequenceSelectionModel.addListSelectionListener(eventManager.sequenceSelectionListener);
	}

	/**
	 * @return the scrBundles
	 */
	public JScrollPane getBundlesScrollPane() {
		return scrBundles;
	}

	/**
	 * @return the alignment
	 */
	public MultipleAlignment getAlignment() {
		return alignment;
	}

	/**
	 * @param alignment the alignment to set
	 */
	public void setAlignment(MultipleAlignment alignment) {
		this.clearSelection();
		this.alignment = alignment;
		if (alignment!=null) {
			legendRenderer = AbstractLegendRenderer.createDefaultLegendRenderer(this.alignment.getAlphabet());
		} else {
			legendRenderer = AbstractLegendRenderer.createDefaultLegendRenderer(new SequenceAlphabet());
		}
		// renderer can modify the alphabet, therefore
		this.alphabet = legendRenderer.getAlphabet();
		ttColHeader = SBToolTipFactory.createColHeaderToolTipPanel(this);
		if (alignment!=null) {
			renderer.init();
			redraw();
		} else {
			// todo: implement show blank screen
		}
	}

	/**
	 * @return the alignmentSelectionModel
	 */
	public AlignmentSelectionModel getAlignmentSelectionModel() {
		return alignmentSelectionModel;
	}

	/**
	 * @param alignmentSelectionModel the alignmentSelectionModel to set
	 */
	public void setAlignmentSelectionModel(AlignmentSelectionModel asm) {
		this.alignmentSelectionModel = asm;
		this.alignmentSelectionModel.addAlignmentSelectionListener(eventManager.alignmentSelectionListener);
	}

	/**
	 * @return the alphabet
	 */
	public SequenceAlphabet getAlphabet() {
		return alphabet;
	}

	/**
	 * @return the gapChar
	 */
	public char getGapChar() {
		return gapChar;
	}

	/**
	 * @return the currentMouseGridPoint
	 */
	public GridPoint getCurrentMouseGridPoint() {
		return currentMouseGridPoint;
	}

	/**
	 * @return the sequenceGroups
	 */
	public Map<Sequence, Integer> getSequenceGroups() {
		return sequenceGroups;
	}

	/**
	 * @param sequenceGroups the sequenceGroups to set
	 */
	public void setSequenceGroups(Map<Sequence, Integer> sequenceGroups) {
		MapListenerDecorator l = MapListenerDecorator.getInstance(sequenceGroups);
		l.addCollectionListener(new CollectionListener() {
			private void process(CollectionEvent e) {
				if (!e.getValueIsAdjusting()) {
					renderer.init();
					redraw();
				}
			}
			@Override
			public void collectionChanged(CollectionEvent e) {
				process(e);
			}		
			@Override
			public void itemAdded(CollectionEvent e) {
				process(e);
			}
			@Override
			public void itemRemoved(CollectionEvent e) {
				process(e);
			}
			@Override
			public void itemChanged(CollectionEvent e) {
				process(e);
			}
		});
		this.sequenceGroups=l;
	}

	
	// Threaded helper classes for rendering
	private class BaseLayerRenderWorker extends SwingWorker {
		@Override
		protected Object doInBackground() throws Exception {
			renderer.renderBackground();
			renderer.renderAllSequences();
			return null;
		}
    
		@Override
		public void done() {
			try {
				get();
			} catch (Exception ex) {
				ex.printStackTrace();
			}
			composeAndShowImages();
			waitLayerUI.stop();			
		}

	};
	
	private class SelectionLayerRenderWorker extends SwingWorker {
		int[] selectedIndices;
		public SelectionLayerRenderWorker(int[] selectedIndices) {
			this.selectedIndices = selectedIndices;
		}

		@Override
		protected Object doInBackground() throws Exception {
			renderer.renderSelectedSequences(selectedIndices);
			return null;
		}
		
		@Override
		protected void done() {
			composeAndShowImages();
		}	
	}
	
	private class SequenceBundlesImageViewer extends JLabel {
		SBToolTipPanel tt=SBToolTipFactory.createEmptyPanel();
		
		@Override
		public JToolTip createToolTip() {
			if (lastMouseGridPoint!=currentMouseGridPoint) { // cell changed
				if (currentMouseGridPoint.isColHeader()) {
					tt = ttColHeader;
				} 
				if (currentMouseGridPoint.isWithinGridPoint()){
					tt = ttGridCell;
				} 
			}
			tt.updateView();
			JCustomTooltip ctt = new JCustomTooltip(this, tt, false);
			ctt.setOpaque(false);
			return ctt;
		}
		
		@Override
		public Point getToolTipLocation(MouseEvent event) {
			Point p = event.getPoint();
			p.translate(10, 10);
			return p;
		}

		@Override
		public String getToolTipText(MouseEvent event) {
			if (!currentMouseGridPoint.isValidGridPoint() || currentMouseGridPoint.isRowHeader()) return null;
			return ""; // important otherwise createToolTip doesn't get called
		}	
	}

	private class SequenceTransferHandler extends TransferHandler {
		int seqCount=0;
		
		@Override
		public int getSourceActions(JComponent c) {
			return COPY;
		}

		@Override
		public Transferable createTransferable(JComponent c) {
			int[] selectedIndices = eventManager.gridPointToSequenceIndices(currentMouseGridPoint);
			seqCount=selectedIndices.length;
			Sequence[] selectedSequences = new Sequence[selectedIndices.length];
			for (int i=0;i<selectedIndices.length;i++){
				selectedSequences[i]=alignment.getSequence(selectedIndices[i]);
			}
			return new TransferableSequences(selectedSequences);
		}

		@Override
		public void exportDone(JComponent c, Transferable t, int action) {
			seqCount=0;
		}

		@Override
		public Image getDragImage() {
			return AlvisResources.createDnDIcon(seqCount);
		}
		
		
	}
	
}
