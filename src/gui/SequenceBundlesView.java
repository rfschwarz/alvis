/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui;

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
import de.biozentrum.bioinformatik.sequence.SequenceAlphabet;
import java.awt.AWTEvent;
import javax.swing.BorderFactory;
import javax.swing.JLayer;
import javax.swing.border.Border;
import javax.swing.border.EtchedBorder;

/**
 *
 * @author rfs
 */
public class SequenceBundlesView extends JPanel implements SequenceBundlesMouseListener {
    private final MultipleAlignmentPanel alignmentPanel;
    private final JLabel lblImageBundles = new JLabel();
	private final JLabel lblImageLegend = new JLabel();
    private final char gapChar;
	private SequenceBundlesRenderer renderer=null;
	private EventListenerList listenerList = new EventListenerList();
	private boolean isSelectionEnabled=true;
	private GridPoint lastMouseGridPosition=new GridPoint(-5,-5);
	private final ListSelectionModel rowSelectionModel = new DefaultListSelectionModel();
	private final ListSelectionModel colSelectionModel = new DefaultListSelectionModel();
	private ListSelectionModel sequenceSelectionModel = new DefaultListSelectionModel();
	private BufferedImage rowSelectionMarkers=null;
	private BufferedImage colSelectionMarkers=null;
	private GridPoint currentMouseGridPoint;
	private JScrollPane scrBundles;
	private JScrollPane scrLegend;
	private JSplitPane splMain = new JSplitPane();
	private final WaitLayerUI<JSplitPane> waitLayerUI = new WaitLayerUI<>(AWTEvent.MOUSE_EVENT_MASK | AWTEvent.MOUSE_MOTION_EVENT_MASK);
	private MultipleAlignment alignment;
	private SequenceAlphabet alphabet;
	private AbstractLegendRenderer legendRenderer;
	
    public SequenceBundlesView(MultipleAlignmentPanel alignmentPanel, char gapChar) {
        this.alignmentPanel = alignmentPanel;
        this.gapChar = gapChar;
		this.scrBundles= new JScrollPane(lblImageBundles);
		this.scrLegend=new JScrollPane(lblImageLegend);
        init();
    }
	
    private void init() {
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
		//this.splMain.setBorder(BorderFactory.createEtchedBorder(EtchedBorder.LOWERED));
		this.splMain.setDividerSize(0);
		this.setLayout(new BorderLayout());
		this.splMain.setLeftComponent(this.scrLegend);
		this.splMain.setRightComponent(this.scrBundles);
		this.add(new JLayer<>(this.splMain, waitLayerUI), BorderLayout.CENTER);
		
		this.lblImageLegend.addMouseListener(new MouseAdapter(){
			@Override
			public void mouseClicked(MouseEvent e) {
				GridPoint p = renderer.pixelToGrid(e.getPoint());	
				p.x=-1;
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
				if (lastMouseGridPosition.isValidGridPoint()) {
					fireSequenceBundlesGridCellLeft(new SequenceBundlesMouseEvent(e, lastMouseGridPosition));
				}
				lastMouseGridPosition=new GridPoint(-5,-5);
			}
			
		});
		
		this.lblImageBundles.addMouseMotionListener(new MouseMotionAdapter() {
			@Override
			public void mouseMoved(MouseEvent e) {
				GridPoint p = renderer.pixelToGrid(e.getPoint());
				if (!p.equals(lastMouseGridPosition)) { // 
					if (lastMouseGridPosition.isValidGridPoint()) {
						fireSequenceBundlesGridCellLeft(new SequenceBundlesMouseEvent(e, lastMouseGridPosition));
					}
					if (p.isValidGridPoint()) { // grid position valid and has changed
						fireSequenceBundlesGridCellEntered(new SequenceBundlesMouseEvent(e, p));
					}
				}
				lastMouseGridPosition=p;
			}
		});
        
		this.rowSelectionModel.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
		this.colSelectionModel.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
		this.rowSelectionModel.addListSelectionListener(new ListSelectionListener() {
			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (!e.getValueIsAdjusting()){
					ListSelectionModel source = (ListSelectionModel) e.getSource();
					if (source.isSelectionEmpty()){
						rowSelectionMarkers=null;
					} else {
						int[] rows = GeneralTools.getSelectedIndices(source);
						rowSelectionMarkers = renderer.renderSelectionMarkers(rows, new int[0]);
					}
					if (!colSelectionModel.getValueIsAdjusting()) {
						composeAndShowImages();
					}
				}
			}
		});
		
