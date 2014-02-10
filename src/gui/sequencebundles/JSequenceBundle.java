/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.sequencebundles;

import com.general.containerModel.CollectionEvent;
import com.general.containerModel.CollectionListener;
import com.general.containerModel.impl.MapDefaultValueDecorator;
import com.general.containerModel.impl.MapListenerDecorator;
import com.general.gui.progress.DefaultProgressable;
import com.general.gui.progress.Progressable;
import com.general.utils.GeneralUtils;
import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import de.biozentrum.bioinformatik.alignment.selection.AlignmentSelectionModel;
import de.biozentrum.bioinformatik.alignment.selection.DefaultAlignmentSelectionModel;
import de.biozentrum.bioinformatik.sequence.Sequence;
import de.biozentrum.bioinformatik.sequence.SequenceAlphabet;
import gui.TransferableSequences;
import gui.sequencebundles.event.DefaultGridSelectionModel;
import gui.sequencebundles.event.GridPoint;
import gui.sequencebundles.event.GridSelectionModel;
import gui.sequencebundles.event.SequenceBundlesMouseEvent;
import gui.sequencebundles.event.SequenceBundlesMouseListener;
import gui.sequencebundles.tooltip.SBToolTipFactory;
import gui.sequencebundles.tooltip.SBToolTipPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.datatransfer.Transferable;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.image.BufferedImage;
import java.awt.image.RenderedImage;
import java.awt.image.WritableRenderedImage;
import java.awt.image.renderable.ParameterBlock;
import java.util.HashMap;
import java.util.Map;
import javax.media.jai.JAI;
import javax.media.jai.RenderedOp;
import javax.swing.DefaultListSelectionModel;
import javax.swing.JComponent;
import javax.swing.JToolTip;
import javax.swing.ListSelectionModel;
import javax.swing.ToolTipManager;
import javax.swing.TransferHandler;
import static javax.swing.TransferHandler.COPY;
import org.biojava.bio.gui.sequence.LabelledSequenceRenderer;
import org.jaitools.tiledimage.DiskMemImage;
import prefuse.util.ui.JCustomTooltip;
import res.AlvisResources;

/**
 *
 * @author rfs
 */
public class JSequenceBundle extends JComponent {
	char gapChar;
	Map<Sequence, Integer> sequenceGroups;
	MultipleAlignment alignment;
	final SequenceBundlesRenderer bundleRenderer;
	private AbstractLegendRenderer legendRenderer;
	GridPoint lastMouseGridPoint=GridPoint.invalidGridPoint();
	GridPoint currentMouseGridPoint=GridPoint.invalidGridPoint();
	GridSelectionModel gridSelectionModel = new DefaultGridSelectionModel();
	ListSelectionModel sequenceSelectionModel = new DefaultListSelectionModel();
	AlignmentSelectionModel alignmentSelectionModel;
	boolean selectionEnabled=true;
	SequenceAlphabet alphabet;
	SequenceBundlesEventManager eventManager;
	private SBToolTipPanel ttColHeader = SBToolTipFactory.createColHeaderToolTipPanel(this);
	private final SBToolTipPanel ttGridCell = SBToolTipFactory.createGridCellToolTipPanel(this);
	private SBToolTipPanel tt;
	private BufferedImage legendImage;
	int bundleIndent = 150;
	DefaultProgressable progressModel = new DefaultProgressable();
	Map<Integer, Color> groupColors;
	boolean automaticRedraw=true;
			
	public JSequenceBundle(char gapChar, int cellWidth) {
		this(null, null, null, gapChar, cellWidth);
	}
	
