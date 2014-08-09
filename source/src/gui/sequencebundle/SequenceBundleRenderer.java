/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.sequencebundle;

import com.dictiography.collections.IndexedNavigableSet;
import com.dictiography.collections.IndexedTreeSet;
import com.general.utils.GUIutils;
import com.general.utils.GeneralUtils;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsEnvironment;
import java.awt.Polygon;
import java.awt.Stroke;
import java.awt.Transparency;
import java.awt.font.TextLayout;
import java.awt.geom.AffineTransform;
import java.awt.geom.CubicCurve2D;
import java.awt.geom.Line2D;
import java.awt.image.BufferedImage;
import java.awt.image.ColorModel;
import java.awt.image.Raster;
import java.awt.image.SampleModel;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.event.EventListenerList;
import org.jaitools.tiledimage.DiskMemImage;

/**
 *
 * @author Roland Schwarz (rfs32@cam.ac.uk)
 */
public class SequenceBundleRenderer {
	// CONSTANTS
	private static final int TEXT_SIZE_COL_NUMBERS=11;
    static final int OFFSET_X=10; // space between left edge of drawing area and the legend
    static final int OFFSET_Y = 40; // space between top edge of drawing area and the plot
	public static final Color LINE_COLOR = new Color(0,0,80,25);
	public static final Color TEXT_COLOR = new Color(0,0,80,255);
	private static final int COLUMNS_PER_TILE = 5;
	private static final int MAX_NUMBER_OF_THREADS=1;
    static final int TANG_L = 20; // curvature of the bundles
    static final int TANG_R = 20;
	private static final int MAX_FIND_ALPHA_ITERATIONS=500;
	
	private final JSequenceBundle view;
	private final ExecutorService threadPool = Executors.newFixedThreadPool(MAX_NUMBER_OF_THREADS);	
	private final EventListenerList listenerList = new EventListenerList();
	
	boolean initialised=false;
	private DiskMemImage[] sequenceImage;
	private DiskMemImage selectedSequenceImage;
	private BufferedImage selectionCaret;
	private BufferedImage selectionMarker;	
	private BufferedImage columnMarker;	
	private int[][] yPositions;
	private BufferedImage backgroundImageLegend;
	private BufferedImage backgroundImageHorizontalLines;
	private BufferedImage backgroundImageVerticalLines;
	private BufferedImage backgroundImageColumnHeader;
	
	IndexedNavigableSet<Integer> groupIDs;
	
    //int baseX = 25; // step size in X direction (effectively X-axis zoom)
    int baseY = 20;//45; // step size in the Y direction (effectively Y-axis zoom)
    private int drawingAreaHeight = 300;
    private int drawingAreaWidth = 1000;
    private int[][] cumulativeOffset;
	private int alpha[];
	private int numberOfGroups;
    private CubicCurve2D[][] curves;
	private Line2D[][] lines;
	private int findAlphaIterationCount;
	private int[] sequenceIndexToGroupIndex;
	private int[][] groupIndexToSequenceIndices;
	private final GraphicsConfiguration graphicsConfig;
	private RenderWorker worker;
	private SequenceBundleConfig bundleConfig;
			
    public SequenceBundleRenderer(JSequenceBundle view) {
		this.view=view;
		this.bundleConfig = view.bundleConfig;
		this.view.addPropertyChangeListener(JSequenceBundle.PROP_BUNDLECONFIG, new PropertyChangeListener() {
			@Override
			public void propertyChange(PropertyChangeEvent evt) {
				bundleConfig = SequenceBundleRenderer.this.view.bundleConfig;
			}
		});
		this.graphicsConfig = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice().getDefaultConfiguration();
		calculateSize();
    }
	
    public SequenceBundleRenderer(JSequenceBundle view, SequenceBundleConfig bundleConfig) {
		this.view = view;
		this.bundleConfig = bundleConfig;
		this.graphicsConfig = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice().getDefaultConfiguration();
		calculateSize();
	}	

