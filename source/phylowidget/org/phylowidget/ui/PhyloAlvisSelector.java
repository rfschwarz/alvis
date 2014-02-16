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

        PhyloTree t = (PhyloTree) context.trees().getTree();

        if (r.node == null) {
            curNodeRange = null;
            // Restore the original color for internal nodes
            for (PhyloNode n2 : t.getAllNodes()) {
//            if (!t.isLeaf(n2)) {
                n2.setAnnotation("ncol", null);
                n2.setAnnotation("bcol", null);
                n2.setAnnotation("selec", null);
                //          }
            }
            // Restore color for external nodes
            for (PhyloNode n2 : t.getAllLeaves())
            {
                n2.setAnnotation("ncol", n2.getAnnotation("alvisgrpcol"));
                n2.setAnnotation("lcol", n2.getAnnotation("alvisgrpcol"));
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

        // Restore the original state for all nodes
        for (PhyloNode n2 : t.getAllNodes()) {
//            if (!t.isLeaf(n2)) {
            n2.setAnnotation("ncol", null);
            n2.setAnnotation("bcol", null);
            n2.setAnnotation("selec", null);
            //          }
        }

        // Restore color for external nodes
        for (PhyloNode n2 : t.getAllLeaves())
        {
            n2.setAnnotation("ncol", n2.getAnnotation("alvisgrpcol"));
            n2.setAnnotation("lcol", n2.getAnnotation("alvisgrpcol"));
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
            n2.setAnnotation("lcol", hlColor);

            if (t.isLeaf(n2)) {
                n2.setAnnotation("selec", "selec");
            } else {
            }

        }

        close();
	}

	public void uiEvent(UIEvent e)
	{

	}

}
