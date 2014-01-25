/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.sequencebundles;

import gui.sequencebundles.tooltip.GridCellToolTipPanel;
import gui.sequencebundles.event.GridPoint;
import com.general.utils.GeneralTools;
import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import gui.event.SequenceBundlesMouseListener;
import gui.event.SequenceBundlesMouseEvent;
import de.biozentrum.bioinformatik.alignment.MultipleAlignmentPanel;
import de.biozentrum.bioinformatik.alignment.selection.AlignmentSelectionModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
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
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import res.ResourceManager;
import com.general.gui.layers.WaitLayerUI;
import de.biozentrum.bioinformatik.alignment.events.AlignmentSelectionEvent;
import de.biozentrum.bioinformatik.alignment.events.AlignmentSelectionListener;
import de.biozentrum.bioinformatik.alignment.selection.DefaultAlignmentSelectionModel;
import de.biozentrum.bioinformatik.sequence.SequenceAlphabet;
import gui.sequencebundles.event.DefaultGridSelectionModel;
import gui.sequencebundles.event.GridSelectionEvent;
import gui.sequencebundles.event.GridSelectionListener;
import gui.sequencebundles.event.GridSelectionModel;
import gui.sequencebundles.tooltip.SBToolTipPanel;
import gui.sequencebundles.tooltip.SBToolTipFactory;
import java.awt.AWTEvent;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLayer;
import javax.swing.JToolTip;
import javax.swing.ToolTipManager;
import javax.swing.border.Border;
import javax.swing.border.EtchedBorder;
import prefuse.util.ui.JCustomTooltip;

/**
 *
 * @author rfs
 */
public class SequenceBundlesView extends JPanel implements SequenceBundlesMouseListener {
    private final JLabel lblImageBundles = new SequenceBundlesImageViewer();
	private final JLabel lblImageLegend = new SequenceBundlesImageViewer();
    private final char gapChar;
	private SequenceBundlesRenderer renderer=null;
	private final EventListenerList listenerList = new EventListenerList();
	private boolean isSelectionEnabled=true;
	private GridPoint lastMouseGridPoint=GridPoint.invalidGridPoint();
	private GridPoint currentMouseGridPoint=GridPoint.invalidGridPoint();
	private final GridSelectionModel gridSelectionModel = new DefaultGridSelectionModel();
	private ListSelectionModel sequenceSelectionModel = new DefaultListSelectionModel();
	private AlignmentSelectionModel alignmentSelectionModel = null;
	private final JScrollPane scrBundles;
	private final JScrollPane scrLegend;
	private final JSplitPane splMain = new JSplitPane();
	private final WaitLayerUI<JSplitPane> waitLayerUI = new WaitLayerUI<>(AWTEvent.MOUSE_EVENT_MASK | AWTEvent.MOUSE_MOTION_EVENT_MASK);
	private MultipleAlignment alignment;
	private SequenceAlphabet alphabet;
	private AbstractLegendRenderer legendRenderer;
	private boolean alignmentSelectionIsUpdating;
	private int cellWidth;
	SBToolTipPanel ttColHeader = SBToolTipFactory.createColHeaderToolTipPanel(SequenceBundlesView.this);
	SBToolTipPanel ttGridCell = SBToolTipFactory.createGridCellToolTipPanel(SequenceBundlesView.this);
		
	
	
	public SequenceBundlesView(char gapChar, int cellWidth){
		this(null, gapChar, cellWidth);
	}
	
