/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.sequencebundle;

import gui.sequencebundle.legend.AbstractLegendRenderer;
import alvis.resources.AlvisResources;
import com.general.containerModel.impl.MapDefaultValueDecorator;
import com.general.gui.progress.DefaultProgressable;
import com.general.gui.progress.Progressable;
import com.general.utils.GUIutils;
import com.general.utils.GeneralUtils;
import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import de.biozentrum.bioinformatik.alignment.selection.AlignmentSelectionModel;
import de.biozentrum.bioinformatik.alignment.selection.DefaultAlignmentSelectionModel;
import de.biozentrum.bioinformatik.alignment.visibility.AlignmentVisibilityChangedEvent;
import de.biozentrum.bioinformatik.alignment.visibility.AlignmentVisibilityListener;
import de.biozentrum.bioinformatik.alignment.visibility.SequenceVisibilityModel;
import de.biozentrum.bioinformatik.sequence.Sequence;
import de.biozentrum.bioinformatik.sequence.SequenceAlphabet;
import gui.TransferableSequences;
import gui.sequencebundle.event.DefaultGridSelectionModel;
import gui.sequencebundle.event.GridPoint;
import gui.sequencebundle.event.GridSelectionModel;
import gui.sequencebundle.event.SequenceBundleMouseEvent;
import gui.sequencebundle.event.SequenceBundlesMouseListener;
import gui.sequencebundle.tooltip.SBToolTipFactory;
import gui.sequencebundle.tooltip.SBToolTipPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.datatransfer.Transferable;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.awt.image.ColorModel;
import java.awt.image.RenderedImage;
import java.awt.image.SampleModel;
import java.awt.image.WritableRenderedImage;
import java.util.HashMap;
import java.util.Map;
import javax.swing.DefaultListSelectionModel;
import javax.swing.JComponent;
import javax.swing.JToolTip;
import javax.swing.ListSelectionModel;
import javax.swing.ToolTipManager;
import javax.swing.TransferHandler;
import static javax.swing.TransferHandler.COPY;
import org.apache.commons.lang3.ArrayUtils;
import org.jaitools.tiledimage.DiskMemImage;
import prefuse.util.ui.JCustomTooltip;

/**
 *
 * @author Roland Schwarz (rfs32@cam.ac.uk)
 */
public class JSequenceBundle extends JComponent implements AlignmentVisibilityListener{
	public static final String PROP_ALIGNMENT="alignment";
	public static final String PROP_ALIGNMENT_SELECTION_MODEL="alignmentSelectionModel";	
	public static final String PROP_AUTO_REDRAW="autoRedraw";
	public static final String PROP_BUNDLE_INDENT="bundleIndent";
	public static final String PROP_COLUMN_ANNOTATION="columnAnnotation";
	public static final String PROP_GAP_CHAR="gapChar";
	public static final String PROP_GRID_SELECTION_MODEL="gridSelectionModel";
	public static final String PROP_LEGEND_RENDERER="legendRenderer";
	public static final String PROP_SELECTION_ENABLED="selectionEnabled";
	public static final String PROP_SEQUENCE_BUNDLE_COLOR_MODEL="sequenceBundleColorModel";
	public static final String PROP_SEQUENCE_GROUPS="sequenceGroups";
	public static final String PROP_SEQUENCE_SELECTION_MODEL="sequenceSelectionModel";
	public static final String PROP_SHOWING_CONSENSUS="showingConsensus";
	public static final String PROP_SHOWING_GROUP="showingGroup";
	public static final String PROP_SHOWING_SELECTION="showingSelection";
	public static final String PROP_VISIBILITY_MODEL="visibilityModel";
	
	char gapChar;
	Map<Sequence, Integer> sequenceGroups;
	MultipleAlignment alignment;
	final SequenceBundleRenderer bundleRenderer;
	private AbstractLegendRenderer legendRenderer;
	GridPoint lastMouseGridPoint=GridPoint.invalidGridPoint();
	GridPoint currentMouseGridPoint=GridPoint.invalidGridPoint();
	GridPoint.GridRectangle currentDragRectangle=null;
	GridSelectionModel gridSelectionModel = new DefaultGridSelectionModel();
	ListSelectionModel sequenceSelectionModel = new DefaultListSelectionModel();
	AlignmentSelectionModel alignmentSelectionModel;
	boolean selectionEnabled=true;
	SequenceAlphabet alphabet;
	SequenceBundleEventManager eventManager;
	private SBToolTipPanel ttColHeader = SBToolTipFactory.createColHeaderToolTipPanel(this);
	private final SBToolTipPanel ttGridCell = SBToolTipFactory.createGridCellToolTipPanel(this);
	private SBToolTipPanel tt;
	private BufferedImage legendImage;
	int bundleIndent = 150;
	DefaultProgressable progressModel = new DefaultProgressable();
	SequenceBundleColorModel colorModel;
	boolean automaticRedraw=true;
	boolean showingConsensus=false;
	boolean showingSelection=true;
	Map<Integer, Boolean> groupVisibility;
	SequenceVisibilityModel visibilityModel;
	SequenceBundleToolBar sequenceBundleToolBar;
	ColumnAnnotation columnAnnotation;
	private Color[] columnAnnotationColorGradient;
			
