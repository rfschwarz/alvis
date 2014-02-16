package org.phylowidget.ui;

import org.andrewberman.ui.UIEvent;
import org.andrewberman.ui.ifaces.UIListener;
import org.andrewberman.ui.unsorted.JSCaller;
import org.phylowidget.PWContext;
import org.phylowidget.PWPlatform;
import org.phylowidget.PhyloTree;
import org.phylowidget.alvis.PhyloWidgetWrapper;
import org.phylowidget.render.NodeRange;
import org.phylowidget.tree.PhyloNode;
import processing.core.PApplet;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

public class PhyloAlvisSelector extends PhyloContextMenu implements UIListener
{
	public PhyloAlvisSelector(PApplet p)
	{
		super(p);
		addListener(this);
	}

	public void open(NodeRange r)
	{
        super.open(r);

        PWContext context = PWPlatform.getInstance().getThisAppContext();
        PhyloWidgetWrapper pw = (PhyloWidgetWrapper) context.getPW();

        if (r.node == null) {
            curNodeRange = null;
            pw.setSelectedNode(null);
        } else {
            PhyloNode selected = curNodeRange.node;
            pw.setSelectedNode(selected);
        }

        close();
	}

	public void uiEvent(UIEvent e)
	{

	}

    public void open(NodeRange r, boolean shifted) {
        super.open(r);

        PWContext context = PWPlatform.getInstance().getThisAppContext();
        PhyloWidgetWrapper pw = (PhyloWidgetWrapper) context.getPW();

        if (r.node == null) {
            curNodeRange = null;
            pw.setSelectedNode(null, true);
        } else {
            PhyloNode selected = curNodeRange.node;
            pw.setSelectedNode(selected, true);
        }

        close();
    }
}
