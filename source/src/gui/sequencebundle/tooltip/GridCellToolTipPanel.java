/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package gui.sequencebundle.tooltip;

import de.biozentrum.bioinformatik.sequence.SequenceAlphabet;
import de.biozentrum.bioinformatik.sequence.Symbol;
import gui.GUIConstants;
import gui.sequencebundle.JSequenceBundle;
import gui.sequencebundle.event.GridPoint;
import java.awt.BorderLayout;
import java.text.DecimalFormat;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JLabel;

/**
 *
 * @author Roland Schwarz (roland@schwarzlab.de)
 */
public class GridCellToolTipPanel extends SBToolTipPanel {

    private final JLabel lblText = new JLabel("");
    private GridPoint gridPosition = GridPoint.invalidGridPoint();

    public GridCellToolTipPanel(JSequenceBundle view) {
        super(view);
        initComponents();
    }

    private void initComponents() {
        lblText.setOpaque(true);
        lblText.setBorder(BorderFactory.createLineBorder(GUIConstants.BORDER_COLOR));
        lblText.setBackground(GUIConstants.BACKGROUND_COLOR);
        this.add(lblText, BorderLayout.CENTER);
        updateView();
    }

    @Override
    public void updateView() {
        gridPosition = view.getCurrentMouseGridPoint();
        if (gridPosition.isWithinGrid()) {
            this.lblText.setText(getText());
        } else {
            this.lblText.setText("");
        }
    }

    public String getText() {
        if (!gridPosition.isWithinGrid() || gridPosition.y > view.getAlphabet().size()) {
            return "";
        }

        Character currentLetter;
        String name;
        String desc;
        if (gridPosition.y == view.getAlphabet().size()) {
            currentLetter = view.getAlphabet().getGapSymbol().toChar();
            name = view.getAlphabet().getGapSymbol().getName();
            desc = view.getAlphabet().getGapSymbol().getDescription();
        } else {
            Symbol symbol = view.getAlphabet().characterAt(gridPosition.y);
            currentLetter = symbol.toChar();
            name = symbol.getName();
            if (name==null) {
                name = "";
            }
            desc = symbol.getDescription();
            desc = desc == null ? "" : desc;
        }
        
        Map<Character, Integer> map = view.getAlignment().getSymbolCounts(gridPosition.x);
        Integer counts = map.get(currentLetter);
        String countText;
        if (counts == null || counts == 0) {
            countText = "No occurences";
        } else {
            countText = counts + " occurence";
            if (counts > 1) {
                countText += "s";
            }
            double pc = (double) counts / view.getAlignment().getSequenceCount();
            DecimalFormat df = new DecimalFormat("#.##");
            countText = countText + " (" + df.format(pc * 100) + "%)";
        }

        String text = "<html><b>" + currentLetter;
        if (!name.equals("")) {
            text += "/" + name;
        }
        text += desc.equals("") ? "" : " [" + desc + "]";
        text += "</b><br>"
            + "Position " + (gridPosition.x + 1) + "<br>"
            + countText + "</html>";

        return text;
    }

}