	public JSequenceBundle(char gapChar, int cellWidth) {
		this(null, null, null, gapChar, cellWidth);
	}
	
	public JSequenceBundle(MultipleAlignment alignment, Map<Sequence,Integer> sequenceGroups, SequenceBundleColorModel colorModel, char gapChar, int cellWidth) {
		this.gapChar = gapChar;
		// setup groups
		if (sequenceGroups==null) {
			sequenceGroups = new MapDefaultValueDecorator<>(new HashMap<Sequence, Integer>(), 0);
		} 
		this.sequenceGroups = sequenceGroups;
		// and colors
		if (colorModel==null) {
			colorModel = new SequenceBundleColorModel();
		} 
		this.colorModel = colorModel;
		
		if (alignment!=null) {
			this.alignment = alignment;
			this.alphabet = alignment.getAlphabet();
		} else {
			this.alignment = new MultipleAlignment();
			this.alphabet = new SequenceAlphabet();
		}
		alignmentSelectionModel = new DefaultAlignmentSelectionModel(this.alignment);
		visibilityModel = new SequenceVisibilityModel();
		visibilityModel.addVisibilityListener(this);
		this.groupVisibility = new MapDefaultValueDecorator<>(new HashMap<Integer, Boolean>(), true);
		
		bundleRenderer =  new SequenceBundleRenderer(this);						
		bundleRenderer.setCellWidth(cellWidth);
		legendRenderer = AbstractLegendRenderer.createDefaultLegendRenderer(this.alphabet, this.colorModel);
		this.alphabet = legendRenderer.getAlphabet(); // might have changed
		bundleRenderer.init();
		legendImage = legendRenderer.renderLegend(bundleRenderer.getCellHeight(), SequenceBundleRenderer.OFFSET_Y);
		
		ToolTipManager.sharedInstance().registerComponent(this);
		ToolTipManager.sharedInstance().setInitialDelay(100);
		ToolTipManager.sharedInstance().setDismissDelay(5000);
		ToolTipManager.sharedInstance().setReshowDelay(0);
		this.setBackground(Color.WHITE);
		this.addMouseListener(new MouseListener() {
			@Override
			public void mouseClicked(MouseEvent e) {
				GridPoint p = pixelToGrid(e.getPoint());	
				fireSequenceBundlesGridClickedEvent(new SequenceBundleMouseEvent(e, p));
			}
			
			@Override
			public void mouseExited(MouseEvent e) {
				if (lastMouseGridPoint.isValidGridPoint()) {
					fireSequenceBundlesGridCellLeftEvent(new SequenceBundleMouseEvent(e, lastMouseGridPoint));
				}
				currentMouseGridPoint=GridPoint.invalidGridPoint();
//				System.out.println("exited, current: " + currentMouseGridPoint + ", last: " + lastMouseGridPoint);
			}

			@Override
			public void mouseEntered(MouseEvent e) {
				lastMouseGridPoint=currentMouseGridPoint;
				currentMouseGridPoint=pixelToGrid(e.getPoint());
//				System.out.println("entered, current: " + currentMouseGridPoint + ", last: " + lastMouseGridPoint);
			}

			@Override
			public void mousePressed(MouseEvent e) {
				GridPoint p = pixelToGrid(e.getPoint());	
				fireSequenceBundlesGridPressedEvent(new SequenceBundleMouseEvent(e, p));
			}

			@Override
			public void mouseReleased(MouseEvent e) {
				GridPoint p = pixelToGrid(e.getPoint());	
				fireSequenceBundlesGridReleasedEvent(new SequenceBundleMouseEvent(e, p));
			}
			
			
			
		});
		
		this.addMouseMotionListener(new MouseMotionAdapter() {
			@Override
			public void mouseMoved(MouseEvent e) {
				GridPoint p = pixelToGrid(e.getPoint());
				if (!p.equals(lastMouseGridPoint)) { // 
					if (lastMouseGridPoint.isValidGridPoint()) {
						fireSequenceBundlesGridCellLeftEvent(new SequenceBundleMouseEvent(e, lastMouseGridPoint));
					}
					if (p.isValidGridPoint()) { // grid position valid and has changed
						fireSequenceBundlesGridCellEnteredEvent(new SequenceBundleMouseEvent(e, p));
					}
				}
				lastMouseGridPoint=p;
			}

			@Override
			public void mouseDragged(MouseEvent e) {
				GridPoint p = pixelToGrid(e.getPoint());	
				fireSequenceBundlesGridDraggedEvent(new SequenceBundleMouseEvent(e, p));
				if (currentMouseGridPoint.isWithinGrid() && !e.isControlDown() && !e.isShiftDown()) {
					currentDragRectangle=null;
					JComponent c = (JComponent)e.getSource();
					TransferHandler h = c.getTransferHandler();
					h.exportAsDrag(c, e, TransferHandler.COPY);
				}
			}
		});

		eventManager = new SequenceBundleEventManager(this);
		this.sequenceSelectionModel.addListSelectionListener(eventManager.sequenceSelectionListener);
		this.gridSelectionModel.addGridSelectionListener(eventManager.gridSelectionListener);
		this.addSequenceBundlesMouseListener(eventManager.mouseEventListener); // fires selection events
		this.setTransferHandler(new SequenceTransferHandler());
		
	}	