	public JSequenceBundle(MultipleAlignment alignment, Map<Sequence,Integer> sequenceGroups, Map<Integer, Color> groupColors, char gapChar, int cellWidth) {
		this.gapChar = gapChar;
		// setup groups
		if (sequenceGroups==null) {
			sequenceGroups = new MapDefaultValueDecorator<>(new HashMap<Sequence, Integer>(), 0);
		} 
		this.sequenceGroups = sequenceGroups;
		// and colors
		MapListenerDecorator.getInstance(this.sequenceGroups).addCollectionListener(new SequenceGroupsListener());		
		if (groupColors==null) {
			groupColors = new MapDefaultValueDecorator<>(new HashMap<Integer, Color>(), SequenceBundlesRenderer.DEFAULT_BUNDLE_COLOR);
		} 
		this.groupColors = groupColors;
		
		if (alignment!=null) {
			this.alignment = alignment;
			this.alphabet = alignment.getAlphabet();
		} else {
			this.alignment = new MultipleAlignment();
			this.alphabet = new SequenceAlphabet();
		}
		alignmentSelectionModel = new DefaultAlignmentSelectionModel(this.alignment);
		bundleRenderer =  new SequenceBundlesRenderer(this);						
		bundleRenderer.setCellWidth(cellWidth);
		legendRenderer = AbstractLegendRenderer.createDefaultLegendRenderer(this.alphabet);
		this.alphabet = legendRenderer.alphabet; // might have changed
		bundleRenderer.init();
		legendImage = legendRenderer.renderLegend(bundleRenderer.getCellHeight(), SequenceBundlesRenderer.OFFSET_Y);
		
		ToolTipManager.sharedInstance().registerComponent(this);
		ToolTipManager.sharedInstance().setInitialDelay(100);
		ToolTipManager.sharedInstance().setDismissDelay(5000);
		ToolTipManager.sharedInstance().setReshowDelay(0);
		this.setBackground(Color.WHITE);
		this.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				GridPoint p = pixelToGrid(e.getPoint());	
				fireSequenceBundlesGridClickedEvent(new SequenceBundlesMouseEvent(e, p));
			}
			
			@Override
			public void mouseExited(MouseEvent e) {
				if (lastMouseGridPoint.isValidGridPoint()) {
					fireSequenceBundlesGridCellLeft(new SequenceBundlesMouseEvent(e, lastMouseGridPoint));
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
			
			
			
		});
		
		this.addMouseMotionListener(new MouseMotionAdapter() {
			@Override
			public void mouseMoved(MouseEvent e) {
				GridPoint p = pixelToGrid(e.getPoint());
				if (!p.equals(lastMouseGridPoint)) { // 
					if (lastMouseGridPoint.isValidGridPoint()) {
						fireSequenceBundlesGridCellLeft(new SequenceBundlesMouseEvent(e, lastMouseGridPoint));
//						System.out.println("cell left, current: " + currentMouseGridPoint + ", last: " + lastMouseGridPoint);
					}
					if (p.isValidGridPoint()) { // grid position valid and has changed
						fireSequenceBundlesGridCellEntered(new SequenceBundlesMouseEvent(e, p));
//						System.out.println("cell entered, current: " + currentMouseGridPoint + ", last: " + lastMouseGridPoint);
					}
				}
				lastMouseGridPoint=p;
			}

			@Override
			public void mouseDragged(MouseEvent e) {
				if (currentMouseGridPoint.isWithinGrid()) {
					JComponent c = (JComponent)e.getSource();
					TransferHandler h = c.getTransferHandler();
					h.exportAsDrag(c, e, TransferHandler.COPY);
				}
			}
		});