	// BEGIN INITIALIZATION METHODS
	public void init() { // should be called once after the alignment has been set
		if (worker != null && worker.isRunning()) {
			worker.cancel(true);
		}
		
		if (view.alignment==null || view.alphabet==null) {
			sequenceImage=null;
			selectedSequenceImage=null;
			selectionCaret=null;
			selectionMarker=null;	
			backgroundImageLegend=null;
			backgroundImageHorizontalLines=null;
			backgroundImageVerticalLines=null;
			yPositions=null;
			cumulativeOffset=null;
			curves=null;
			initialised=false;
		} else { 
			calculateSize();		
			setupArraysAndPositions();
			determineAlpha();
			prerenderSelectionMarker();
			prerenderSelectionCaret();
			prerenderColumnMarker();
			prerenderBackgroundHorizontalLines();
			prerenderBackgroundVerticalLines();
			renderAllSequences();
			renderColumnHeaders();
			initialised=true;
		}

		// change tileWidth depending on the configured cellWidth
		bundleConfig.addPropertyChangeListener(SequenceBundleConfig.PROP_CELLWIDTH, new PropertyChangeListener() {
			@Override
			public void propertyChange(PropertyChangeEvent evt) {
				calculateSize();
			}
		});
	}
	
	BufferedImage createBufferedImage(int width, int height){
		int scaledWidth = (int)Math.ceil(width * bundleConfig.dpi / SequenceBundleConfig.DEFAULT_DPI);
		int scaledHeight = (int)Math.ceil(height * bundleConfig.dpi / SequenceBundleConfig.DEFAULT_DPI);
		return graphicsConfig.createCompatibleImage(scaledWidth, scaledHeight, Transparency.TRANSLUCENT);
	}
	
	Graphics2D createBufferedImageGraphics(BufferedImage img) {
		Graphics2D g = img.createGraphics();
		GUIutils.setQualityRenderingHints(g);
		scaleGraphics(g);
		return g;
	}
	
	DiskMemImage createDiskMemImage(int width, int height) {
		int scaledWidth = (int)Math.ceil(width * bundleConfig.dpi / SequenceBundleConfig.DEFAULT_DPI);
		int scaledHeight = (int)Math.ceil(height * bundleConfig.dpi / SequenceBundleConfig.DEFAULT_DPI);
		
		ColorModel cm = ColorModel.getRGBdefault();
		SampleModel sm = cm.createCompatibleSampleModel(getTileWidth(), getDrawingAreaHeight());
		
		return new DiskMemImage(scaledWidth, scaledHeight, sm, cm);
	}
	
	Graphics2D scaleGraphics(Graphics2D g) {
		g.scale(bundleConfig.dpi / SequenceBundleConfig.DEFAULT_DPI, bundleConfig.dpi / SequenceBundleConfig.DEFAULT_DPI);
		return g;
	}
	
	int getTileWidth() {
		int tileWidth = (int) Math.ceil(bundleConfig.cellWidth * COLUMNS_PER_TILE * bundleConfig.dpi / SequenceBundleConfig.DEFAULT_DPI);
		return tileWidth;
	}
	/**
	 * Determines the per-thread alpha to use for each group individually
	 */
	private void determineAlpha() {
		int ngroups = groupIDs.size();
		alpha = new int[ngroups];
		int maxSequencesPerCell[]=new int[ngroups];
		for (int j=0;j<groupIDs.size();j++){
			for (int i=0;i<view.getAlignment().getLength();i++){
				int[] sequenceIndices = groupIndexToSequenceIndices[j];
				Map<Character, Integer> counts = view.getAlignment().getSymbolCounts(i, sequenceIndices);
				try{
					int newmax = Collections.max(counts.values());
					if (newmax>maxSequencesPerCell[j]){
						maxSequencesPerCell[j]=newmax;
					}
				} catch (NoSuchElementException ex) {}
			}
			if (maxSequencesPerCell[j]>0) {
				int c = (int)Math.ceil(maxSequencesPerCell[j]/(float) bundleConfig.maxBundleWidth);
				double newalpha;
				try {
					newalpha = findalpha(0.0, 0.75, 0.9, c) * 255;
				} catch (MaxIterationsExceededException ex) {
					newalpha = Math.min(255, 6000 / (view.alignment.getSequenceCount()+1));
				}
				alpha[j]=(int)newalpha;
			} else {
				alpha[j] =0;
			}
		}
	}

