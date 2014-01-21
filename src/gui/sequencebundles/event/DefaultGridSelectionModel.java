/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.sequencebundles.event;

import java.util.Collection;
import java.util.Iterator;
import java.util.TreeSet;
import javax.swing.DefaultListSelectionModel;
import javax.swing.event.EventListenerList;

/**
 *
 * @author rfs
 */
public class DefaultGridSelectionModel implements GridSelectionModel{
	private final EventListenerList listenerList = new EventListenerList();	
	private boolean valueIsAdjusting=false;
	private final DefaultListSelectionModelDelegate rowModel = new DefaultListSelectionModelDelegate(GridSelectionEvent.Type.ROW);
	private final DefaultListSelectionModelDelegate colModel = new DefaultListSelectionModelDelegate(GridSelectionEvent.Type.COLUMN);
	private final Collection<GridPoint> cellModel = new TreeSet<GridPoint>();
	
	public DefaultGridSelectionModel() {
		
	}

	@Override
	public boolean isSelectionEmpty() {
		return rowModel.isSelectionEmpty() && colModel.isSelectionEmpty() && cellModel.isEmpty();
	}

	@Override
	public void clearSelection() {
		if (rowModel.isSelectionEmpty() && colModel.isSelectionEmpty() && cellModel.isEmpty()) {
			return;
		}
		
		GridPoint firstPoint=null;
		GridPoint lastPoint=null;
		int i=0;
		for (GridPoint p:cellModel){
			if (i==0){
				firstPoint = p;
			}
			lastPoint = p;
			i++;
		}
		rowModel.clearSelection();
		colModel.clearSelection();
		cellModel.clear();
		fireValueChanged(new GridSelectionEvent(this, GridSelectionEvent.Type.CELL, firstPoint, lastPoint, false));
	}
	
	@Override
	public void addSelectionArea(int rowFrom, int colFrom, int rowTo, int colTo) {
		GridPoint firstPoint = new GridPoint(colFrom, rowFrom);
		GridPoint lastPoint = new GridPoint(colTo, rowTo);
		for (int i=rowFrom;i<=rowTo;i++) {
			for (int j=colFrom;j<=colTo;j++) {
				GridPoint p = new GridPoint(j,i);
				if (cellModel.add(p)) {
					fireValueChanged(new GridSelectionEvent(this, GridSelectionEvent.Type.CELL, p,p, true));
				}
			}
		}
		fireValueChanged(new GridSelectionEvent(this, GridSelectionEvent.Type.CELL, firstPoint, lastPoint, false));
	}

	@Override
	public void addSelectionArea(GridPoint from, GridPoint to) {
		addSelectionArea(from.y, from.x, to.y, to.x);
	}

	@Override
	public void addRowSelectionInterval(int from, int to) {
		rowModel.addSelectionInterval(from, to);
	}

	@Override
	public void addColSelectionInterval(int from, int to) {
		colModel.addSelectionInterval(from, to);
	}

	@Override
	public boolean isSelectedCell(GridPoint p) {
		return cellModel.contains(p);
	}
	
	@Override
	public boolean isSelectedCell(int row, int col) {
		return cellModel.contains(new GridPoint(col, row));
	}

	@Override
	public boolean isSelectedRow(int row) {
		return rowModel.isSelectedIndex(row);
	}

	@Override
	public boolean isSelectedCol(int col) {
		return colModel.isSelectedIndex(col);
	}

	@Override
	public void removeSelectionArea(int rowFrom, int colFrom, int rowTo, int colTo) {
		GridPoint firstPoint = new GridPoint(colFrom, rowFrom);
		GridPoint lastPoint = new GridPoint(colTo,rowTo);
		
		for (int i=rowFrom;i<=rowTo;i++) {
			for (int j=colFrom;j<=colTo;j++) {
				GridPoint p = new GridPoint(j,i);
				if (cellModel.remove(new GridPoint(j,i))) {
					fireValueChanged(new GridSelectionEvent(this, GridSelectionEvent.Type.CELL, p, p, true));
				}
			}
		}
		fireValueChanged(new GridSelectionEvent(this, GridSelectionEvent.Type.CELL, firstPoint, lastPoint, false));
	}

	@Override
	public void removeSelectionArea(GridPoint from, GridPoint to) {
		removeSelectionArea(from.y, from.x, to.y, to.x);
	}

	@Override
	public void removeRowSelectionInterval(int from, int to) {
		rowModel.removeIndexInterval(from, to);
	}

	@Override
	public void removeColSelectionInterval(int from, int to) {
		colModel.removeSelectionInterval(from, to);
	}
	
	@Override
	public boolean getValueIsAdjusting() {
		return this.valueIsAdjusting;
	}

	@Override
	public void setValueIsAdjusting(boolean isAdjusting) {
        if (isAdjusting != this.valueIsAdjusting) {
			GridPoint firstPoint=null;
			GridPoint lastPoint=null;
			int i=0;
			for (GridPoint p:cellModel){
				if (i==0){
					firstPoint = p;
				}
				lastPoint = p;
				i++;
			}
			
            this.valueIsAdjusting = isAdjusting;
            this.fireValueChanged(new GridSelectionEvent(this, GridSelectionEvent.Type.GLOBAL, firstPoint, lastPoint, isAdjusting));
        }
	}

	@Override
	public Iterable<GridPoint> cellSelectionIterator() {
		return cellModel;
	}

	@Override
	public void addGridSelectionListener(GridSelectionListener listener) {
		listenerList.add(GridSelectionListener.class, listener);
		rowModel.addGridSelectionListener(listener);
		colModel.addGridSelectionListener(listener);
	}

	@Override
	public void removeGridSelectionListener(GridSelectionListener listener) {
		listenerList.remove(GridSelectionListener.class, listener);
		rowModel.removeGridSelectionListener(listener);
		colModel.removeGridSelectionListener(listener);
	}


	private void fireValueChanged(GridSelectionEvent evt) {
		// don't fire events if we are adjusting and another comes along
		if (this.valueIsAdjusting && !evt.getValueIsAdjusting()) {
			return;
		}
		
		Object[] listeners = listenerList.getListenerList();
		for (int i = 0; i < listeners.length; i = i+2) {
			if (listeners[i] == GridSelectionListener.class) {
				((GridSelectionListener) listeners[i+1]).valueChanged(evt);
			}
		}
	}	

	private class DefaultListSelectionModelDelegate extends DefaultListSelectionModel {
		private GridSelectionEvent.Type type;
		public DefaultListSelectionModelDelegate(GridSelectionEvent.Type type) {
			super();
			this.type = type;
		}

		@Override
		public boolean getValueIsAdjusting() {
			return valueIsAdjusting;
		}

		@Override
		protected void fireValueChanged(int firstIndex, int lastIndex, boolean isAdjusting) {
			Object[] listeners = listenerList.getListenerList();
			GridSelectionEvent e = null;

			for (int i = listeners.length - 2; i >= 0; i -= 2) {
				if (listeners[i] == GridSelectionListener.class) {
					if (e == null) {
						e = new GridSelectionEvent(this, type, firstIndex, lastIndex, isAdjusting);
					}
					((GridSelectionListener)listeners[i+1]).valueChanged(e);
				}
			}
		}

		public void addGridSelectionListener(GridSelectionListener l) {
			listenerList.add(GridSelectionListener.class, l);
		}
		
		public void removeGridSelectionListener(GridSelectionListener l) {
			listenerList.remove(GridSelectionListener.class, l);
		}
		
		

	}
}