	@Override
	public Dimension getPreferredSize() {
		if (bundleRenderer.isInitialised()) {
			return new Dimension(bundleRenderer.getDrawingAreaWidth()+bundleIndent, bundleRenderer.getDrawingAreaHeight());
		} else {
			return super.getPreferredSize();
		}
	}

	
	private Image visibleSubImage(WritableRenderedImage img) {
		if (img==null) return null;
		Rectangle visibleRect = getVisibleRect();
		
		if (img instanceof BufferedImage) {
			int x = visibleRect.x;
			int subImgWidth = Math.min(visibleRect.width, img.getWidth()-visibleRect.x);
			int subImgHeight = Math.min(bundleRenderer.getDrawingAreaHeight(), img.getHeight());			
			return ((BufferedImage)img).getSubimage(x,0,subImgWidth, subImgHeight);
		} else if (img instanceof DiskMemImage){
			DiskMemImage dmimg = (DiskMemImage)img;
			return dmimg.getAsBufferedImage(visibleRect, null);
		} else {
			throw new IllegalArgumentException("Image must be BufferedImage or DiskMemImage!");
		}
	}
	
	@Override
	protected void paintComponent(Graphics g) {
		int width=getVisibleRect().width;
		
		Graphics2D gc = (Graphics2D)g;
		gc.setClip(getVisibleRect());
		gc.setColor(colorModel.getBackgroundColor());
		gc.fillRect(0, 0, getWidth(), getHeight());

		fillToRight(gc, bundleRenderer.getBackgroundImageHorizontalLines(), width, SequenceBundleRenderer.OFFSET_X+getVisibleRect().x,0);
		gc.drawImage(legendImage, getVisibleRect().x,0,null);		
		fillToRight(gc, bundleRenderer.getBackgroundImageVerticalLines(), getVisibleRect().width+getVisibleRect().x, bundleIndent, bundleIndent+getVisibleRect().x-bundleRenderer.getCellWidth()/2);				

		// from here on extend clipping area to precent drawing onto legend
		Rectangle r = getVisibleRect();
		r.x+=bundleIndent;
		r.width-=bundleIndent;
		gc.setClip(r);
		AffineTransform at = new AffineTransform();
		at.setToTranslation(bundleIndent, 0);
		for (int group:bundleRenderer.groupIDs) {
			if (groupVisibility.get(group)){
				gc.drawRenderedImage(bundleRenderer.getSequenceImage(group), at);
			}
		}
		
		GridPoint.GridRectangle visRect = getVisibleGridRectangle();
		if (showingConsensus) {
			BufferedImage consensus = bundleRenderer.renderConsensusSequence(Math.max(0, visRect.p1.x-1), visRect.p2.x);
			// Ok this is pretty tricky to place the consensus such that it looks homogenous on the bundle, that's because of the stupid half a
			// cell space at the beginning. A lot of this was try and error.
			int consensusOffset;
			if (getVisibleRect().x >= (1.5*bundleRenderer.getCellWidth())) {
				consensusOffset = (getVisibleRect().x + bundleRenderer.getCellWidth()/2 + 1) % (bundleRenderer.getCellWidth());
				consensusOffset = consensusOffset  + (int)(1.5*bundleRenderer.getCellWidth());
				if ((getVisibleRect().x+1) >= (2.5*bundleRenderer.getCellWidth())) {
					consensusOffset = consensusOffset - (int)(0.5*bundleRenderer.getCellWidth());
				}
			} else {
				consensusOffset = (getVisibleRect().x) % (int)(1.5 * bundleRenderer.getCellWidth());
			}
			consensus = consensus.getSubimage(consensusOffset, 0, consensus.getWidth()-consensusOffset, consensus.getHeight());
			gc.drawImage(consensus, bundleIndent + getVisibleRect().x, 0, null);
		}
		
		if (showingSelection) {
			gc.drawRenderedImage(bundleRenderer.getSelectedSequenceImage(), at);
		}
		
		// draw selection markers
		for (GridPoint gp:gridSelectionModel.getSelectedGridPoints()) {
			Point p = gridToPixel(gp);
			gc.drawImage(bundleRenderer.getSelectionMarker(), p.x, p.y, null);
		}

		// draw column values
		if (columnAnnotation!=null && columnAnnotation.getColumnValues()!=null){
			GridPoint colLeft = new GridPoint(visRect.p1.x, GridPoint.HEADER);
			GridPoint colRight = new GridPoint(visRect.p2.x, GridPoint.HEADER);
			GridPoint.GridRectangle visHeader = GridPoint.enclosingRectangle(colLeft, colRight);

			for (GridPoint gp:visHeader){
				Point pixel = gridToPixel(gp);
				gc.setStroke(new BasicStroke(1));
				gc.setColor(this.columnAnnotationColorGradient[gp.x]);
				gc.fillRect(pixel.x, pixel.y, bundleRenderer.getCellWidth(), bundleRenderer.getCellHeight());
			}
		}
		gc.drawImage(visibleSubImage(bundleRenderer.getBackgroundImageColumnHeader()), bundleIndent+getVisibleRect().x,0, null);
		
		// draw selection caret
		GridPoint.GridRectangle markers;
		if (currentDragRectangle==null){			
			markers = GridPoint.enclosingRectangle(currentMouseGridPoint, currentMouseGridPoint);
		} else {
			markers = GridPoint.enclosingRectangle(currentDragRectangle);
		}
		if (markers.p1.isValidGridPoint()){
			markers.p2.x+=1;
			markers.p2.y+=1;
			Point p1 = gridToPixel(markers.p1);
			Point p2 = gridToPixel(markers.p2);
			gc.setColor(colorModel.selectionCaretColor);
			gc.setStroke(new BasicStroke(2));
			gc.drawRect(p1.x+1, p1.y+1, p2.x-p1.x-1, p2.y-p1.y-1);
		}
		
		// draw column markers
		int[] selectedCols = GUIutils.getSelectedIndices(gridSelectionModel.getColSelectionModel());
		for (int i:selectedCols){
			Point pixel = gridToPixel(new GridPoint(i,0));
			pixel.y = pixel.y - 2 * bundleRenderer.getCellHeight();
			gc.drawImage(bundleRenderer.getColumnMarker(), pixel.x, pixel.y, null);
		}
		
		
		gc.dispose();
	}
	