	private double alphafun(double basealpha, int npixel){
		if (npixel==1) return basealpha;
		return basealpha + (1-basealpha) * alphafun(basealpha, npixel-1);
	}
	
	private double findalpha(double left, double right, double target, int npixel) throws MaxIterationsExceededException{
		if (findAlphaIterationCount>MAX_FIND_ALPHA_ITERATIONS) {
			findAlphaIterationCount = 0;
			throw new MaxIterationsExceededException("Number of iterations exceeded (" + MAX_FIND_ALPHA_ITERATIONS + ")");
		}
		findAlphaIterationCount++;
		double leftval = alphafun(left, npixel);
		double rightval = alphafun(right, npixel);
		double slope = (rightval-leftval)/(right-left);
				
		double middle = (target-leftval) / slope;
		double middleval = alphafun(middle, npixel);
		if (Math.abs(middleval-target)<0.05){
			return middle;
		}
		if (middleval<target){
			return(findalpha(middle, right, target, npixel));
		} else {
			return(findalpha(left, middle, target, npixel));
		}
	}
	
	
	private void calculateSize() {
		baseY = bundleConfig.maxBundleWidth + 1;
		drawingAreaHeight = 2 * OFFSET_Y + (view.alphabet.size()+1) * bundleConfig.cellHeight;
		drawingAreaWidth = columnToXRight(view.alignment.length()-1)+1;
    }

	private void setupArraysAndPositions() {
        cumulativeOffset = new int [view.alignment.getLength()] [view.alphabet.size()+1]; // acount for the GAP char, and for not found characters which will return -1 in the index
        yPositions = new int[view.alignment.getSequenceCount()+1][view.alignment.getLength()];
		
		// groupIDs contains the numeric ids of the groups. The position in the
		// indexed set is the group index. This is in case the group ids are not consecutive.
		groupIDs = new IndexedTreeSet<>(view.sequenceGroups.values());
		int nSequencesInDefGroup = view.alignment.getSequenceCount()-view.sequenceGroups.size();
		if (nSequencesInDefGroup>0){
			groupIDs.add(0);
		}
		numberOfGroups = groupIDs.size();
		
		// this array now maps the sequence indices in the alignment to the group indices (not
		// the group ids. So instead of always looking up the group a sequence and then finding 
		// its index we can just refer to this array.
		sequenceIndexToGroupIndex = new int[view.alignment.getSequenceCount()+1];
		for (int i=0;i<view.alignment.getSequenceCount();i++){
			sequenceIndexToGroupIndex[i]=groupIDs.entryIndex(view.sequenceGroups.get(view.alignment.getSequence(i)));
		}
		sequenceIndexToGroupIndex[view.alignment.getSequenceCount()]=0; // consensus always in group 0 which always has index 0
		
		// this array does exactly the opposite, it maps group indices to sequence indices
		groupIndexToSequenceIndices = new int[numberOfGroups][];
		for (Integer group:groupIDs){
			int groupIndex = groupIDs.entryIndex(group);
			List<Integer> sequenceIndexList = new ArrayList<>();
			for (int i=0;i<view.alignment.getSequenceCount();i++){
				if (view.sequenceGroups.get(view.alignment.getSequence(i)).equals(group)){
					sequenceIndexList.add(i);
				}
			}
			// convert to int[]
			int[] sequenceIndices = new int[sequenceIndexList.size()];
			for (int i=0;i<sequenceIndexList.size();i++){
				sequenceIndices[i]=sequenceIndexList.get(i);
			}
			groupIndexToSequenceIndices[groupIndex]=sequenceIndices;
		}
		
		for (int z = 0; z <= view.alignment.getSequenceCount(); z++) {
			int groupIndex=sequenceIndexToGroupIndex[z];
			
            for (int ii=0; ii<view.alignment.getLength(); ii++) {
				char position=bundleConfig.gapChar;
				if (z<view.alignment.getSequenceCount()) {
					position = view.alignment.getColumn(ii)[z];
				} else { // consensus
					Map<Character, Integer> counts = view.alignment.getSymbolCounts(ii);
					Integer max=0;
					for (Entry<Character,Integer> e:counts.entrySet()){
						if (e.getValue()>max){
							max=e.getValue();
							position = e.getKey();
						}
					}
				}
                int alphabetIndex;
                if (position == bundleConfig.gapChar) {
                    alphabetIndex = view.alphabet.size();
                } else {
                    alphabetIndex = view.alphabet.indexOf(position);
                }
                yPositions[z][ii] = calculateYPosition(ii, alphabetIndex, groupIndex);
            }
		}		

		// setup bezier curves
		int span = getCellSpan();
		curves = new CubicCurve2D[view.alignment.getSequenceCount()+1][Math.max(0, view.alignment.getLength()-1)];
		lines = new Line2D[view.alignment.getSequenceCount()+1][Math.max(0, view.alignment.getLength())];
		for (int z = 0; z <= view.alignment.getSequenceCount(); z++) {
			for (int ii=0; ii<view.alignment.getLength(); ii++) {
				int xfrom = columnToXCenter(ii) + (int)Math.round(span / 2.0);
				int xto = columnToXCenter(ii+1) - 1 - (int)Math.round(span / 2.0);

				if (ii<view.alignment.getLength()-1) {
					curves[z][ii]=new CubicCurve2D.Float(xfrom, yPositions[z][ii], xfrom+TANG_L, yPositions[z][ii], xto-TANG_R, yPositions[z][ii+1], xto, yPositions[z][ii+1]);
				}
				lines[z][ii] = new Line2D.Float(xfrom-span-1, yPositions[z][ii], xfrom-1, yPositions[z][ii]);
			}
		}		
		
		
	}
	