    public SequenceBundlesView(MultipleAlignment alignment, char gapChar, int cellWidth) {
        this.gapChar = gapChar;
		this.cellWidth = cellWidth;
		this.scrBundles= new JScrollPane(lblImageBundles);
		this.scrLegend=new JScrollPane(lblImageLegend);
        init();
		setAlignment(alignment);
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
		});
        
		this.gridSelectionModel.addGridSelectionListener(new GridSelectionListener() {
			@Override
			public void valueChanged(GridSelectionEvent e) {
				if (!e.getValueIsAdjusting()) {
					System.out.println("selection changed [not adjusting]");
					updateSequenceSelectionModel(e.getFirstPoint(), e.getLastPoint());
					updateSelectionLayer();
				} else {
					System.out.println("selection changed [adjusting]");					
				}
			}
		});
		
		this.addSequenceBundlesMouseListener(this); // fires selection events
		setSequenceSelectionModel(new DefaultListSelectionModel());
	}

	private void updateSelectionLayer() {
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
	
	private void drawSelectedBundles(int[] selection) {
		if (renderer!=null) { // before we can select anything we need to have drawn something
			SelectionLayerRenderWorker renderWorker = new SelectionLayerRenderWorker(selection);
			renderWorker.execute();
		}
	}
	
	private void composeAndShowImages() {
		// draw main bundles image
		BufferedImage img = new BufferedImage(renderer.getDrawingAreaWidth(), renderer.getDrawingAreaHeight(), BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = img.createGraphics();
		g.drawImage(renderer.getBackgroundImageHorizontalLines(), -20,0,null);
		g.drawImage(renderer.getBackgroundImageVerticalLines(), 0,0,null);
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
		g2.drawImage(renderer.getBackgroundImageHorizontalLines(), 0,0,null);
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
		this.alignmentSelectionIsUpdating=true;
		gridSelectionModel.clearSelection();
		sequenceSelectionModel.clearSelection();
		if (alignmentSelectionModel!=null) {
			alignmentSelectionModel.deselectAll();
		}
		this.alignmentSelectionIsUpdating=false;
	}

	private void updateSequenceSelectionModel(GridPoint firstPoint, GridPoint lastPoint) {
		this.alignmentSelectionIsUpdating = true;
		sequenceSelectionModel.setValueIsAdjusting(true);		
		List<GridPoint> raster = GridPoint.gridPointRaster(firstPoint, lastPoint);
		for (GridPoint p:raster) {
			boolean remove = !gridSelectionModel.isSelectedCell(p);
			// then update our own sequence selection model
			char[] col = this.alignment.getColumn(p.x);		
			char testChar;
			if (p.y==this.alphabet.size()) { // gap char
				testChar=this.gapChar;
			} else {
				testChar=this.alphabet.characterAt(p.y);
			}

			for (int i=0;i<col.length;i++) {
				// translate row index into actual char, this needs to be redone at some point
				if (col[i]==testChar) {
					if (remove) {
						sequenceSelectionModel.removeSelectionInterval(i, i);
						if (alignmentSelectionModel!=null) {
							alignmentSelectionModel.deselect(i, p.x);
						}
					} else {
						sequenceSelectionModel.addSelectionInterval(i, i);
						if (alignmentSelectionModel!=null) {
							alignmentSelectionModel.select(i,p.x,false);
						}
					}
				}
			}
		}
		sequenceSelectionModel.setValueIsAdjusting(false);		
		this.alignmentSelectionIsUpdating=false;
	}
	// deal with mouse events, translate them to selection events
	@Override
	public void sequenceBundleGridClicked(SequenceBundlesMouseEvent e) {
		if (isSelectionEnabled) {
			GridPoint p = e.getGridPoint();
			if (!p.isWithinGridPoint()){
				clearSelection();
			} else {
				boolean remove;
				
				// first update our own grid selection models
				if (!(e.isControlDown() || e.isShiftDown())) {
					clearSelection();
					remove=false;
				} else {
					if (gridSelectionModel.isSelectedCell(p)) {
						remove=true;
					} else {
						remove=false;
					}
				}
				
				if (remove) {
					gridSelectionModel.removeSelectionArea(p, p);
				} else {
					gridSelectionModel.addSelectionArea(p, p);
				}
			}
		}
	}

	/**
	 *
	 * @param e
	 */
	@Override
	public void sequenceBundleGridCellEntered(SequenceBundlesMouseEvent e) {
		currentMouseGridPoint = e.getGridPoint();
		composeAndShowImages();
		//System.out.println("Entered x="+e.getGridPoint().x + ", y="+e.getGridPoint().y);
	}

	@Override
	public void sequenceBundleGridCellLeft(SequenceBundlesMouseEvent e) {
		this.currentMouseGridPoint=GridPoint.invalidGridPoint();
		composeAndShowImages();
		//System.out.println("Left x="+e.getGridPoint().x + ", y="+e.getGridPoint().y);
	}
	// end mouse events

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
		sequenceSelectionModel.addListSelectionListener(new ListSelectionListener() {
			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (!e.getValueIsAdjusting()) {
					int[] selected = GeneralTools.getSelectedIndices(sequenceSelectionModel);
					drawSelectedBundles(selected);
				}
			}
		});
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
		this.alignment = alignment;
		if (alignment!=null) {
			legendRenderer = AbstractLegendRenderer.createDefaultLegendRenderer(this.alignment.getAlphabet());
		} else {
			legendRenderer = AbstractLegendRenderer.createDefaultLegendRenderer(new SequenceAlphabet());
		}
		// renderer can modify the alphabet, therefore
		this.alphabet = legendRenderer.getAlphabet();
		renderer =  new SequenceBundlesRenderer(this.alignment, this.cellWidth, gapChar, legendRenderer);				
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
		this.alignmentSelectionModel.addAlignmentSelectionListener(new AlignmentSelectionListener() {
			@Override
			public void selectionChanged(AlignmentSelectionEvent e) {
				if (alignmentSelectionIsUpdating) { // avoid looping of events
					return;
				}
				Rectangle sel = e.getRectangle();
				gridSelectionModel.setValueIsAdjusting(true);
				for (int i=sel.y;i<sel.y+sel.width;i++){
					for (int j=sel.x;j<sel.x+sel.width;j++) {
						char letter = alignment.characterAt(i, j);
						int index;
						if (letter == getGapChar()) {
							index = getAlphabet().size();
						} else {
							index = getAlphabet().indexOf(letter);
						}
						if (alignmentSelectionModel.isSelected(i, j, false)) {
							gridSelectionModel.addSelectionArea(index, j, index, j);
						} else {
							gridSelectionModel.removeSelectionArea(index, j, index, j);
						}
					}
				}
				gridSelectionModel.setValueIsAdjusting(false);
			}

			@Override
			public void selectionWillBegin() {
				gridSelectionModel.setValueIsAdjusting(true);
			}

			@Override
			public void selectionDidEnd() {
				gridSelectionModel.setValueIsAdjusting(false);
			}
		});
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
			return ""; // important otherwise createToolTip doesn't get called
		}
		
		
		
		
		
		
	}
}
