/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui;

import de.biozentrum.bioinformatik.alignment.MultipleAlignmentPanel;
import de.biozentrum.bioinformatik.alignment.MultipleAlignmentView;
import de.biozentrum.bioinformatik.sequence.SequenceColorModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JColorChooser;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;

/**
 *
 * @author rfs
 */
public class MultipleAlignmentPanelExtension extends MultipleAlignmentPanel {
    protected JSplitPane getSplitPane() {
        JSplitPane split = (JSplitPane) ((BorderLayout)this.getLayout()).getLayoutComponent(BorderLayout.CENTER);
        return split;
    }
    
    protected JScrollPane getAlignmentScrollPane() {
        JPanel pan1 = (JPanel)getSplitPane().getRightComponent();
        JPanel pan2 = (JPanel)((BorderLayout) pan1.getLayout()).getLayoutComponent(BorderLayout.CENTER);
        JScrollPane alignmentScrollPane = (JScrollPane)((BorderLayout) pan2.getLayout()).getLayoutComponent(BorderLayout.CENTER);
        return alignmentScrollPane;
    }
    
    protected void enableColorChooser() {
        this.getAlignmentView().addMouseListener( new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                        System.out.println("mouse clicked");
                        MultipleAlignmentView view = (MultipleAlignmentView)e.getSource();
                        int seqPos = view.yToSequence( e.getY());
                        int sitePos = view.xToColumn( e.getX());

                        if (e.getButton() == MouseEvent.BUTTON3) {
                                char c = view.getAlignment().getSequence( seqPos).charAt( sitePos);
                                SequenceColorModel colorModel = view.getSequenceColorModel();
                                Color newColor = JColorChooser.showDialog(
                                getParent(),
                                "Choose Character Color",
                                colorModel.getColorForChar( c));
                                if (newColor != null)
                                        colorModel.setColorForChar( newColor, c);
                        }
                }
        });
    }
}