		this.colSelectionModel.addListSelectionListener(new ListSelectionListener() {
			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (!e.getValueIsAdjusting()){
					ListSelectionModel source = (ListSelectionModel) e.getSource();
					if (source.isSelectionEmpty()){
						colSelectionMarkers=null;
					} else {
						int[] cols = GeneralTools.getSelectedIndices(source);
						colSelectionMarkers = renderer.renderSelectionMarkers(new int[0], cols);
					}
					if (!rowSelectionModel.getValueIsAdjusting()) {
						composeAndShowImages();
					}
				}
			}
		});

		this.addSequenceBundlesMouseListener(this); // fires selection events
		setSequenceSelectionModel(new DefaultListSelectionModel());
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
		g.drawImage(this.rowSelectionMarkers,0,0,null);
		g.drawImage(this.colSelectionMarkers,0,0,null);
		if (currentMouseGridPoint!=null) {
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
		g2.drawImage(this.rowSelectionMarkers, 0,0,null);
		g2.dispose();
		
		this.lblImageLegend.setHorizontalAlignment(SwingConstants.LEFT);
		this.lblImageLegend.setVerticalAlignment(SwingConstants.TOP); // important for computing coordinates
		this.lblImageLegend.setText("");
		this.lblImageLegend.setIcon(new ImageIcon(img2));
		
		System.out.println("compose");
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
		rowSelectionModel.clearSelection();
		colSelectionModel.clearSelection();
		sequenceSelectionModel.clearSelection();
	}
	
	// deal with mouse events, translate them to selection events
	@Override
	public void sequenceBundleGridClicked(SequenceBundlesMouseEvent e) {
		if (isSelectionEnabled) {
			AlignmentSelectionModel asm = alignmentPanel.getAlignmentView().getSelectionModel();			
			GridPoint p = e.getGridPoint();
			if (!p.isValidGridPoint()){
				rowSelectionModel.clearSelection();
				colSelectionModel.clearSelection();
				sequenceSelectionModel.clearSelection();
				asm.deselectAll();
			} else {
				
				// first update our own grid selection models
				rowSelectionModel.setValueIsAdjusting(true);
				colSelectionModel.setValueIsAdjusting(true);
				if (!(e.isControlDown() || e.isShiftDown())) {
					rowSelectionModel.clearSelection();
					colSelectionModel.clearSelection();
					sequenceSelectionModel.clearSelection();
					asm.deselectAll();
				}
				rowSelectionModel.addSelectionInterval(p.y, p.y);
				colSelectionModel.addSelectionInterval(p.x, p.x);
				rowSelectionModel.setValueIsAdjusting(false);
				colSelectionModel.setValueIsAdjusting(false);
				
				// then update our own sequence selection model
				MultipleAlignment msa = alignmentPanel.getAlignmentView().getAlignment();
				char[] col = msa.getColumn(p.x);		
				char testChar;
				if (p.y==this.alphabet.size()) { // gap char
					testChar=this.gapChar;
				} else {
					testChar=this.alphabet.characterAt(p.y);
				}

				sequenceSelectionModel.setValueIsAdjusting(true);
				for (int i=0;i<col.length;i++) {
					// translate row index into actual char, this needs to be redone at some point
					if (col[i]==testChar) {
						sequenceSelectionModel.addSelectionInterval(i, i);
						asm.select(i, p.x, false);
					}
				}
				sequenceSelectionModel.setValueIsAdjusting(false);
			}
		}
	}

	/**
	 *
	 * @param e
	 */
	@Override
	public void sequenceBundleGridCellEntered(SequenceBundlesMouseEvent e) {
		this.currentMouseGridPoint = e.getGridPoint();
		composeAndShowImages();
		//System.out.println("Entered x="+e.getGridPoint().x + ", y="+e.getGridPoint().y);
	}

	@Override
	public void sequenceBundleGridCellLeft(SequenceBundlesMouseEvent e) {
		this.currentMouseGridPoint=null;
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
			rowSelectionModel.setValueIsAdjusting(true);
			rowSelectionModel.clearSelection();
			rowSelectionModel.setValueIsAdjusting(false);
			colSelectionModel.setValueIsAdjusting(true);
			colSelectionModel.clearSelection();
			colSelectionModel.setValueIsAdjusting(false);
		}
		this.isSelectionEnabled = isSelectionEnabled;
	}

	/**
	 * @return the rowSelectionModel
	 */
	public ListSelectionModel getRowSelectionModel() {
		return rowSelectionModel;
	}

	/**
	 * @return the colSelectionModel
	 */
	public ListSelectionModel getColSelectionModel() {
		return colSelectionModel;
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
		legendRenderer = AbstractLegendRenderer.createDefaultLegendRenderer(this.alignment.getAlphabet());
		// this can modify the alphabet, therefore
		this.alphabet = legendRenderer.getAlphabet();
		renderer =  new SequenceBundlesRenderer(this.alignment, this.alignmentPanel.getAlignmentView().getCharBoxSize()+2, gapChar, legendRenderer);				
		renderer.init();
		redraw();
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
}