	public void redraw() {
		bundleRenderer.init();
		repaint();
	}
	
	public void scrollColumnToCenter(int column) {
		Rectangle visRect = getVisibleRect();
		int bundleWidth = visRect.width-bundleIndent;
		int offsetX = bundleIndent + bundleWidth/2;
		Point pixel = gridToPixel(new GridPoint(column+1, GridPoint.HEADER));
		Rectangle target1 = new Rectangle(pixel.x-offsetX, 0, visRect.width, 1);
		scrollRectToVisible(target1);
	}
	
	public RenderedImage getSequenceBundleImage() {
		int width = bundleRenderer.getDrawingAreaWidth() + legendImage.getWidth();
		int height = bundleRenderer.getDrawingAreaHeight();
		
		ColorModel cm = ColorModel.getRGBdefault();
		SampleModel sm = cm.createCompatibleSampleModel(bundleRenderer.tileWidth, bundleRenderer.getDrawingAreaHeight());
		DiskMemImage theImage = new DiskMemImage(width, height, sm, cm);
		Graphics2D gc = theImage.createGraphics();
		gc.setColor(getBackground());
		gc.fillRect(0, 0, width, height);
		
		fillToRight(gc, bundleRenderer.getBackgroundImageHorizontalLines(), width, 0,0);
 		gc.drawImage(legendImage, 0,0,null);		
		gc.drawImage(bundleRenderer.getBackgroundImageColumnHeader(), legendImage.getWidth(), 0, null);
		fillToRight(gc, bundleRenderer.getBackgroundImageVerticalLines(), width , legendImage.getWidth(),0);				

		for (int group:bundleRenderer.groupIDs) {
			AffineTransform at = new AffineTransform();
			at.setToTranslation(legendImage.getWidth(), 0);
			gc.drawRenderedImage(bundleRenderer.getSequenceImage(group), at);
		}
		gc.dispose();
		
		return theImage;
	}

	
	private void fillToRight(Graphics2D g, BufferedImage img, int targetWidth, int offset, int threshold) {
		for (int i=0;i<Math.ceil((float)targetWidth/img.getWidth());i++) {
			int xpos = offset + i * img.getWidth();
			if (xpos>=threshold) {
				g.drawImage(img, xpos,0, null);
			}
		}
	}
	