	private int getCellSpan() {
		int span = (int)Math.floor(bundleConfig.cellWidth * bundleConfig.horizontalExtent);
		if (span % 2 ==0) { // even span, make odd so it has a symmetric center pixel
			span = span-1;
		}
		return span;
	}
	
    private int calculateYPosition(int colIndex, int alphabetIndex, int groupIndex) {
		int groupBundleWidth = bundleConfig.maxBundleWidth / numberOfGroups;
		int cellHeight = bundleConfig.cellHeight;
        cumulativeOffset[colIndex][alphabetIndex] ++;
		int y = OFFSET_Y + (cellHeight - bundleConfig.maxBundleWidth)/2 + 1 + alphabetIndex * cellHeight  + groupIndex * groupBundleWidth + cumulativeOffset[colIndex][alphabetIndex] % groupBundleWidth;        
	
        return y;
    }

	private void prerenderSelectionMarker() {
		int cellWidth = bundleConfig.cellWidth;
		int cellHeight = bundleConfig.cellHeight;
		
		this.selectionMarker = createBufferedImage(cellWidth, cellHeight);
		Graphics2D g2 = createBufferedImageGraphics(this.selectionMarker);
		g2.setColor(bundleConfig.colorModel.getSelectionMarkerColor());
		g2.fillRect(0, 0, cellWidth, cellHeight);
		g2.dispose();
	}
	
	private void prerenderColumnMarker() {
		int cellWidth = bundleConfig.cellWidth;
		int cellHeight = bundleConfig.cellHeight;
		
		this.columnMarker = createBufferedImage(cellWidth, cellHeight);
		Graphics2D g2 = createBufferedImageGraphics(columnMarker);		
		int offset = 3;
		
		g2.setColor(bundleConfig.colorModel.getSelectionMarkerColor());
		Polygon p = new Polygon();
		p.addPoint(0+offset, 0+offset);
		p.addPoint(cellWidth-offset, 0+offset);
		p.addPoint(cellWidth/2, cellHeight-offset);
		g2.fillPolygon(p);
		g2.setColor(bundleConfig.colorModel.getSelectionCaretColor());
		g2.drawPolygon(p);
		g2.dispose();
	}
	
