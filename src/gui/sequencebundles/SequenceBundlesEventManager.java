/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.sequencebundles;

import com.general.utils.GUIutils;
import com.general.utils.GeneralUtils;
import de.biozentrum.bioinformatik.alignment.events.AlignmentSelectionEvent;
import de.biozentrum.bioinformatik.alignment.events.AlignmentSelectionListener;
import gui.sequencebundles.event.GridPoint;
import gui.sequencebundles.event.GridSelectionEvent;
import gui.sequencebundles.event.GridSelectionListener;
import gui.sequencebundles.event.SequenceBundlesMouseEvent;
import gui.sequencebundles.event.SequenceBundlesMouseListener;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

/**
 *
 * @author rfs
 */
public class SequenceBundlesEventManager {
	private final SequenceBundlesPanel view;
	private boolean noAlignmentSelectionEvents;
	protected GridSelectionListener gridSelectionListener;
	protected SequenceBundlesMouseListener mouseEventListener;
	protected ListSelectionListener sequenceSelectionListener;
	protected AlignmentSelectionListener alignmentSelectionListener;
	
	public SequenceBundlesEventManager(SequenceBundlesPanel view) {
		this.view = view;
		this.gridSelectionListener = new GridSelectionManager();
		this.mouseEventListener = new MouseEventManager();
		this.sequenceSelectionListener = new SequenceSelectionManager();
		this.alignmentSelectionListener = new AlignmentSelectionManager();
	}

	protected void disableAlignmentSelectionEvents() {
		this.noAlignmentSelectionEvents=true;
	}
	
	protected void enableAlignmentSelectionEvents() {
		this.noAlignmentSelectionEvents=false;
	}
	
	int[] gridPointToSequenceIndices(GridPoint p){
		if (!p.isWithinGridPoint()) return new int[0];
		
		boolean[] matches = new boolean[view.alignment.getSequenceCount()];
		
		char[] col = view.alignment.getColumn(p.x);		
		char testChar;
		if (p.y==view.alphabet.size()) { // gap char
			testChar=view.gapChar;
		} else {
			testChar=view.alphabet.characterAt(p.y);
		}

		for (int i=0;i<col.length;i++) {
			// translate row index into actual char, this needs to be redone at some point
			if (col[i]==testChar) {
				matches[i]=true;
			}
		}
		return GeneralUtils.whichTrue(matches);
	}
	
	/**
	 * Translates an alignment position into a GridPoint in the sequence bundle
	 * 
	 * @param p The point in the alignment (y=sequence, x=column)
	 * @return 
	 */
	private GridPoint alignmentPointToSBGridPoint(Point p){
		int	sequenceIndex = p.y;
		int column = p.x;
		char letter = view.alignment.characterAt(sequenceIndex, column);
		int alphabetIndex;
		if (letter == view.gapChar) {
			alphabetIndex = view.alphabet.size();
		} else {
			alphabetIndex = view.alphabet.indexOf(letter);
		}
		return new GridPoint(column, alphabetIndex);
	}
	
	
	// SB MOUSE EVENT LISTENER
	private class MouseEventManager implements SequenceBundlesMouseListener {
		// deal with mouse events, translate them to selection events
		@Override
		public void sequenceBundleGridClicked(SequenceBundlesMouseEvent e) {
			if (view.isSelectionEnabled) {
				updateGridSelection(e);
				updateSequenceSelection(e.getGridPoint());
				updateAlignmentSelection(e.getGridPoint());
				view.updateSelectionLayer();
			}
		}

		/**
		* Updates the grid selection at the point given by the SequencesBundles
		 * MouseEvent. Basically just flips between selected/unselected. Also clears
		 * all selections if the click was off grid.
		 * 
		 * @param e The SequenceBundlesMouseEvent generated from SequenceBundlesView
		 */
		private void updateGridSelection(SequenceBundlesMouseEvent e) {
			GridPoint p = e.getGridPoint();
			if (!p.isWithinGridPoint()){
				view.clearSelection();
			} else {
				boolean remove;

				// first update our own grid selection models
				if (!(e.isControlDown() || e.isShiftDown())) {
					view.clearSelection();
					remove=false;
				} else {
					if (view.gridSelectionModel.isSelectedCell(p)) {
						remove=true;
					} else {
						remove=false;
					}
				}

				if (remove) {
					view.gridSelectionModel.removeSelectionArea(p, p);
				} else {
					view.gridSelectionModel.addSelectionArea(p, p);
				}
			}
		}

		/**
		 * Updates the SequenceSelectionModel to reflect the click on 
		 * GridPoint p. All sequences that contain the character corresponding
		 * to the row that was clicked at the position that was clicked will
		 * be selected. 
		 * 
		 * @param p The GridPoint that was clicked.
		 */
		private void updateSequenceSelection(GridPoint p) {
			if (!p.isWithinGridPoint()) return;
			
			view.sequenceSelectionModel.setValueIsAdjusting(true);		
			boolean remove = !view.gridSelectionModel.isSelectedCell(p);
			int[] seqIdx = gridPointToSequenceIndices(p);
			for (int i=0;i<seqIdx.length;i++) {
				if (remove) {
					view.sequenceSelectionModel.removeSelectionInterval(seqIdx[i], seqIdx[i]);
				} else {
					view.sequenceSelectionModel.addSelectionInterval(seqIdx[i], seqIdx[i]);
				}
			}
			view.sequenceSelectionModel.setValueIsAdjusting(false);		
		}

