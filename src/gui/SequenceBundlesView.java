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
import java.awt.Color;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.image.BufferedImage;
import javax.swing.DefaultListSelectionModel;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.event.EventListenerList;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import res.ResourceManager;

/**
 *
 * @author rfs
 */
public class SequenceBundlesView extends JScrollPane implements SequenceBundlesMouseListener {
    private final MultipleAlignmentPanel alignmentPanel;
    private final JLabel lblImage;
    private final char gapChar;
	private final SequenceBundlesRenderer renderer;
	private EventListenerList listenerList = new EventListenerList();
	private boolean isSelectionEnabled=true;
	private GridPoint lastMouseGridPosition=new GridPoint(-5,-5);
	private final ListSelectionModel rowSelectionModel = new DefaultListSelectionModel();
	private final ListSelectionModel colSelectionModel = new DefaultListSelectionModel();
	private ListSelectionModel sequenceSelectionModel = new DefaultListSelectionModel();
	private BufferedImage rowSelectionMarkers=null;
	private BufferedImage colSelectionMarkers=null;
	private GridPoint currentMouseGridPoint;
   
    public SequenceBundlesView(MultipleAlignmentPanel alignmentPanel, char gapChar) {
        this.alignmentPanel = alignmentPanel;
        this.gapChar = gapChar;
        this.lblImage = new JLabel();
		renderer =  new SequenceBundlesRenderer(this, gapChar);		
        init();
    }
	
    private void init() {
		lblImage.setBackground(Color.WHITE);
		this.setBackground(Color.WHITE);
		this.getViewport().setBackground(Color.WHITE);
        this.getViewport().setView(lblImage);
        this.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		this.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        this.lblImage.setHorizontalAlignment(SwingConstants.LEFT);
        this.lblImage.setFont(new Font("Sans", Font.PLAIN, 24));
		this.lblImage.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				GridPoint p = renderer.pixelToGrid(e.getPoint());	
				fireSequenceBundlesGridClickedEvent(new SequenceBundlesMouseEvent(e, p));
			}
		});
		
		this.lblImage.addMouseMotionListener(new MouseMotionAdapter() {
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
		renderer.setBundleIndent(indent);
	}
	
    public void redraw() {
        displaySandclock();
		renderer.init();
		BaseLayerRenderWorker renderWorker = new BaseLayerRenderWorker();
		renderWorker.execute();
    }
	
	private void drawSelectedBundles(int[] selection) {
		SelectionLayerRenderWorker renderWorker = new SelectionLayerRenderWorker(selection);
		renderWorker.execute();
	}
	
	private void composeAndShowImages() {
		BufferedImage img = new BufferedImage(renderer.getDrawingAreaWidth(), renderer.getDrawingAreaHeight(), BufferedImage.TYPE_INT_ARGB);
		img.getGraphics().drawImage(renderer.getBackgroundImage(), 0,0,null);
		img.getGraphics().drawImage(renderer.getSequenceImage(),0,0,null);
		img.getGraphics().drawImage(renderer.getSelectedSequenceImage(),0,0,null);
		img.getGraphics().drawImage(this.rowSelectionMarkers,0,0,null);
		img.getGraphics().drawImage(this.colSelectionMarkers,0,0,null);
		if (currentMouseGridPoint!=null) {
			int x = renderer.columnToXLeft(currentMouseGridPoint.x);
			int y = renderer.rowToYTop(currentMouseGridPoint.y);
			img.getGraphics().drawImage(renderer.getSelectionCaret(), x , y, null);
		}
				
		ImageIcon imgIcon = null;
		if (img!=null) {
			imgIcon=new ImageIcon(img);
		}
		getLblImage().setHorizontalAlignment(SwingConstants.LEFT);
		getLblImage().setVerticalAlignment(SwingConstants.TOP); // important for computing coordinates
		getLblImage().setText("");
		getLblImage().setIcon(imgIcon);
		System.out.println("compose");
	}
	
    protected void displaySandclock() {
        if (getLblImage().getIcon()!=ResourceManager.SANDCLOCK_BLACK_SMALL) {
            getLblImage().setHorizontalAlignment(SwingConstants.CENTER);
			getLblImage().setVerticalAlignment(SwingConstants.CENTER);
            getLblImage().setIcon(ResourceManager.SANDCLOCK_BLACK_SMALL);            
        }
    }
    
    /**
     * @return the alignmentPanel
     */
    public MultipleAlignmentPanel getAlignmentPanel() {
        return alignmentPanel;
    }

    /**
     * @return the lblImage
     */
    public JLabel getLblImage() {
        return lblImage;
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
				if (p.y==msa.getAlphabet().size()) { // gap char
					testChar=getGapChar();
				} else {
					testChar=msa.getAlphabet().characterAt(p.y);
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
	 * @return the gapChar
	 */
	public char getGapChar() {
		return gapChar;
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
			composeAndShowImages();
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