	/**
	 * Returns the grid point for the given pixel coordinate, i.e. the row and column
	 * of the grid cell that is behind the given pixel, if any. Pixel coordinates are
	 * assumed to be in component coordinates, i.e. including the legend image.
	 * @param p
	 * @return 
	 */
	GridPoint pixelToGrid(Point p) {
		int xTranslated = p.x - bundleIndent;
		int yTranslated = p.y - bundleRenderer.OFFSET_Y;
		int column;
		int row;
		
//		if (xTranslated<(bundleRenderer.getCellWidth()/2) || (p.x-getVisibleRect().x < bundleIndent)) {
		if ((p.x-getVisibleRect().x < bundleIndent)) {			
			column=GridPoint.HEADER;
		} else if (xTranslated>=bundleRenderer.columnToXRight(alignment.getLength()-1)) {
			column=GridPoint.OUT_OF_RANGE;
		} else {
//			int tmp = xTranslated - ((bundleRenderer.getCellWidth()-2) / 2);
			column = (int) Math.floor(xTranslated / bundleRenderer.getCellWidth());
		}
		
		if (yTranslated<0) {
			row = GridPoint.HEADER;
		} else if (yTranslated>=(alphabet.size()+1)*bundleRenderer.getCellHeight()) {
			row = GridPoint.OUT_OF_RANGE;
		} else {
			row = (int)Math.floor((yTranslated)/bundleRenderer.getCellHeight());
		}
		return new GridPoint(column, row);
	}
	
	/**
	 * Returns the pixel coordinates of the current grid point. Pixel coordinates
	 * include the legend image, i.e. they are component coordinates.
	 * @param p
	 * @return 
	 */
	Point gridToPixel(GridPoint p) {
		Point retval = new Point(bundleRenderer.columnToXLeft(p.x)+bundleIndent, bundleRenderer.rowToYTop(p.y));
		return retval;
	}
	
	/**
	 * returns the Grid coordinates of the parts of the sequence bundle that 
	 * are currently visible. Will always return a rect (0,0)->(0,0) even if 
	 * the bundle isn't visible at all.
	 * @return 
	 */
	GridPoint.GridRectangle getVisibleGridRectangle() {
		Rectangle visRect = getVisibleRect();
		Point origin = visRect.getLocation();
		origin.x+=bundleIndent;
		
		GridPoint topLeft = pixelToGrid(origin);
		GridPoint bottomRight = pixelToGrid(new GridPoint(
				(int)(origin.getX()+visRect.getWidth()-bundleIndent), 
				(int)(origin.getY()+visRect.getHeight())
		));
		if (topLeft.x==GridPoint.HEADER) topLeft.x=0;
		if (topLeft.y==GridPoint.HEADER) topLeft.y=0;
		if (bottomRight.x==GridPoint.OUT_OF_RANGE) bottomRight.x=getAlignment().getLength()-1;
		if (bottomRight.y==GridPoint.OUT_OF_RANGE) bottomRight.y=getAlphabet().size();
		GridPoint.GridRectangle gr = new GridPoint.GridRectangle(topLeft, bottomRight);				
//		System.out.println(gr);				
		return gr ;
	}
	
	int[] gridPointToSequenceIndices(GridPoint p){
		if (!p.isWithinGrid()) return new int[0];
		
		boolean[] matches = new boolean[alignment.getSequenceCount()];
		
		char[] col = alignment.getColumn(p.x);		
		char testChar;
		if (p.y==alphabet.size()) { // gap char
			testChar=gapChar;
		} else {
			testChar=alphabet.characterAt(p.y);
		}

		for (int i=0;i<col.length;i++) {
			// translate row index into actual char, this needs to be redone at some point
			if (col[i]==testChar) {
				matches[i]=true;
			}
		}
		return GeneralUtils.whichTrue(matches);
	}
	
	// event support
	public void addSequenceBundlesMouseListener(SequenceBundlesMouseListener listener) {
	  listenerList.add(SequenceBundlesMouseListener.class, listener);
	}
	public void removeSequenceBundlesMouseListener(SequenceBundlesMouseListener listener) {
	  listenerList.remove(SequenceBundlesMouseListener.class, listener);
	}
  
	void fireSequenceBundlesGridClickedEvent(SequenceBundleMouseEvent evt) {
		Object[] listeners = listenerList.getListenerList();
		for (int i = 0; i < listeners.length; i = i+2) {
			if (listeners[i] == SequenceBundlesMouseListener.class) {
				((SequenceBundlesMouseListener) listeners[i+1]).sequenceBundleGridClicked(evt);
			}
		}
	}	