		eventManager = new SequenceBundlesEventManager(this);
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
//			ParameterBlock pb = new ParameterBlock();
//			pb.addSource(img);
//     
//			pb.add((float)visibleRect.getX());
//			pb.add((float)visibleRect.getY());
//			pb.add((float)visibleRect.getWidth());
//			pb.add((float)visibleRect.getHeight());
//
//			//Creates the cropped area
//			RenderedOp image = JAI.create("crop", pb);			
			return dmimg.getAsBufferedImage(visibleRect, null);
//			return image.getAsBufferedImage();
		} else {
			throw new IllegalArgumentException("Image must be BufferedImage or DiskMemImage!");
		}
	}
	
	@Override
	protected void paintComponent(Graphics g) {
		Graphics2D gc = (Graphics2D)g.create();
		gc.setColor(getBackground());
		gc.fillRect(0, 0, getWidth(), getHeight());

		BufferedImage img = new BufferedImage(getVisibleRect().width, bundleRenderer.getDrawingAreaHeight(), BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2 = img.createGraphics();
		fillToRight(g2, bundleRenderer.getBackgroundImageHorizontalLines(),getVisibleRect().width, 0);
		g2.drawImage(visibleSubImage(bundleRenderer.getBackgroundImageColumnHeader()), 0,0, null);
		g2.drawImage(visibleSubImage(bundleRenderer.getSequenceImage()),0,0,null);
		g2.drawImage(visibleSubImage(bundleRenderer.getSelectedSequenceImage()),0,0,null);
		g2.dispose();

		// draw legend image
		BufferedImage img2 = new BufferedImage(bundleIndent, bundleRenderer.getDrawingAreaHeight(), BufferedImage.TYPE_INT_ARGB);
		g2 = img2.createGraphics();
		g2.setColor(getBackground());
		g2.fillRect(0, 0, img2.getWidth(), img2.getHeight()); // make background opaque
		fillToRight(g2, bundleRenderer.getBackgroundImageHorizontalLines(), bundleIndent, bundleRenderer.OFFSET_X);
		g2.drawImage(legendImage, 0,0,null);
		g2.dispose();

		fillToRight(gc, bundleRenderer.getBackgroundImageVerticalLines(), getVisibleRect().width+getVisibleRect().x, bundleIndent);				
		gc.drawImage(img, bundleIndent+ getVisibleRect().x, 0, this);		
		
		// draw selection caret
		if (currentMouseGridPoint.isWithinGrid()) {
			Point pixel = gridToPixel(currentMouseGridPoint);
			gc.drawImage(bundleRenderer.getSelectionCaret(), pixel.x , pixel.y, null);
		}
		
		// draw selection markers
		for (GridPoint gp:gridSelectionModel.getSelectedGridPoints()) {
			Point p = gridToPixel(gp);
			gc.drawImage(bundleRenderer.getSelectionMarker(), p.x, p.y, null);
		}

		gc.drawImage(img2, getVisibleRect().x, 0, this); 
	}
	
	public void redraw() {
		bundleRenderer.init();
		repaint();
	}
	
	public BufferedImage getSequenceBundleImage() {
		if (!bundleRenderer.isInitialised()) {
			return new BufferedImage(0,0,BufferedImage.TYPE_INT_ARGB);
		}
		BufferedImage theImage = new BufferedImage(bundleRenderer.getDrawingAreaWidth() + legendImage.getWidth(), bundleRenderer.getDrawingAreaHeight(), BufferedImage.TYPE_INT_ARGB);
		Graphics2D gc = (Graphics2D)theImage.createGraphics();
		gc.setColor(getBackground());
		gc.fillRect(0, 0, getWidth(), getHeight());

		BufferedImage img = new BufferedImage(bundleRenderer.getDrawingAreaWidth(), bundleRenderer.getDrawingAreaHeight(), BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2 = img.createGraphics();
		fillToRight(g2, bundleRenderer.getBackgroundImageHorizontalLines(),getVisibleRect().width, 0);
		g2.drawImage(bundleRenderer.getBackgroundImageColumnHeader(), 0,0, null);
		g2.drawImage(bundleRenderer.getSequenceImage().getAsBufferedImage(),0,0,null);
		g2.dispose();

		// draw legend image
		BufferedImage img2 = new BufferedImage(legendImage.getWidth(), bundleRenderer.getDrawingAreaHeight(), BufferedImage.TYPE_INT_ARGB);
		g2 = img2.createGraphics();
		g2.setColor(getBackground());
		g2.fillRect(0, 0, img2.getWidth(), img2.getHeight()); // make background opaque
		fillToRight(g2, bundleRenderer.getBackgroundImageHorizontalLines(), bundleIndent, bundleRenderer.OFFSET_X);
		g2.drawImage(legendImage, 0,0,null);
		g2.dispose();

		fillToRight(gc, bundleRenderer.getBackgroundImageVerticalLines(),theImage.getWidth(),0);				
		gc.drawImage(img, legendImage.getWidth(), 0, this);		
		
		gc.drawImage(img2, getVisibleRect().x, 0, this); 
		gc.dispose();
		return theImage;
	}

	
	private void fillToRight(Graphics2D g, BufferedImage img, int targetWidth, int offset) {
		for (int i=0;i<Math.ceil((float)targetWidth/img.getWidth());i++) {
			g.drawImage(img, offset + i * img.getWidth(),0, null);
		}
	}
	
	GridPoint pixelToGrid(Point p) {
		int xTranslated = p.x - bundleIndent;
		int yTranslated = p.y - bundleRenderer.OFFSET_Y;
		int column;
		int row;
		
		if (xTranslated<(bundleRenderer.getCellWidth()/2)) {
			column=GridPoint.HEADER;
		} else if (xTranslated>=bundleRenderer.columnToXRight(alignment.getLength()-1)) {
			column=GridPoint.OUT_OF_RANGE;
		} else {
			int tmp = xTranslated - ((bundleRenderer.getCellWidth()-2) / 2);
			column = (int) Math.floor(tmp / bundleRenderer.getCellWidth());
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
	
	Point gridToPixel(GridPoint p) {
		Point retval = new Point(bundleRenderer.columnToXLeft(p.x)+bundleIndent, bundleRenderer.rowToYTop(p.y));
		return retval;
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
	public void setIsSelectionEnabled(boolean isSelectionEnabled) {
		if (!isSelectionEnabled && this.selectionEnabled) {
			clearSelection();
		}
		this.selectionEnabled = isSelectionEnabled;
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
		this.sequenceSelectionModel = lsm;
		sequenceSelectionModel.addListSelectionListener(eventManager.sequenceSelectionListener);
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
		this.gridSelectionModel = gridSelectionModel;
		gridSelectionModel.addGridSelectionListener(eventManager.gridSelectionListener);
	}

	public void setAlignmentSelectionModel(AlignmentSelectionModel asm) {
		this.alignmentSelectionModel = asm;
		this.alignmentSelectionModel.addAlignmentSelectionListener(eventManager.alignmentSelectionListener);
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
		legendImage = legendRenderer.renderLegend(bundleRenderer.getCellHeight(), bundleRenderer.OFFSET_Y);		
		// renderer can modify the alphabet, therefore
		this.alphabet = legendRenderer.getAlphabet();
		ttColHeader = SBToolTipFactory.createColHeaderToolTipPanel(this);
		tt=null;
		if (automaticRedraw) {
			redraw();
		}
	}

	/**
	 * @return the sequenceGroups
	 */
	public Map<Sequence, Integer> getSequenceGroups() {
		return sequenceGroups;
	}

	/**
	 * @param sequenceGroups the sequenceGroups to set
	 * @param groupColors
	 */
	public void setSequenceGroups(Map<Sequence, Integer> sequenceGroups, Map<Integer, Color> groupColors) {
		MapListenerDecorator l = MapListenerDecorator.getInstance(sequenceGroups);
		l.addCollectionListener(new SequenceGroupsListener());
		this.sequenceGroups=l;
		
		MapListenerDecorator l2 = MapListenerDecorator.getInstance(groupColors);
		l2.addCollectionListener(new SequenceGroupsListener());
		this.groupColors=l2;
		
		if (automaticRedraw) {
			redraw();
		}
	}

	@Override
	public JToolTip createToolTip() {
		if (lastMouseGridPoint!=currentMouseGridPoint || tt==null) { // cell changed
			if (currentMouseGridPoint.isColHeader()) {
				tt = ttColHeader;
			} 
			if (currentMouseGridPoint.isWithinGrid()){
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
		this.gapChar = gapChar;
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
		this.bundleIndent = bundleIndent;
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
		this.automaticRedraw = automaticRedraw;
	}

	private class SequenceGroupsListener implements CollectionListener {
			private void process(CollectionEvent e) {
				if (!e.getValueIsAdjusting()) {
					bundleRenderer.init();
					repaint();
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
	}
	
	private class SequenceTransferHandler extends TransferHandler {
		int seqCount=0;
		
		@Override
		public int getSourceActions(JComponent c) {
			return COPY;
		}
		
		@Override
		public Transferable createTransferable(JComponent c) {
			int[] selectedIndices = gridPointToSequenceIndices(getCurrentMouseGridPoint());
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