		/**
		 * Updates the AlignmentSelection to reflect the Bundles GridPoint that was clicked.
		 * All characters that match the clicked Cell are selected in the clicked column.
		 * 
		 * @param p The GridPoint that was clicked
		 */
		private void updateAlignmentSelection(GridPoint p){
			if (!p.isWithinGridPoint()) return;
			
			noAlignmentSelectionEvents = true;
			boolean remove = !view.gridSelectionModel.isSelectedCell(p);
			int[] seqIdx = gridPointToSequenceIndices(p);
			for (int i=0;i<seqIdx.length;i++) {
				if (remove) {
					if (view.alignmentSelectionModel!=null) {
						view.alignmentSelectionModel.deselect(seqIdx[i], p.x);
					}
				} else {
					if (view.alignmentSelectionModel!=null) {
						view.alignmentSelectionModel.select(seqIdx[i], p.x, false);
					}
				}
			}
			noAlignmentSelectionEvents=false;
		}
		
		@Override
		public void sequenceBundleGridCellEntered(SequenceBundlesMouseEvent e) {
			view.currentMouseGridPoint = e.getGridPoint();
			view.composeAndShowImages();
			//System.out.println("Entered x="+e.getGridPoint().x + ", y="+e.getGridPoint().y);
		}

		@Override
		public void sequenceBundleGridCellLeft(SequenceBundlesMouseEvent e) {
			view.currentMouseGridPoint=GridPoint.invalidGridPoint();
			view.composeAndShowImages();
			//System.out.println("Left x="+e.getGridPoint().x + ", y="+e.getGridPoint().y);
		}
		// end mouse events
	}
	
	// ALIGNMENT SELECTION LISTENER
	private class AlignmentSelectionManager implements AlignmentSelectionListener {
		@Override
		public void selectionChanged(AlignmentSelectionEvent e) {
		}

		/** Updates the GridSelectionModel to reflect the changes in the AlignmentSelectionModel.
		 * 
		 * @param sel The rectangle in which the AlignmentSelectionModel changed
		 */
		private void updateGridSelection(Rectangle sel) {
			if (sel==null) {
				sel = new Rectangle(0, 0, view.alignment.length(), view.alignment.rows());
			}			
			view.gridSelectionModel.setValueIsAdjusting(true);
			for (int i=sel.y;i<sel.y+sel.height;i++){
				for (int j=sel.x;j<sel.x+sel.width;j++) {
					GridPoint gridPoint = alignmentPointToSBGridPoint(new Point(j,i));
					int index = gridPoint.y;
					if (view.alignmentSelectionModel.isSelected(i, j, false)) {
						view.gridSelectionModel.addSelectionArea(index, j, index, j);
					} else {
						view.gridSelectionModel.removeSelectionArea(index, j, index, j);
					}
				}
			}
			view.gridSelectionModel.setValueIsAdjusting(false);
		}

		@Override
		public void selectionWillBegin() {
			view.gridSelectionModel.setValueIsAdjusting(true);
		}

		@Override
		public void selectionDidEnd() {
			if (noAlignmentSelectionEvents) { // avoid looping of events
				return;
			}
			//updateSelf(null);
			updateGridSelection(null);
//			updateSequenceSelection(null);
			view.updateSelectionLayer();
			
			view.gridSelectionModel.setValueIsAdjusting(false);
		}

		private void updateSequenceSelection(Rectangle sel) {
			if (sel==null) {
				sel = new Rectangle(0, 0, view.alignment.length(), view.alignment.rows());
			}
			view.sequenceSelectionModel.setValueIsAdjusting(true);
			for (int i=sel.y;i<sel.y+sel.height;i++){
				boolean seqSelected = false;
				for (int j=sel.x;j<sel.x+sel.width;j++) {
					if (view.alignmentSelectionModel.isSelected(i, j, false)) {
						seqSelected = true;
					}
				}
				if (seqSelected){
					view.sequenceSelectionModel.addSelectionInterval(i, i);
				} else {
					view.sequenceSelectionModel.removeSelectionInterval(i, i);
				}
			}
			view.sequenceSelectionModel.setValueIsAdjusting(false);
		}

	}
	// SEQUENCE SELECTION LISTENER
	private class SequenceSelectionManager implements ListSelectionListener {
			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (!e.getValueIsAdjusting()) {
					int[] selected = GUIutils.getSelectedIndices(view.sequenceSelectionModel);
					view.drawSelectedBundles(selected);
				}
			}
		
	}
	// GRID SELECTION LISTENER
	private class GridSelectionManager implements GridSelectionListener {
		@Override
		public void valueChanged(GridSelectionEvent e) {
			if (!e.getValueIsAdjusting()) {
				//System.out.println("Grid selection changed [not adjusting]: " + (e.getFirstPoint()==null?"null":e.getFirstPoint().toString()) + " to " + (e.getLastPoint()==null?"null":e.getLastPoint().toString()));
			} else {
				//System.out.println("Grid selection changed [adjusting]");					
			}
		}
		
		
		
	}
}