	void fireSequenceBundlesGridCellEnteredEvent(SequenceBundleMouseEvent evt) {
		Object[] listeners = listenerList.getListenerList();
		for (int i = 0; i < listeners.length; i = i+2) {
			if (listeners[i] == SequenceBundlesMouseListener.class) {
				((SequenceBundlesMouseListener) listeners[i+1]).sequenceBundleGridCellEntered(evt);
			}
		}
	}	

	void fireSequenceBundlesGridCellLeftEvent(SequenceBundleMouseEvent evt) {
		Object[] listeners = listenerList.getListenerList();
		for (int i = 0; i < listeners.length; i = i+2) {
			if (listeners[i] == SequenceBundlesMouseListener.class) {
				((SequenceBundlesMouseListener) listeners[i+1]).sequenceBundleGridCellLeft(evt);
			}
		}
	}	

	void fireSequenceBundlesGridPressedEvent(SequenceBundleMouseEvent evt) {
		Object[] listeners = listenerList.getListenerList();
		for (int i = 0; i < listeners.length; i = i+2) {
			if (listeners[i] == SequenceBundlesMouseListener.class) {
				((SequenceBundlesMouseListener) listeners[i+1]).sequenceBundleGridPressed(evt);
			}
		}
	}	
	void fireSequenceBundlesGridReleasedEvent(SequenceBundleMouseEvent evt) {
		Object[] listeners = listenerList.getListenerList();
		for (int i = 0; i < listeners.length; i = i+2) {
			if (listeners[i] == SequenceBundlesMouseListener.class) {
				((SequenceBundlesMouseListener) listeners[i+1]).sequenceBundleGridReleased(evt);
			}
		}
	}	
	void fireSequenceBundlesGridDraggedEvent(SequenceBundleMouseEvent evt) {
		Object[] listeners = listenerList.getListenerList();
		for (int i = 0; i < listeners.length; i = i+2) {
			if (listeners[i] == SequenceBundlesMouseListener.class) {
				((SequenceBundlesMouseListener) listeners[i+1]).sequenceBundleGridDragged(evt);
			}
		}
	}	
	
	public void clearSelection() {
		alignmentSelectionModel.deselectAll();
		gridSelectionModel.clearSelection();
		sequenceSelectionModel.clearSelection();
	}


	/**
	 * @return the isSelectionEnabled
	 */
	public boolean isSelectionEnabled() {
		return selectionEnabled;
	}

	/**
	 * @param isSelectionEnabled the isSelectionEnabled to set
	 */
	public void setSelectionEnabled(boolean isSelectionEnabled) {
		boolean oldval =this.selectionEnabled;
		if (!isSelectionEnabled && this.selectionEnabled) {
			clearSelection();
		}
		this.selectionEnabled = isSelectionEnabled;
		firePropertyChange(PROP_SELECTION_ENABLED, oldval, this.selectionEnabled);
	}

	/**
	 * @return the sequenceSelectionModel
	 */
	public ListSelectionModel getSequenceSelectionModel() {
		return sequenceSelectionModel;
	}

	/**
	 * @param lsm
	 */
	public void setSequenceSelectionModel(ListSelectionModel lsm) {
		ListSelectionModel oldval = this.sequenceSelectionModel;
		this.sequenceSelectionModel = lsm;
		sequenceSelectionModel.addListSelectionListener(eventManager.sequenceSelectionListener);
		firePropertyChange(PROP_SEQUENCE_SELECTION_MODEL, oldval, this.sequenceSelectionModel);
	}

	/**
	 * @return the gridSelectionModel
	 */
	public GridSelectionModel getGridSelectionModel() {
		return gridSelectionModel;
	}

	/**
	 * @param gridSelectionModel the gridSelectionModel to set
	 */
	public void setGridSelectionModel(GridSelectionModel gridSelectionModel) {
		GridSelectionModel oldval = this.gridSelectionModel;
		this.gridSelectionModel = gridSelectionModel;
		gridSelectionModel.addGridSelectionListener(eventManager.gridSelectionListener);
		firePropertyChange(PROP_GRID_SELECTION_MODEL, oldval, this.gridSelectionModel);
	}