	private void prerenderSelectionCaret() {
		int cellWidth = bundleConfig.cellWidth;
		int cellHeight = bundleConfig.cellHeight;
		
		this.selectionCaret = createBufferedImage(cellWidth, cellHeight);
		Graphics2D g2 = createBufferedImageGraphics(selectionCaret);
		g2.setColor(bundleConfig.colorModel.getSelectionCaretColor());
		g2.setStroke(new BasicStroke(3));
		g2.drawRect(0, 0, cellWidth-1, cellHeight-1);
		g2.dispose();
	}
	// END INITIALIZATION METHODS
	public BufferedImage renderConsensusSequence(int columnFrom, int columnTo) {
		BufferedImage img = createBufferedImage(columnToXRight(columnTo)-columnToXLeft(columnFrom), getDrawingAreaHeight());		
		Graphics2D g = createBufferedImageGraphics(img);
		int[] consensusIndex = new int[] {view.alignment.getSequenceCount()}; // consensus is first additional
		Color[] consensusColor = new Color[]{bundleConfig.colorModel.getConsensusColor()};
		int[] segmentIndices = GeneralUtils.range(columnFrom, columnTo);
		Stroke s = g.getStroke();
		g.setStroke(new BasicStroke(2));
		g.translate(-columnToXLeft(columnFrom), 0);
		drawBundleSegments(g, consensusIndex, segmentIndices, consensusColor, false, true);
		g.setStroke(s);
		g.dispose();
		return img;
	}
	
	public void renderAllSequences() {
		sequenceImage = new DiskMemImage[numberOfGroups];
		Color[] groupColors = new Color[numberOfGroups];
		for (int i=0;i<numberOfGroups;i++){
			sequenceImage[i]=createDiskMemImage(getDrawingAreaWidth(), getDrawingAreaHeight());
			int groupID = groupIDs.exact(i);
			groupColors[i] = bundleConfig.colorModel.get(groupID);
		}
		drawSequencesInBackground(sequenceImage, groupIndexToSequenceIndices, groupColors, true);		
	}

	private void renderColumnHeaders() {
		BufferedImage img = createBufferedImage(getDrawingAreaWidth(), 50);
		Graphics2D g = createBufferedImageGraphics(img);
		g.setColor(TEXT_COLOR);
        for (int i=0;i<view.alignment.length();i++) {
			int xposchar = columnToXCenter(i);
			String text = Integer.toString(i+1);
			Font f = g.getFont();
			TextLayout layout = new TextLayout(text, f, g.getFontRenderContext());							
			while (layout.getBounds().getWidth()>=(bundleConfig.cellWidth-4)) {
				f = new Font(f.getName(), f.getStyle(), f.getSize()-1);
				layout = new TextLayout(text, f, g.getFontRenderContext());	
				g.setFont(f);
			}
			g.drawString(text, xposchar - (int)layout.getBounds().getWidth()/2, OFFSET_Y-5);
        }
		g.dispose();
		this.backgroundImageColumnHeader=img;
	}
	
	
	public void renderSelectedSequences(int[] selectionIndices) {
		selectedSequenceImage = createDiskMemImage(getDrawingAreaWidth(), getDrawingAreaHeight());

		if (selectionIndices.length>0) {
			DiskMemImage[] tmpimgs = new DiskMemImage[]{selectedSequenceImage};
			int[][] tmpidx = new int[][]{selectionIndices};
			Color[] tmpcol = new Color[]{bundleConfig.colorModel.getSelectionColor()};
			drawSequencesInBackground(tmpimgs, tmpidx, tmpcol, false);
		}
	}
	
	private void prerenderBackgroundHorizontalLines() {
		int width = 50;
		BufferedImage img = createBufferedImage(width, getDrawingAreaHeight());
		Graphics2D g = createBufferedImageGraphics(img);
		
		// begin draw legend and horizontal lines
        g.setColor(LINE_COLOR);
		
		g.drawLine(0, rowToYTop(0), width, rowToYTop(0));
        for (int i=0; i<=view.alphabet.size(); i++) {
			g.drawLine(0, rowToYTop(i+1), width, rowToYTop(i+1));
		}
        // end draw legend
		g.dispose();
		this.backgroundImageHorizontalLines=img;
		
	}
	
