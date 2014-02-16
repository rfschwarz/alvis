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

	String delimiter = ";";
	String callback = "alert";
	String highlightColor = "blue";
	boolean highlight = true;
	JSCaller jsCaller;

	public PhyloAlvisSelector(PApplet p)
	{
		super(p);
		addListener(this);

		jsCaller = new JSCaller(p);
	}

	public void setHighlightColor(String s)
	{
		this.highlightColor = s;
	}
	
	public void setHighlight(boolean b)
	{
		this.highlight = b;
	}
	
	public void setDelimiter(String s)
	{
		this.delimiter = s;
	}

	public void setCallback(String s)
	{
		this.callback = s;
	}

	public void open(NodeRange r)
	{
        super.open(r);

        PWContext context = PWPlatform.getInstance().getThisAppContext();

        PhyloTree t = (PhyloTree) context.trees().getTree();

        if (r.node == null) {
            curNodeRange = null;
            // Restore the original color for internal nodes
            for (PhyloNode n2 : t.getAllNodes()) {
//            if (!t.isLeaf(n2)) {
                n2.setAnnotation("ncol", null);
                n2.setAnnotation("bcol", null);
                //          }
            }
            // Restore color for external nodes
            for (PhyloNode n2 : t.getAllLeaves())
            {
                n2.setAnnotation("ncol", n2.getAnnotation("ncolsave"));
                n2.setAnnotation("lcol", n2.getAnnotation("ncolsave"));
            }


            ((PhyloWidgetWrapper) context.getPW()).setSelectedNodes(null);

            close();

            return;
        }

        PhyloNode n = curNodeRange.node;

        List<PhyloNode> leavesPN = n.getTree().getAllLeaves(n);
        List<String> leaves = new ArrayList<>();
        for (PhyloNode pn : leavesPN) leaves.add(pn.getLabel());

        ((PhyloWidgetWrapper) context.getPW()).setSelectedNodes(leaves);

        t = n.getTree();

        List<PhyloNode> nodes = t.getAllNodes(t.getRoot());

        // Restore the original color for internal nodes
        for (PhyloNode n2 : t.getAllNodes()) {
//            if (!t.isLeaf(n2)) {
            n2.setAnnotation("ncol", null);
            n2.setAnnotation("bcol", null);
            //          }
        }

        // Restore color for external nodes
        for (PhyloNode n2 : t.getAllLeaves())
        {
            n2.setAnnotation("ncol", n2.getAnnotation("ncolsave"));
            n2.setAnnotation("lcol", n2.getAnnotation("ncolsave"));
        }

        PhyloWidgetWrapper ref = (PhyloWidgetWrapper) this.context.p();
        String hlColor = ref.getHighlightColorRGB();

        // Set the color for the whole tree.
        nodes = t.getAllNodes(n);
        for (PhyloNode n2 : nodes)
        {
            if (n2 != n)
            {
                n2.setAnnotation("bcol", hlColor);
            }
            n2.setAnnotation("ncol", hlColor);
        }

        close();
	}

	public void uiEvent(UIEvent e)
	{

	}

	public static String join(String delimiter, String... array)
	{
		StringBuffer buffer = new StringBuffer();
		int len = array.length;
		for (int i = 0; i < len; i++)
		{
			buffer.append(array[i]);
			if (i < len - 1)
				buffer.append(delimiter);
		}
		return buffer.toString();
	}

	public static String join(String delimiter, Collection s)
	{
		StringBuffer buffer = new StringBuffer();
		Iterator iter = s.iterator();
		while (iter.hasNext())
		{
			buffer.append(iter.next().toString());
			if (iter.hasNext())
			{
				buffer.append(delimiter);
			}
		}
		return buffer.toString();
	}

}
