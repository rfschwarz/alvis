package com.general.gui.progress;

import com.general.containerModel.impl.MapDefaultValueDecorator;
import javax.swing.JPanel;
import com.general.mvc.view.IView;
import java.awt.Component;
import java.awt.Graphics;
import javax.swing.JProgressBar;
import javax.swing.JLabel;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Point;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JInternalFrame;
import javax.swing.JPopupMenu;
import javax.swing.JRootPane;
import javax.swing.JWindow;
import javax.swing.RootPaneContainer;
import javax.swing.plaf.InternalFrameUI;
import javax.swing.plaf.basic.BasicInternalFrameUI;
import javax.swing.plaf.synth.SynthInternalFrameUI;


/**
 * <p>Title: YANA - Yet Another Network Analyzer</p>
 *
 * <p>Description: </p>
 *
 * <p>Copyright: Copyright (c) 2005</p>
 *
 * <p>Company: Dep. of Bioinformatics, University Wuerzburg</p>
 *
 * @author Roland Schwarz
 * @version 0.8
 */
public class ProgressView extends JInternalFrame implements IView, ProgressListener{
	List<Progressable> models;
	Map<Progressable, JProgressBar> progressBarForModel;
	Map<Progressable, JLabel> statusLabelForModel;
	Map<Progressable, Boolean> visibilityMap;

	Component anchor;

	public static final int ANCHOR_LEFT=0;
	public static final int ANCHOR_RIGHT=1;
	public static final int ANCHOR_TOP=0;
	public static final int ANCHOR_BOTTOM=2;
	public static final int ANCHOR_INSIDE_X=0;
	public static final int ANCHOR_OUTSIDE_X=4;
	public static final int ANCHOR_INSIDE_Y=0;
	public static final int ANCHOR_OUTSIDE_Y=8;

	int anchorPosition;
	int index;
	
	public ProgressView(RootPaneContainer container) {
		this(container,null,0);
	}

	public ProgressView(RootPaneContainer container, Component anchor, int anchorPosition) {
		super(null, false, false, false, false);
		models = new ArrayList<>();
		progressBarForModel = new HashMap<>();
		statusLabelForModel = new HashMap<>();
		visibilityMap = new MapDefaultValueDecorator<>(new HashMap<Progressable, Boolean>(), false);
		this.anchor=anchor;
		this.anchorPosition=anchorPosition;
//		this.setAlwaysOnTop(true);
		this.getContentPane().removeAll();
		this.setFocusable(false);
		this.getContentPane().setLayout(new GridBagLayout());
		this.setBorder(null);
		this.setUI(new BasicInternalFrameUI(this));		
		BasicInternalFrameUI bi = (BasicInternalFrameUI)this.getUI();
		bi.setNorthPane(null);
		this.pack();
		container.getLayeredPane().add(this);
	}

  public Component getGraphicalRepresentation() {
    return this;
  }

  public void closing() {
	  for (Progressable p:models) {
			p.removeProgressListener(this);
	  }
  }

  public void save() {
  }

  public boolean verify() {
    return false;
  }

  public JPanel getButtonPanel() {
    return null;
  }

  public void addModel(Progressable model) {
	models.add(model);
	model.addProgressListener(this);
	JProgressBar progressBar = new JProgressBar(model);
	progressBarForModel.put(model, progressBar);
	JLabel lblStatusText = new JLabel();
	statusLabelForModel.put(model, lblStatusText);
	visibilityMap.put(model, false);
  }

  public void removeModel(Progressable p) {
	  p.removeProgressListener(this);
	  models.remove(p);
	  progressBarForModel.remove(p);
	  statusLabelForModel.remove(p);
	  visibilityMap.remove(p);
  }

  private void updateProgress(ProgressEvent e) {
		if (e!=null) {
			Progressable model = e.getSource();
			JLabel lblStatusText = statusLabelForModel.get(model);
			JProgressBar progressBar = progressBarForModel.get(model);
			lblStatusText.setText(model.getStatusText());
			progressBar.setStringPainted(!model.isIndeterminate());
			progressBar.setIndeterminate(model.isIndeterminate());
			if (model.getState()==Progressable.STATE_RUNNING && !visibilityMap.get(model)) {
				if (!this.isVisible()){
					this.setVisible(true);
					System.out.println("visible");
				}
				this.getContentPane().add(lblStatusText, new GridBagConstraints(0,index,1,1,0.0,0.0,GridBagConstraints.WEST,GridBagConstraints.NONE,new Insets(0,5,0,5),0,0));
				this.getContentPane().add(progressBar, new GridBagConstraints(1,index,1,1,1.0,0.0,GridBagConstraints.WEST,GridBagConstraints.HORIZONTAL,new Insets(0,5,0,5),0,0));
				index++;
				visibilityMap.put(model, true);
			} else if (model.getState()==Progressable.STATE_IDLE && visibilityMap.get(model)) {
				this.getContentPane().remove(lblStatusText);
				this.getContentPane().remove(progressBar);
				visibilityMap.put(model, false);
				index--;
			}
			boolean hide=true;
			for (Progressable p:models) {
				hide&=(p.getState()==Progressable.STATE_IDLE);
			}
			if (hide) { // all idle
				this.setVisible(false);
				System.out.println("hidden");
			}
			this.pack();
			if (anchor!=null) {
				Point p = determineAnchorPosition();
				setLocation(p);
			}
			invalidate();
			repaint();
			System.out.println("numberof models:" + models.size());
		}
  }

	private Point determineAnchorPosition() {
		Point p=new Point();
		boolean isRight = (anchorPosition & ANCHOR_RIGHT) == ANCHOR_RIGHT;
		boolean isLeft = !isRight;
		boolean isBottom = (anchorPosition & ANCHOR_BOTTOM) == ANCHOR_BOTTOM;
		boolean isTop = !isBottom;
		boolean isOutsideX = (anchorPosition & ANCHOR_OUTSIDE_X) == ANCHOR_OUTSIDE_X;
		boolean isInsideX = !isOutsideX;
		boolean isOutsideY = (anchorPosition & ANCHOR_OUTSIDE_Y) == ANCHOR_OUTSIDE_Y;
		boolean isInsideY = !isOutsideY;
		int anchorX = anchor.getX();
		int anchorY = anchor.getY();
		int anchorWidth = anchor.getWidth();
		int anchorHeight = anchor.getHeight();

		if (isBottom) anchorY+=anchorHeight;
		if (isRight) anchorX+=anchorWidth;

		if ((isLeft && isInsideX) || (isRight && isOutsideX)) {
			p.x = anchorX;
		} else {
			p.x = anchorX-this.getPreferredSize().width;
		}

		if ((isTop && isInsideY) || (isBottom && isOutsideY)) {
			p.y = anchorY;
		} else {
			p.y = anchorY-this.getPreferredSize().height;
		}
		return p;
	}

  @Override
  public void progressChanged(ProgressEvent e) {
    updateProgress(e);
  }


		/**
	 * @return the anchor
	 */
	public Component getAnchor() {
		return anchor;
	}

	/**
	 * @param anchor the anchor to set
	 */
	public void setAnchor(Component anchor, int anchorPosition) {
		this.anchor = anchor;
		this.anchorPosition = anchorPosition;
	}

	/**
	 * @return the anchorPosition
	 */
	public int getAnchorPosition() {
		return anchorPosition;
	}

	/**
	 * @param anchorPosition the anchorPosition to set
	 */
	public void setAnchorPosition(int anchorPosition) {
		this.anchorPosition = anchorPosition;
	}


}
