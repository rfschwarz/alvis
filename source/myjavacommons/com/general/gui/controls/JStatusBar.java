package com.general.gui.controls;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import com.general.gui.panels.table.renderer.MultiLineToolTip;


public class JStatusBar
        extends JPanel {

      private class MultilineToolTipTextField extends JTextField {
        public JToolTip createToolTip() {
          MultiLineToolTip tt= new MultiLineToolTip();
//          tt.setMaxWidth(400);
          return tt;
        }
      }

    public final static int BORDER_STYLE_EMPTY=0;
    public final static int BORDER_STYLE_ETCHED=1;
    public final static int BORDER_STYLE_RAISED=2;
    public final static int BORDER_STYLE_LOWERED=3;
    public final static int BORDER_STYLE_LINE=4;
    public final static int ALIGN_CENTER=FlowLayout.CENTER;
    public final static int ALIGN_RIGHT=FlowLayout.RIGHT;
    public final static int ALIGN_LEFT=FlowLayout.LEFT;
    public final static int AUTO_WIDTH=-1;
	public final static int ALL_PANES=-1;

    private final static int DEFAULT_HEIGHT=20;
    private final static Insets DEFAULT_INSETS=new Insets(2,4,2,3);


    private int paneCount = 1;
    private JTextField[] labels = new MultilineToolTipTextField [1];
    private boolean[] autoLabels={true};
    private int heightOfBar=DEFAULT_HEIGHT;

    public JStatusBar() {
        init();
    }

    public JStatusBar(int paneCount, int paneAlignment) {
        init();
        initialize(paneCount,paneAlignment);
    }

    private void init() {
        this.setLayout(new FlowLayout());
    }

    public int getPaneCount() {
        return paneCount;
    }

    public void initialize(int paneCount, int paneAlignment) {
        this.paneCount = paneCount;
        labels=new JTextField[paneCount];
        autoLabels=new boolean[paneCount];
        removeAll();
        for (int i=0;i<paneCount;i++) {
            labels[i]=new MultilineToolTipTextField();
            labels[i].setEditable(false);
            labels[i].setBorder(BorderFactory.createEmptyBorder());
            autoLabels[i]=true;
            add(labels[i]);
        }
        FlowLayout layout=new FlowLayout(paneAlignment,4,2);
        setLayout(layout);

    }

    public void setPaneInfo(int index,int borderStyle, int width) {
		if (index == ALL_PANES) {
			for (int i=0;i<this.paneCount;i++) {
				setPaneInfo(i, borderStyle, width);
			}
			return;
		}
		
        if (width!=AUTO_WIDTH) {
            labels[index].setPreferredSize(new Dimension(width, heightOfBar));
            autoLabels[index]=false;
        }
        else {
            labels[index].setPreferredSize(null);
            if (labels[index].getText().length()==0) {
                labels[index].setVisible(false);
            }
            autoLabels[index]=true;
        }

        if (borderStyle==BORDER_STYLE_ETCHED) {
            this.labels[index].setBorder(BorderFactory.createEtchedBorder(EtchedBorder.RAISED));
            EtchedBorder border=new EtchedBorder(EtchedBorder.LOWERED) {
              public Insets getBorderInsets(Component c) {
                  return DEFAULT_INSETS;
              }
            };
            this.labels[index].setBorder(border);
        }
        else if (borderStyle==BORDER_STYLE_RAISED) {
            BevelBorder border=new BevelBorder(BevelBorder.RAISED) {
              public Insets getBorderInsets(Component c) {
                  return DEFAULT_INSETS;
              }
            };
            this.labels[index].setBorder(border);
        }
        else if (borderStyle==BORDER_STYLE_LOWERED) {
            BevelBorder border=new BevelBorder(BevelBorder.LOWERED) {
              public Insets getBorderInsets(Component c) {
                  return DEFAULT_INSETS;
              }
            };
            this.labels[index].setBorder(border);
        }
        else if (borderStyle==BORDER_STYLE_LINE) {
            LineBorder border=new LineBorder(Color.BLACK) {
              public Insets getBorderInsets(Component c) {
                  return DEFAULT_INSETS;
              }
            };
            this.labels[index].setBorder(border);
        }
        else {
            this.labels[index].setBorder(BorderFactory.createEmptyBorder());
        }

    }

    public void clear() {
        for (int i=0;i<paneCount;i++) {
            clearPaneText(i);
        }
    }

    public void setPaneText(int index, String text) {
        labels[index].setText(text);
        if (autoLabels[index]==true) {
            if (text.length() == 0) {
                labels[index].setVisible(false);
            }
            else {
                labels[index].setVisible(true);
            }
        }
        doLayout();
		invalidate();
        repaint();
		getParent().doLayout();
		getParent().invalidate();
		getParent().repaint();
//		SwingUtilities.windowForComponent(this).pack();
    }

    public void setPaneToolTipText(int index, String text) {
        labels[index].setToolTipText(text);
    }

    public void clearPaneText(int index) {
        setPaneText(index,"");
    }

    public String getPaneText(int index) {
        return this.labels[index].getText();
    }
}
