/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.sequencebundles;

import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import de.biozentrum.bioinformatik.alignment.selection.AlignmentSelectionModel;
import java.awt.BorderLayout;
import java.awt.Color;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.ListSelectionModel;
import com.general.gui.layers.WaitLayerUI;
import de.biozentrum.bioinformatik.sequence.Sequence;
import de.biozentrum.bioinformatik.sequence.SequenceAlphabet;
import java.awt.AWTEvent;
import java.util.Map;

/**
 *
 * @author rfs
 */
public class SequenceBundlesPanel extends JPanel {
	private final JSequenceBundle sequenceBundle;
	private SequenceBundlesRenderer renderer=null;
	private final JScrollPane scrBundles;
	private final WaitLayerUI<JSplitPane> waitLayerUI = new WaitLayerUI<>(AWTEvent.MOUSE_EVENT_MASK | AWTEvent.MOUSE_MOTION_EVENT_MASK);
	
	
	public SequenceBundlesPanel(char gapChar, int cellWidth){
		this(null, null, gapChar, cellWidth);
	}
	
    public SequenceBundlesPanel(MultipleAlignment alignment, Map<Sequence,Integer> sequenceGroups, char gapChar, int cellWidth) {
		sequenceBundle = new JSequenceBundle(alignment, sequenceGroups, gapChar, cellWidth);
		this.scrBundles= new JScrollPane(sequenceBundle);
        init();
    }
	
    private void init() {
		this.setBackground(Color.WHITE);
		this.scrBundles.setBackground(Color.WHITE);
		this.scrBundles.getViewport().setBackground(Color.WHITE);
        this.scrBundles.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		this.scrBundles.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
		this.scrBundles.setBorder(null);
		this.setLayout(new BorderLayout());
		this.add(scrBundles, BorderLayout.CENTER);
	}

//	void drawSelectedBundles(int[] selection) {
//		if (renderer!=null) { // before we can select anything we need to have drawn something
//			SelectionLayerRenderWorker renderWorker = new SelectionLayerRenderWorker(selection);
//			renderWorker.execute();
//		}
//	}
	
//	void composeAndShowImages() {
//		// draw main bundles image
//		BufferedImage img = new BufferedImage(renderer.getDrawingAreaWidth(), renderer.getDrawingAreaHeight(), BufferedImage.TYPE_INT_ARGB);
//		Graphics2D g = img.createGraphics();
//		fillToRight(g, renderer.getBackgroundImageHorizontalLines(),0);
//		fillToRight(g, renderer.getBackgroundImageVerticalLines(), 0);		
//		g.drawImage(renderer.getBackgroundImageColumnHeader(), 0,0, null);
//		g.drawImage(renderer.getSequenceImage(),0,0,null);
//		g.drawImage(renderer.getSelectedSequenceImage(),0,0,null);
//		g.drawImage(renderer.getSelectionMarkerLayer(),0,0,null);
//		if (currentMouseGridPoint.isWithinGridPoint()) {
//			int x = renderer.columnToXLeft(currentMouseGridPoint.x);
//			int y = renderer.rowToYTop(currentMouseGridPoint.y);
//			g.drawImage(renderer.getSelectionCaret(), x , y, null);
//		}
//		g.dispose();
//		
//		this.lblImageBundles.setHorizontalAlignment(SwingConstants.LEFT);
//		this.lblImageBundles.setVerticalAlignment(SwingConstants.TOP); // important for computing coordinates
//		this.lblImageBundles.setText("");
//		this.lblImageBundles.setIcon(new ImageIcon(img));
//
//		// draw legend image
//		BufferedImage img2 = new BufferedImage(renderer.getDrawingAreaWidth(), renderer.getDrawingAreaHeight(), BufferedImage.TYPE_INT_ARGB);
//		Graphics2D g2 = img2.createGraphics();
//		fillToRight(g2, renderer.getBackgroundImageHorizontalLines(), renderer.OFFSET_X);
//		g2.drawImage(renderer.getBackgroundImageLegend(), 0,0,null);
//		g2.dispose();
//		
//		this.lblImageLegend.setHorizontalAlignment(SwingConstants.LEFT);
//		this.lblImageLegend.setVerticalAlignment(SwingConstants.TOP); // important for computing coordinates
//		this.lblImageLegend.setText("");
//		this.lblImageLegend.setIcon(new ImageIcon(img2));
//		
//		//System.out.println("compose");
//	}
	
	public void clearSelection() {
		sequenceBundle.clearSelection();
	}


	/**
	 * @return the sequenceSelectionModel
	 */
	public ListSelectionModel getSequenceSelectionModel() {
		return sequenceBundle.sequenceSelectionModel;
	}