	private void prerenderBackgroundVerticalLines() {
		BufferedImage img = createBufferedImage(bundleConfig.cellWidth, getDrawingAreaHeight());
		Graphics2D g = createBufferedImageGraphics(img);

        // begin draw vertical divider lines
		g.setColor(LINE_COLOR);

        int xpos = columnToXLeft(0);
        g.drawLine(xpos, OFFSET_Y, xpos, rowToYTop(view.alphabet.size()+1));
		g.dispose();
		this.backgroundImageVerticalLines=img;
	}
	
	/**
	 * Draws the given sequence indices on a worker thread;
	 * @param img An array of images to which to write to
	 * @param sequenceIndices An array of array of int, giving the indices to draw per image
	 * @param colors One color object per image
	 * @param adjustAlpha whether to adjust the alpha
	 */
	private synchronized void drawSequencesInBackground(DiskMemImage[] img, int[][] sequenceIndices, Color[] colors, boolean adjustAlpha) {	
		if (view.alignment.getLength()==0 || sequenceIndices.length==0) return;
		if (worker==null || !worker.isRunning()) {
			worker = new RenderWorker(img, sequenceIndices, colors, adjustAlpha);
			worker.execute();
		}
    }
	
	void drawBundleSegments(Graphics2D g, int[] sequenceIndices, int[] segmentIndices, Color[] colors, boolean adjustAlpha, boolean honorVisibilityModel) {	
        for (int y:segmentIndices) {		
			for (int i=0;i<sequenceIndices.length;i++) {
				int z=sequenceIndices[i];
				if (honorVisibilityModel){
					if (!(bundleConfig.sequenceVisibilityModel.isVisible(z, y) && bundleConfig.sequenceVisibilityModel.isVisible(z, y+1))) {
						continue;
					}
				}
				Color color = colors[i % colors.length]; // recycle if necessary
				if (!adjustAlpha) {
					g.setColor(color);
				} else {
					int groupIndex = sequenceIndexToGroupIndex[z];
					g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), this.alpha[groupIndex]));
				}
				if (y<view.getAlignment().getLength()-1) {
					g.draw(curves[z][y]);
				}
				g.draw(lines[z][y]);
            }
        }
    }
	
	public int rowToYTop(int row) {
		return OFFSET_Y + row * bundleConfig.cellHeight;
	} 
	
    protected int columnToXCenter(int column) {
        int x;
        x = (columnToXLeft(column)+columnToXRight(column))/2;            
        return x;
    }
    
    protected int columnToXLeft(int column) {
        int x;
		x = column * bundleConfig.cellWidth;
        return x;
    }
    
    protected int columnToXRight(int column) {
		return columnToXLeft(column+1);
	}

    public void setDrawingAreaHeight(int height) {
        this.drawingAreaHeight = height;
    }
    
	/**
	 * @return the yPositions
	 */
	public int[][] getYPositions() {
		return yPositions;
	}

	/**
	 * @return the selectedSequenceImage
	 */
	public DiskMemImage getSelectedSequenceImage() {
		return selectedSequenceImage;
	}

	/**
	 * @return the selectionCaret
	 */
	public BufferedImage getSelectionCaret() {
		return selectionCaret;
	}

	/**
	 * @return the backgroundImageLegendHorizontalLines
	 */
	public BufferedImage getBackgroundImageHorizontalLines() {
		return backgroundImageHorizontalLines;
	}

	/**
	 * @return the backgroundImageVerticalLines
	 */
	public BufferedImage getBackgroundImageVerticalLines() {
		return backgroundImageVerticalLines;
	}

	/**
	 * @return the backgroundImageLegend
	 */
	public BufferedImage getBackgroundImageLegend() {
		return backgroundImageLegend;
	}

	/**
	 * @return the drawingAreaHeight
	 */
	public int getDrawingAreaHeight() {
		return drawingAreaHeight;
	}

	/**
	 * @return the drawingAreaWidth
	 */
	public int getDrawingAreaWidth() {
		return drawingAreaWidth;
	}
	/**
	 * @return the sequenceImages
	 */