	public void setAlignmentSelectionModel(AlignmentSelectionModel asm) {
		AlignmentSelectionModel oldval = this.alignmentSelectionModel;
		oldval.removeAlignmentSelectionListener(eventManager.alignmentSelectionListener);
		this.alignmentSelectionModel = asm;
		this.alignmentSelectionModel.addAlignmentSelectionListener(eventManager.alignmentSelectionListener);
		firePropertyChange(PROP_ALIGNMENT_SELECTION_MODEL, oldval, this.alignmentSelectionModel);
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
		MultipleAlignment oldval = this.alignment;
		this.alignment = alignment;
		if (alignment!=null) {
			legendRenderer = AbstractLegendRenderer.createDefaultLegendRenderer(this.alignment.getAlphabet(), this.colorModel);
		} else {
			legendRenderer = AbstractLegendRenderer.createDefaultLegendRenderer(new SequenceAlphabet(), this.colorModel);
		}
		legendImage = legendRenderer.renderLegend(bundleRenderer.getCellHeight(), SequenceBundleRenderer.OFFSET_Y);		
		// renderer can modify the alphabet, therefore
		this.alphabet = legendRenderer.getAlphabet();
		ttColHeader = SBToolTipFactory.createColHeaderToolTipPanel(this);
		tt=null;
		if (this.sequenceBundleToolBar!=null) {
			this.sequenceBundleToolBar.update();
		}
		if (automaticRedraw) {
			redraw();
		}
		firePropertyChange(PROP_ALIGNMENT, oldval, this.alignment);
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
		Map<Sequence, Integer> oldval = this.sequenceGroups;
		this.sequenceGroups=sequenceGroups;
		if (automaticRedraw) {
			redraw();
		}
		if (this.sequenceBundleToolBar!=null) {		
			this.sequenceBundleToolBar.update();
		}
		firePropertyChange(PROP_SEQUENCE_GROUPS, oldval, this.sequenceGroups);
	}

	public void setSequenceBundleColorModel(SequenceBundleColorModel cm) {
		SequenceBundleColorModel oldval = this.colorModel;
		this.colorModel=cm;
		setBackground(colorModel.getBackgroundColor());
		legendRenderer.setColorModel(colorModel);
		legendImage = legendRenderer.renderLegend(bundleRenderer.getCellHeight(), SequenceBundleRenderer.OFFSET_Y);
		if (this.sequenceBundleToolBar!=null) {		
			this.sequenceBundleToolBar.update();
		}
		firePropertyChange(PROP_SEQUENCE_BUNDLE_COLOR_MODEL, oldval, this.colorModel);
		if (automaticRedraw) redraw();
	}
	
	public SequenceBundleColorModel getSequenceBundleColorModel() {
		return this.colorModel;
	}
	