	/**
	 * @param sequenceSelectionModel the sequenceSelectionModel to set
	 */
	public void setSequenceSelectionModel(ListSelectionModel lsm) {
		sequenceBundle.setSequenceSelectionModel(lsm);
	}

	/**
	 * @return the scrBundles
	 */
	public JScrollPane getBundlesScrollPane() {
		return scrBundles;
	}

	/**
	 * @param alignment the alignment to set
	 */
	public void setAlignment(MultipleAlignment alignment) {
		sequenceBundle.setAlignment(alignment);
	}

	/**
	 * @return the alignmentSelectionModel
	 */
	public AlignmentSelectionModel getAlignmentSelectionModel() {
		return sequenceBundle.alignmentSelectionModel;
	}

	/**
	 * @param alignmentSelectionModel the alignmentSelectionModel to set
	 */
	public void setAlignmentSelectionModel(AlignmentSelectionModel asm) {
		sequenceBundle.setAlignmentSelectionModel(asm);
	}

	/**
	 * @return the alphabet
	 */
	public SequenceAlphabet getAlphabet() {
		return sequenceBundle.alphabet;
	}

	/**
	 * @param sequenceGroups the sequenceGroups to set
	 */
	public void setSequenceGroups(Map<Sequence, Integer> sequenceGroups) {
		sequenceBundle.setSequenceGroups(sequenceGroups);
	}

	public void setBundlesIndent(int indent) {
		sequenceBundle.setBundleIndent(indent);
	}
//	// Threaded helper classes for rendering
//	private class BaseLayerRenderWorker extends SwingWorker {
//		@Override
//		protected Object doInBackground() throws Exception {
//			renderer.renderBackground();
//			renderer.renderAllSequences();
//			return null;
//		}
//    
//		@Override
//		public void done() {
//			try {
//				get();
//			} catch (Exception ex) {
//				ex.printStackTrace();
//			}
//			composeAndShowImages();
//			waitLayerUI.stop();			
//		}
//
//	};
//	
//	private class SelectionLayerRenderWorker extends SwingWorker {
//		int[] selectedIndices;
//		public SelectionLayerRenderWorker(int[] selectedIndices) {
//			this.selectedIndices = selectedIndices;
//		}
//
//		@Override
//		protected Object doInBackground() throws Exception {
//			renderer.renderSelectedSequences(selectedIndices);
//			return null;
//		}
//		
//		@Override
//		protected void done() {
//			composeAndShowImages();
//		}	
//	}
//	
//	private class SequenceBundlesImageViewer extends JLabel {
//		SBToolTipPanel tt=SBToolTipFactory.createEmptyPanel();
//		
//		@Override
//		public JToolTip createToolTip() {
//			if (lastMouseGridPoint!=currentMouseGridPoint) { // cell changed
//				if (currentMouseGridPoint.isColHeader()) {
//					tt = ttColHeader;
//				} 
//				if (currentMouseGridPoint.isWithinGridPoint()){
//					tt = ttGridCell;
//				} 
//			}
//			tt.updateView();
//			JCustomTooltip ctt = new JCustomTooltip(this, tt, false);
//			ctt.setOpaque(false);
//			return ctt;
//		}
//		
//		@Override
//		public Point getToolTipLocation(MouseEvent event) {
//			Point p = event.getPoint();
//			p.translate(10, 10);
//			return p;
//		}
//
//		@Override
//		public String getToolTipText(MouseEvent event) {
//			if (!currentMouseGridPoint.isValidGridPoint() || currentMouseGridPoint.isRowHeader()) return null;
//			return ""; // important otherwise createToolTip doesn't get called
//		}	
//	} 
//
//	private class SequenceTransferHandler extends TransferHandler {
//		int seqCount=0;
//		
//		@Override
//		public int getSourceActions(JComponent c) {
//			return COPY;
//		}
//
//		@Override
//		public Transferable createTransferable(JComponent c) {
//			int[] selectedIndices = eventManager.gridPointToSequenceIndices(currentMouseGridPoint);
//			seqCount=selectedIndices.length;
//			Sequence[] selectedSequences = new Sequence[selectedIndices.length];
//			for (int i=0;i<selectedIndices.length;i++){
//				selectedSequences[i]=alignment.getSequence(selectedIndices[i]);
//			}
//			return new TransferableSequences(selectedSequences);
//		}
//
//		@Override
//		public void exportDone(JComponent c, Transferable t, int action) {
//			seqCount=0;
//		}
//
//		@Override
//		public Image getDragImage() {
//			return AlvisResources.createDnDIcon(seqCount);
//		}
//		
//		
//	}
	
}