//	public BufferedImage getSequenceImage() {
//		return this.sequenceImage;
//	}
	public DiskMemImage getSequenceImage(int groupID) {
		int groupIndex = groupIDs.entryIndex(groupID);
		return this.sequenceImage[groupIndex];
	}

	/**
	 * @return the backgroundImageColumnHeader
	 */
	public BufferedImage getBackgroundImageColumnHeader() {
		return backgroundImageColumnHeader;
	}

	/**
	 * @return the selectionMarker
	 */
	public BufferedImage getSelectionMarker() {
		return selectionMarker;
	}

	/**
	 * @return the initialised
	 */
	public boolean isInitialised() {
		return initialised;
	}

	/**
	 * @return the columnMarker
	 */
	public BufferedImage getColumnMarker() {
		return columnMarker;
	}

	/**
	 * @param columnMarker the columnMarker to set
	 */
	public void setColumnMarker(BufferedImage columnMarker) {
		this.columnMarker = columnMarker;
	}

	// event listener support
	public void addSequenceBundleRendererListener(SequenceBundleRendererListener l) {
		this.listenerList.add(SequenceBundleRendererListener.class, l);
	}

	public void removeSequenceBundleRendererListener(SequenceBundleRendererListener l) {
		this.listenerList.remove(SequenceBundleRendererListener.class, l);
	}
	
	protected void fireRenderingStarted(SequenceBundleRendererEvent event) {
		// Guaranteed to return a non-null array
		Object[] listeners = listenerList.getListenerList();
		// Process the listeners last to first, notifying
		// those that are interested in this event
		for (int i = listeners.length-2; i>=0; i-=2) {
			if (listeners[i]==SequenceBundleRendererListener.class) {
				// Lazily create the event:
				if (event == null) {
					event = new SequenceBundleRendererEvent(this);
				}
				((SequenceBundleRendererListener)listeners[i+1]).renderingStarted(event);
			}
		}
	}

	protected void fireRenderingFinished(SequenceBundleRendererEvent event) {
		// Guaranteed to return a non-null array
		Object[] listeners = listenerList.getListenerList();
		// Process the listeners last to first, notifying
		// those that are interested in this event
		for (int i = listeners.length-2; i>=0; i-=2) {
			if (listeners[i]==SequenceBundleRendererListener.class) {
				// Lazily create the event:
				if (event == null) {
					event = new SequenceBundleRendererEvent(this);
				}
				((SequenceBundleRendererListener)listeners[i+1]).renderingFinished(event);
			}
		}
	}

	protected void fireRenderingCancelled(SequenceBundleRendererEvent event) {
		// Guaranteed to return a non-null array
		Object[] listeners = listenerList.getListenerList();
		// Process the listeners last to first, notifying
		// those that are interested in this event
		for (int i = listeners.length-2; i>=0; i-=2) {
			if (listeners[i]==SequenceBundleRendererListener.class) {
				// Lazily create the event:
				if (event == null) {
					event = new SequenceBundleRendererEvent(this);
				}
				((SequenceBundleRendererListener)listeners[i+1]).renderingCancelled(event);
			}
		}
	}

	protected void fireRenderingProgressed(SequenceBundleRendererEvent event) {
		// Guaranteed to return a non-null array
		Object[] listeners = listenerList.getListenerList();
		// Process the listeners last to first, notifying
		// those that are interested in this event
		for (int i = listeners.length-2; i>=0; i-=2) {
			if (listeners[i]==SequenceBundleRendererListener.class) {
				// Lazily create the event:
				if (event == null) {
					event = new SequenceBundleRendererEvent(this);
				}
				((SequenceBundleRendererListener)listeners[i+1]).renderingProgressed(event);
			}
		}
	}
	
	private class MaxIterationsExceededException extends Exception {
		public MaxIterationsExceededException(String msg) {
			super(msg);
		}
	}
	
	private class RenderWorker extends SwingWorker<Object, Integer> {
		private long time;
		private boolean running=false;
		private final int numberOfTiles;
		private int currentTile=0;
		private final DiskMemImage[] img;
		private final int[][] sequenceIndices;
		private final Color[] colors;
		private final boolean adjustAlpha;
			
		public RenderWorker(DiskMemImage[] img, int[][] sequenceIndices, Color[] colors, boolean adjustAlpha) {
			numberOfTiles = (int)Math.ceil(((double)view.alignment.getLength())/COLUMNS_PER_TILE);
			this.img = img;
			this.sequenceIndices = sequenceIndices;
			this.colors = colors;
			this.adjustAlpha = adjustAlpha;
		}

		public boolean isRunning() {
			return running;
		}
			
		public int getNumberOfTiles() {
			return numberOfTiles;
		}
		
		@Override
		public Object doInBackground() throws Exception{
			running = true;
			SwingUtilities.invokeLater(new Runnable() {
				@Override
				public void run() {
					fireRenderingStarted(new SequenceBundleRendererEvent(this, 0, 0, numberOfTiles));
				}
			});
			
			time = System.currentTimeMillis();
			System.out.println("Worker start");
			for (int i=0;i<numberOfTiles;i++) {
				currentTile = i;
//				threadPool.submit(new Runnable() {
//					@Override
//					public void run() {
						int cellWidth = bundleConfig.cellWidth;											
						final int[] columnIndices = GeneralUtils.range(currentTile * COLUMNS_PER_TILE, Math.min((currentTile+1)*COLUMNS_PER_TILE, view.alignment.getLength()));					
						int width = COLUMNS_PER_TILE * cellWidth;
						int n = sequenceIndices.length;
						for (int k=0;k<n;k++){ // iterate over groups
							BufferedImage bimg = createBufferedImage(width, getDrawingAreaHeight());					
							Graphics2D g = createBufferedImageGraphics(bimg);
							int extentCompensation = (int)Math.round(getCellSpan() /2.0);
							int translate = - currentTile * COLUMNS_PER_TILE * cellWidth - cellWidth /2 + extentCompensation;
							g.translate(translate, 0);								
							
							// add the dpi correcton as the first step in the transform
							AffineTransform t = g.getTransform();
							int dpiCompensation = (int) Math.round(bundleConfig.dpi / SequenceBundleConfig.DEFAULT_DPI)-1;
							AffineTransform newt = AffineTransform.getTranslateInstance(dpiCompensation, 0);
							newt.concatenate(t);
							g.setTransform(newt);
							
							// then draw
							drawBundleSegments(g, sequenceIndices[k], columnIndices, new Color[] {colors[k]}, adjustAlpha, true);
							g.dispose();
							
							// tile debug
							g = bimg.createGraphics();
							g.setColor(Color.RED);
							g.setStroke(new BasicStroke(1.0f));
//							g.drawLine(0, 0, 0, getDrawingAreaHeight());
//							g.drawRect(0, 0, (width-1) * (int)(dpi / DEFAULT_DPI), (getDrawingAreaHeight()-1) * (int)(dpi / DEFAULT_DPI));
							g.dispose();
							
							int scaledTranslation = (int) Math.round(translate * bundleConfig.dpi / SequenceBundleConfig.DEFAULT_DPI);
							Raster data = bimg.getData().createTranslatedChild(-scaledTranslation, 0);
							img[k].setData(data);
						}
						publish(currentTile);
//					}
//				});
			}
			return null;
		}

		@Override
		protected void process(List<Integer> chunks) {
			if (!chunks.isEmpty()){
				fireRenderingProgressed(new SequenceBundleRendererEvent(this, 0, this.currentTile, this.numberOfTiles));
			}
		}

		@Override
		protected void done() {
			boolean cancelled = false;
			try{
				get();
			} catch (InterruptedException | ExecutionException ex){
				ex.printStackTrace();
			} catch (CancellationException ex) {
				cancelled = true;
			}
			time = System.currentTimeMillis()-time;
			if (!cancelled) {
				System.out.println("Worker end. Rendering time: " + new DecimalFormat("##.####").format(time/1000.0));
				fireRenderingFinished(new SequenceBundleRendererEvent(this, 0, this.currentTile, this.numberOfTiles));				
			} else {
				System.out.println("Worker cancelled.");
				fireRenderingCancelled(new SequenceBundleRendererEvent(this, 0, this.currentTile, this.numberOfTiles));				
			}
			running = false;
		}
	};
}
