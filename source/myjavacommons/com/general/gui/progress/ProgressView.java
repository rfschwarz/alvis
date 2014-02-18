package com.general.gui.progress;

import com.general.containerModel.impl.MapDefaultValueDecorator;
import javax.swing.JPanel;
import com.general.mvc.view.IView;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FontMetrics;
import javax.swing.JProgressBar;
import javax.swing.JLabel;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Point;
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JInternalFrame;
import javax.swing.RootPaneContainer;
import javax.swing.plaf.basic.BasicInternalFrameUI;
import javax.swing.plaf.basic.BasicRootPaneUI;

/**
 * <p>
 * Title: YANA - Yet Another Network Analyzer</p>
 *
 * <p>
 * Description: </p>
 *
 * <p>
 * Copyright: Copyright (c) 2005</p>
 *
 * <p>
 * Company: Dep. of Bioinformatics, University Wuerzburg</p>
 *
 * @author Roland Schwarz
 * @version 0.8
 */
public class ProgressView extends JInternalFrame implements IView, ProgressListener, ComponentListener {

	List<Progressable> models;
	Map<Progressable, JProgressBar> progressBarForModel;
	Map<Progressable, JLabel> statusLabelForModel;
	Map<Progressable, Boolean> visibilityMap;

	Component anchor;

	public static final int ANCHOR_LEFT = 0;
	public static final int ANCHOR_RIGHT = 1;
	public static final int ANCHOR_TOP = 0;
	public static final int ANCHOR_BOTTOM = 2;
	public static final int ANCHOR_INSIDE_X = 0;
	public static final int ANCHOR_OUTSIDE_X = 4;
	public static final int ANCHOR_INSIDE_Y = 0;
	public static final int ANCHOR_OUTSIDE_Y = 8;

	int anchorPosition;
	int index;
	private boolean progressOpaque=true;

	public ProgressView(RootPaneContainer container) {
		this(container, null, 0);
	}

	public ProgressView(RootPaneContainer container, Component anchor, int anchorPosition) {
		super(null, false, false, false, false);
		models = new ArrayList<>();
		progressBarForModel = new HashMap<>();
		statusLabelForModel = new HashMap<>();
		visibilityMap = new MapDefaultValueDecorator<>(new HashMap<Progressable, Boolean>(), false);
		this.anchor = anchor;
		this.anchorPosition = anchorPosition;
		if (this.anchor!=null) {
			this.anchor.addComponentListener(this);
		}
		updateLocation();
		BasicInternalFrameUI ui = new BasicInternalFrameUI(this);
		this.setUI(ui);
		BasicRootPaneUI rpui = new BasicRootPaneUI();
		this.getRootPane().setUI(rpui);
		ui.setNorthPane(null);
		this.getRootPane().setOpaque(false);
		this.setOpaque(false);
		this.setFocusable(false);
		this.getContentPane().setLayout(new GridBagLayout());
		this.setBorder(BorderFactory.createLineBorder(Color.BLACK));
		this.pack();
		container.getLayeredPane().add(this);
	}

	public Component getGraphicalRepresentation() {
		return this;
	}

	public void closing() {
		for (Progressable p : models) {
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
		progressBar.setOpaque(progressOpaque);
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

	public int getNumberOfVisibleItems() {
		int count = 0;
		for (Progressable p : models) {
			if (visibilityMap.get(p)) {
				count++;
			}
		}
		return count;
	}

	@Override
	public void setBackground(Color color) {
		this.getContentPane().setBackground(color);
	}

	public void setProgressOpaque(boolean opaque) {
		this.progressOpaque=opaque;
		for (Progressable p : models) {
			JProgressBar bar = progressBarForModel.get(p);
			bar.setOpaque(opaque);
		}
	}

	private void updateProgress(ProgressEvent e) {
		if (e != null) {
			Progressable model = e.getSource();
			JLabel lblStatusText = statusLabelForModel.get(model);
			JProgressBar progressBar = progressBarForModel.get(model);
			lblStatusText.setText(model.getStatusText());
			progressBar.setStringPainted(true);
			progressBar.setIndeterminate(model.isIndeterminate());
			if (!model.isIndeterminate()) {
				progressBar.setString(model.getStatusText() + "  [" + Math.round(progressBar.getPercentComplete() * 100) + "%]");
			} else {
				progressBar.setString(model.getStatusText());
			}
			FontMetrics fm = progressBar.getFontMetrics(progressBar.getFont());
			int width = fm.stringWidth(progressBar.getString());
			this.setSize(new Dimension(width+20, this.getSize().height));

			if (model.getState() == Progressable.STATE_RUNNING && !visibilityMap.get(model)) {
//				this.getContentPane().add(lblStatusText, new GridBagConstraints(0,index,1,1,0.0,0.0,GridBagConstraints.WEST,GridBagConstraints.NONE,new Insets(0,5,0,5),0,0));
				Insets insets = new Insets(0, 2, 0, 2);
				this.getContentPane().add(progressBar, new GridBagConstraints(1, index, 1, 1, 1.0, 0.0, GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, insets, 0, 0));
				System.out.println("added");
				if (!this.isVisible()) {
					this.setVisible(true);
				}
				
				index++;
				visibilityMap.put(model, true);
			} else if (model.getState() == Progressable.STATE_IDLE && visibilityMap.get(model)) {
//				this.getContentPane().remove(lblStatusText);
				this.getContentPane().remove(progressBar);
				System.out.println("removed");
				visibilityMap.put(model, false);
				index--;
			}
			boolean hide = true;
			for (Progressable p : models) {
				hide &= (p.getState() == Progressable.STATE_IDLE);
			}
			if (hide) { // all idle
				this.setVisible(false);
			}
			this.pack();
			validate();
			repaint();
			updateLocation();													
		}
	}

	private Point determineAnchorPosition() {
		Point p = new Point();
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

		if (isBottom) {
			anchorY += anchorHeight;
		}
		if (isRight) {
			anchorX += anchorWidth;
		}

		if ((isLeft && isInsideX) || (isRight && isOutsideX)) {
			p.x = anchorX;
		} else {
			p.x = anchorX - this.getPreferredSize().width;
		}

		if ((isTop && isInsideY) || (isBottom && isOutsideY)) {
			p.y = anchorY;
		} else {
			p.y = anchorY - this.getPreferredSize().height;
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
	 * @param anchorPosition
	 */
	public void setAnchor(Component anchor, int anchorPosition) {
		if (this.anchor!=null){
			this.anchor.removeComponentListener(this);
		}
		this.anchor = anchor;
		this.anchor.addComponentListener(this);
		this.anchorPosition = anchorPosition;
		updateLocation();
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
		updateLocation();
	}

	private void updateLocation() {
		if (anchor != null) {
			Point p = determineAnchorPosition();
			setLocation(p);
		}
	}
	
	@Override
	public void componentResized(ComponentEvent e) {
		updateLocation();
	}

	@Override
	public void componentMoved(ComponentEvent e) {
		updateLocation();
	}

	@Override
	public void componentShown(ComponentEvent e) {
		updateLocation();
	}

	@Override
	public void componentHidden(ComponentEvent e) {
		updateLocation();
	}

}