	@Override
	public JToolTip createToolTip() {
		if (lastMouseGridPoint!=currentMouseGridPoint || tt==null) { // cell changed
			if (currentMouseGridPoint.isColHeader()) {
				tt = ttColHeader;
			} else if (currentMouseGridPoint.isWithinGrid()){
				tt = ttGridCell;
			} else{
				tt = ttGridCell; // fill in sth sensible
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
		if (!currentMouseGridPoint.isValidGridPoint() || currentMouseGridPoint.isRowHeader()) {
			return null;
		}
		return ""; // important otherwise createToolTip doesn't get called
	}	

	/**
	 * @return the currentMouseGridPoint
	 */
	public GridPoint getCurrentMouseGridPoint() {
		return currentMouseGridPoint;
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
	 * @param gapChar the gapChar to set
	 */
	public void setGapChar(char gapChar) {
		char oldval = this.gapChar;
		this.gapChar = gapChar;
		firePropertyChange(PROP_GAP_CHAR, oldval, this.gapChar);
	}

	/**
	 * @return the bundleIndent
	 */
	public int getBundleIndent() {
		return bundleIndent;
	}

	/**
	 * @param bundleIndent the bundleIndent to set
	 */
	public void setBundleIndent(int bundleIndent) {
		int oldval = this.bundleIndent;
		this.bundleIndent = bundleIndent + bundleRenderer.getCellWidth()/2;
		firePropertyChange(PROP_BUNDLE_INDENT, oldval, this.bundleIndent);
		repaint();
	}

	/**
	 * @return the progressModel
	 */
	public Progressable getProgressModel() {
		return progressModel;
	}

	/**
	 * @return the automaticRedraw
	 */
	public boolean getAutomaticRedraw() {
		return automaticRedraw;
	}

	/**
	 * @param automaticRedraw the automaticRedraw to set
	 */
	public void setAutomaticRedraw(boolean automaticRedraw) {
		boolean oldval = this.automaticRedraw;
		this.automaticRedraw = automaticRedraw;
		firePropertyChange(PROP_AUTO_REDRAW, oldval, this.automaticRedraw);
	}

	/**
	 * @return the showConsensus
	 */
	public boolean isShowingConsensus() {
		return showingConsensus;
	}

	/**
	 * @param showConsensus the showConsensus to set
	 */
	public void setShowingConsensus(boolean showConsensus) {
		boolean oldval = this.showingConsensus;
		if (this.showingConsensus!=showConsensus){
			this.showingConsensus = showConsensus;
			firePropertyChange(PROP_SHOWING_CONSENSUS, oldval, this.showingConsensus);
			repaint(); // redraw not necessary, just repaint
		}
	}

	/**
	 * @return the showingSelection
	 */
	public boolean isShowingSelection() {
		return showingSelection;
	}

	/**
	 * @param showingSelection the showingSelection to set
	 */
	public void setShowingSelection(boolean showingSelection) {
		boolean oldval = this.showingSelection;
		if (this.showingSelection!=showingSelection){
			this.showingSelection = showingSelection;
			firePropertyChange(PROP_SHOWING_SELECTION, oldval, this.showingSelection);
			repaint(); // redraw not necessary, just repaint
		}
	}

	/**
	 * @return the sequenceVisibilityModel
	 */
	public SequenceVisibilityModel getVisibilityModel() {
		return visibilityModel;
	}

	/**
	 * @param sequenceVisibilityModel the sequenceVisibilityModel to set
	 */
	public void setVisibilityModel(SequenceVisibilityModel sequenceVisibilityModel) {
		SequenceVisibilityModel oldval = this.visibilityModel;
		this.visibilityModel = sequenceVisibilityModel;
		sequenceVisibilityModel.addVisibilityListener(this);
		firePropertyChange(PROP_VISIBILITY_MODEL, oldval, this.visibilityModel);
	}

	@Override
	public void visibilityChanged(AlignmentVisibilityChangedEvent e) {
		if (automaticRedraw && !e.getValueIsAdjusting()) {
			redraw();
		}
	}

	public boolean isShowingGroup(int group){
		return groupVisibility.get(group);
	}
	
	public void setShowingGroup(int group, boolean value){
		Boolean oldval = groupVisibility.get(group);
		groupVisibility.put(group, value);
		if (sequenceGroups.containsValue(group)){
			firePropertyChange(PROP_SHOWING_GROUP, oldval, (Boolean)value);
			repaint();
		}
	}

	/**
	 * @return the sequenceBundleToolBar
	 */
	public SequenceBundleToolBar createSequenceBundleToolBar() {
		this.sequenceBundleToolBar=new SequenceBundleToolBar(this);
		return sequenceBundleToolBar;
	}

	/**
	 * @return the columnAnnotation
	 */
	public ColumnAnnotation getColumnAnnotation() {
		return columnAnnotation;
	}

	/**
	 * @param columnAnnotation the columnAnnotation to set
	 */
	public void setColumnAnnotation(ColumnAnnotation columnAnnotation) {
		ColumnAnnotation oldval = this.columnAnnotation;
		this.columnAnnotation = columnAnnotation;
		firePropertyChange(PROP_COLUMN_ANNOTATION, oldval, this.columnAnnotation);
		createColumnAnnotationColorGradient();
		repaint();
	}

	/**
	 * @return the legendRenderer
	 */
	public AbstractLegendRenderer getLegendRenderer() {
		return legendRenderer;
	}

	/**
	 * @param legendRenderer the legendRenderer to set
	 */
	public void setLegendRenderer(AbstractLegendRenderer legendRenderer) {
		AbstractLegendRenderer oldval = this.legendRenderer;
		this.legendRenderer = legendRenderer;
		if (this.legendRenderer!=null) {
			this.alphabet = this.legendRenderer.getAlphabet();
		}
		legendImage = legendRenderer.renderLegend(bundleRenderer.getCellHeight(), SequenceBundleRenderer.OFFSET_Y);		
		firePropertyChange(PROP_LEGEND_RENDERER, oldval, this.legendRenderer);
		if (automaticRedraw) {
			redraw();
		}
	}

	private void createColumnAnnotationColorGradient() {
		if (columnAnnotation==null || columnAnnotation.getColumnValues()==null || columnAnnotation.getRanks()==null){
			columnAnnotationColorGradient=null;
			return;
		}
		
		double[] values = columnAnnotation.getColumnValues();
		int[] ranks = columnAnnotation.getRanks();
		int firstNonNan=0;
		int lastNonNan=ranks.length-1;
		for (int i=0;i<ranks.length;i++){
			if (Double.isNaN(values[ranks[i]])){
				firstNonNan++;
			} else {
				break;
			}
		}
		for (int i=ranks.length-1;i>=0;i--){
			if (Double.isNaN(values[ranks[i]])){
				lastNonNan--;
			} else {
				break;
			}
		}
		columnAnnotationColorGradient = GUIutils.createColorGradient(Color.WHITE, Color.GREEN, values, values[ranks[firstNonNan]], values[ranks[lastNonNan]], 10, Color.WHITE);
	}
	
	
	private class SequenceTransferHandler extends TransferHandler {
		int seqCount=0;
		
		@Override
		public int getSourceActions(JComponent c) {
			return COPY;
		}
		
		@Override
		public Transferable createTransferable(JComponent c) {
//			int[] selectedIndices = gridPointToSequenceIndices(getCurrentMouseGridPoint());
			int[] selectedIndices = GUIutils.getSelectedIndices(sequenceSelectionModel);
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
