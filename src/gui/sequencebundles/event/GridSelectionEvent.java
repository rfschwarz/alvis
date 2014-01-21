/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.sequencebundles.event;

import java.util.EventObject;
import javax.swing.event.ListSelectionEvent;

/**
 *
 * @author rfs
 */
public class GridSelectionEvent extends ListSelectionEvent {
	public static enum Type {ROW, COLUMN, CELL};
	
	Type type;
	
	public GridSelectionEvent(Object source, Type type, int firstIndex, int lastIndex, boolean isAdjusting) {
		super(source, firstIndex, lastIndex, isAdjusting);
		this.type=type;
	}
	public GridSelectionEvent(Object source, Type type, boolean isAdjusting) {
		super(source,-1, -1, isAdjusting);
		this.type = type;
	}
	
	public Type getType(){
		return type;
	}
}
