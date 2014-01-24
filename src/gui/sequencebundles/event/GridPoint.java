/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.sequencebundles.event;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author rfs
 */
public class GridPoint extends Point implements Comparable{
	public static final int HEADER=-1;
	private static final GridPoint INVALID_POINT = new GridPoint(-5,-5);
	
	public static GridPoint invalidGridPoint() {
		return new GridPoint(INVALID_POINT);
	}
	
	public GridPoint(){
		super();
	}
	
	public GridPoint(Point p) {
		super(p);
	}
	
	public GridPoint(int x, int y) {
		super(x,y);
	}
	
	public boolean isValidGridPoint() {
		return (isWithinGridPoint() || isRowHeader() || isColHeader() || isHeader());
	}
	
	public boolean isWithinGridPoint() {
		return (x>=0 && y>=0);
	}
	
	public boolean isRowHeader() {
		return (x==HEADER && y>=0);
	}
	
	public boolean isColHeader() {
		return (y==HEADER && x>=0);
	}
	
	public boolean isHeader() {
		return (x==HEADER && y==HEADER);
	}

	@Override
	public boolean equals(Object obj) {
		if (obj instanceof GridPoint) {
			GridPoint other = (GridPoint) obj;
			return (this.x==other.x && this.y == other.y);
		}
		return super.equals(obj); //To change body of generated methods, choose Tools | Templates.
	}

	@Override
	public int hashCode() {
		return super.hashCode();
	}
	
	public static List<GridPoint> gridPointRaster(int rowFrom, int colFrom, int rowTo, int colTo) {
		List<GridPoint> retval = new ArrayList<>((rowTo-rowFrom+1) * (colTo-colFrom+1));
		for (int i=rowFrom;i<=rowTo;i++) {
			for (int j = colFrom;j<=colTo; j++) {
				retval.add(new GridPoint(i,j));
			}
		}
		return retval;
	}

	public static List<GridPoint> gridPointRaster(GridPoint from, GridPoint to) {
		if (from==null || to==null) {
			return new ArrayList<>();
		}
		GridPoint topLeft = new GridPoint(Math.min(from.x, to.x), Math.min(from.y, to.y));
		GridPoint bottomRight = new GridPoint(Math.max(from.x, to.x), Math.max(from.y, to.y));
		
		int size = (bottomRight.y-topLeft.y+1) * (bottomRight.x-topLeft.x+1);
		List<GridPoint> retval = new ArrayList<>(size);
		for (int i=topLeft.y;i<=bottomRight.y;i++) {
			for (int j = topLeft.x;j<=bottomRight.x; j++) {
				retval.add(new GridPoint(j,i));
			}
		}
		return retval;
	}

	@Override
	public int compareTo(Object o) {
		// x before y
		int retval;
		GridPoint other = (GridPoint)o;
		if (this.x < other.x){
			retval = -1;
		} else if (this.x> other.x){
			retval = 1;
		} else {
			if (this.y < other.y){
				retval = -1;
			} else if (this.y > other.y){
				retval = 1;
			} else {
				retval =0;
			}
		}
		return retval;
	}
}
