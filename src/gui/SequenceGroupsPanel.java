/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui;

import alvis.SequenceComparator;
import com.general.containerModel.CollectionEvent;
import com.general.containerModel.CollectionListener;
import com.general.containerModel.impl.MapDefaultValueDecorator;
import com.general.containerModel.impl.MapListenerDecorator;
import com.general.gui.IndexedTreeSetListModel;
import com.general.gui.layers.ListButtonLayerUI;
import de.biozentrum.bioinformatik.sequence.Sequence;
import gui.sequencebundle.SequenceBundleColorModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import javax.swing.DropMode;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLayer;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSpinner.DefaultEditor;
import javax.swing.ListModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.TransferHandler;
import javax.swing.border.Border;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import res.AlvisResources;
/**
 *
 * @author rfs
 */
public class SequenceGroupsPanel extends JPanel implements CollectionListener<Sequence>{
	private static final int INITIAL_GROUPS=4;
	public static final int MAX_GROUPS=7;
	private JPanel panBoxes;
	MapListenerDecorator<Sequence, Integer> sequenceGroups;
	SequenceBundleColorModel groupColors;
	private List<IndexedTreeSetListModel<Sequence>> listModels;
	private List<JList<Sequence>> listComponents;
	private JSpinner spnGroups;
	private JPanel panTop;
	private JButton cmdClearAll;
	Iterable<Sequence> sequences;
	SpinnerNumberModel numberModel;
	
	public SequenceGroupsPanel() {
		this(null, null, null);
	}
	
	public SequenceGroupsPanel(Iterable<Sequence> sequences, Map<Sequence, Integer> sequenceGroupMap, SequenceBundleColorModel groupColors){
		super(new BorderLayout());
		if (groupColors==null) {
			groupColors = new SequenceBundleColorModel();
		}
		if (sequenceGroupMap==null) {
			sequenceGroupMap = new MapDefaultValueDecorator<>(new HashMap<Sequence, Integer>(), 0);
		}
		if (sequences==null) {
			sequences = new ArrayList<>();
		}
		
		this.sequenceGroups = MapListenerDecorator.getInstance(sequenceGroupMap);
		this.sequenceGroups.addCollectionListener(this);				
		this.groupColors = groupColors;
		this.sequences = sequences;
		this.numberModel = new SpinnerNumberModel(1, 1, MAX_GROUPS, 1);		
		this.numberModel.addChangeListener(new ChangeListener() {
			@Override
			public void stateChanged(ChangeEvent e) {
				updateListBoxes();
			}
		});
		
		
		init();
	}
	
	private void init() {
		this.removeAll();
		this.listModels = new ArrayList<>(MAX_GROUPS);
		for (int i=0;i<MAX_GROUPS;i++) {
			IndexedTreeSetListModel<Sequence> listModel = new IndexedTreeSetListModel<>(new SequenceComparator());
			listModels.add(listModel);
		}
		this.listComponents = new ArrayList<>(MAX_GROUPS);
		
		Border border = BorderFactory.createTitledBorder(BorderFactory.createEmptyBorder(), "Sequence groups:");
		setBorder(border);
		this.spnGroups = new JSpinner(numberModel);		
		((DefaultEditor)spnGroups.getEditor()).getTextField().setEditable(false);
		spnGroups.setEnabled(sequenceGroups!=null);
		panBoxes = new JPanel();
		panBoxes.setLayout(new GridLayout(0,1,0,3));		
		try{
			numberModel.setValue(Collections.max(sequenceGroups.values())+1);
		} catch (NoSuchElementException ex) {
			numberModel.setValue(INITIAL_GROUPS);
		}
		updateListBoxes();
		this.add(panBoxes, BorderLayout.CENTER);
		panBoxes.setBackground(Color.WHITE);
		panBoxes.setBorder(null);
		this.setBackground(Color.WHITE);
		panTop = new JPanel(new FlowLayout());
		panTop.add(new JLabel("# Groups:"));
		panTop.add(spnGroups);
		cmdClearAll = new JButton("Clear all");
		cmdClearAll.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				sequenceGroups.setValueIsAdjusting(true);
				for (Sequence s:sequenceGroups.keySet()) {
					sequenceGroups.put(s, 0);
				}
				sequenceGroups.setValueIsAdjusting(false);
			}
		});
		cmdClearAll.setEnabled(sequenceGroups!=null);
		panTop.add(cmdClearAll);
		panTop.setBackground(Color.WHITE);
		this.add(panTop, BorderLayout.NORTH);
		panBoxes.setPreferredSize(panTop.getPreferredSize());
		
		// now fill the list boxes
		for (Sequence seq: sequences) {
			int group = sequenceGroups.get(seq);
			listModels.get(group).addElement(seq);
		}
	}

	public int getNumberOfGroups() {
		return (Integer)this.numberModel.getValue();
	}
	
	public void setNumberOfGroups(int groups){
		if (groups>(Integer)numberModel.getMaximum()){
			throw new IllegalArgumentException("Max number of groups=" + numberModel.getMaximum());
		}
		if (groups<(Integer)numberModel.getMinimum()){
			throw new IllegalArgumentException("Min number of groups=" + numberModel.getMinimum());
		}
		this.numberModel.setValue(groups);
	}
	
	public void updateListBoxes(){
		int numberOfGroups = (Integer)numberModel.getValue();
		while (listComponents.size()<numberOfGroups) {
			addListBox();
		}
		while (listComponents.size()>numberOfGroups) {
			removeListBox();
		}				
	}
	/**
	 * We are maintaining an IndexedTreeSetListModel for every group to speed up index searches
	 * and allow for easy updating of the JLists and the JScrollpane.
	 * These list models are never modified but only change in response to events from the main
	 * group map.
	 */
	private void addListBox() {
		GridLayout layout = (GridLayout)panBoxes.getLayout();
		layout.setRows(layout.getRows()+1);
		ListModel listModel = listModels.get(listComponents.size());
		final JList<Sequence> list = new JList<>(listModel);
		list.setBorder(null);
		Color c = groupColors.get(listComponents.size());
		list.setBackground(Color.WHITE);
		list.setTransferHandler(new SequenceTransferHandler());
		list.setDropMode(DropMode.INSERT);
		list.setDragEnabled(true);
		list.setCellRenderer(new SequenceListCellRenderer(sequenceGroups, groupColors));
		ListButtonLayerUI layerui = new ListButtonLayerUI(GUIConstants.BACKGROUND_COLOR);		
		if (listComponents.size()>1) { // default group not editable
			list.addKeyListener(new KeyAdapter() {
				@Override
				public void keyPressed(KeyEvent e) {
					if (e.getKeyCode()==KeyEvent.VK_DELETE){
						removeSelectedItems((JList)e.getSource());
					}
				}
			});
			layerui.setDeleteButtonActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					removeSelectedItems((JList)((JLayer)e.getSource()).getView());
				}
			});
		}
		listComponents.add(list);
		JLayer<JList> layer = new JLayer<>(list, layerui);
		JScrollPane scroll = new JScrollPane(layer);
		scroll.setBorder(BorderFactory.createLineBorder(c, 1, false));
		scroll.setViewportBorder(null);
		panBoxes.add(scroll);
		this.revalidate();
	}

	private void updateColors() {
		for (int i=0;i<panBoxes.getComponentCount();i++) {
			Component comp = panBoxes.getComponent(i);
			JScrollPane pane;
			if (comp instanceof JScrollPane) {
				pane = (JScrollPane)comp;
				Color col = groupColors.get(i);
				if (col==null) col=Color.BLACK;
				pane.setBorder(BorderFactory.createLineBorder(col, 1, false));
				listComponents.get(i).setCellRenderer(new SequenceListCellRenderer(sequenceGroups, groupColors));
				pane.invalidate();
				pane.repaint();
			}
		}
	}

	
	private void removeSelectedItems(JList<Sequence> list) {
		List<Sequence> todel = list.getSelectedValuesList();
		sequenceGroups.setValueIsAdjusting(true);
		for (Sequence s:todel) {
			sequenceGroups.put(s,0);
		}
		sequenceGroups.setValueIsAdjusting(false);
	}
	
	private void removeListBox() {
		if (listComponents.size()==1) { // can't remove default group
			throw new ArrayIndexOutOfBoundsException("Can't remove default group!");
		}
		GridLayout layout = (GridLayout)panBoxes.getLayout();
		layout.setRows(layout.getRows()-1);
		listComponents.remove(listComponents.size()-1);
		panBoxes.remove(panBoxes.getComponentCount()-1);
		this.revalidate();
	}

	// COLLECTION LISTENER EVENTS
	@Override
	public void itemAdded(CollectionEvent<Sequence> e) {
		itemChanged(e);
	}

	@Override
	public void itemRemoved(CollectionEvent<Sequence> e) {
		for (Sequence s:e.getChangedElements()){
			for (int i=0;i<listModels.size();i++){
				listModels.get(i).removeElement(s);
			}
		}
	}

	@Override
	public void itemChanged(CollectionEvent<Sequence> e) {
		for (Sequence s:e.getChangedElements()){
			int group = sequenceGroups.get(s);
			if (group>=(Integer)numberModel.getValue()) {
				numberModel.setValue(group+1);
			}
			for (int i=0;i<listModels.size();i++){
				listModels.get(i).removeElement(s);
			}
			listModels.get(group).addElement(s);
		}
	}

	@Override
	public void collectionChanged(CollectionEvent<Sequence> e) {}

	/**
	 * @return the sequenceGroups
	 */
	public Map<Sequence, Integer> getSequenceGroups() {
		return sequenceGroups;
	}

	/**
	 * @param sequenceGroups the sequenceGroups to set
	 * @param groupColors
	 */
	public void setSequenceGroups(Map<Sequence, Integer> sequenceGroups) {
		if (this.sequenceGroups!=null) {
			this.sequenceGroups.removeCollectionListener(this);
		}
		this.sequenceGroups = MapListenerDecorator.getInstance(sequenceGroups);
		this.sequenceGroups.addCollectionListener(this);				
		init();
	}

	public void setSequenceBundleColorModel(SequenceBundleColorModel groupColors) {
		if (!this.groupColors.equals(groupColors)) {
			this.groupColors = groupColors;
			updateColors();
		}
	}
	
	/**
	 * @return the groupColors
	 */
	public SequenceBundleColorModel getSequenceBundleColorModel() {
		return groupColors;
	}

	/**
	 * @return the sequences
	 */
	public Iterable<Sequence> getSequences() {
		return sequences;
	}

	/**
	 * @param sequences the sequences to set
	 */
	public void setSequences(Iterable<Sequence> sequences) {
		this.sequences = sequences;
		init();
	}

	// DRAG AND DROP SUPPORT
	private class SequenceTransferHandler extends TransferHandler {
		int seqCount=0;
		// EXPORT
		@Override
		public int getSourceActions(JComponent c) {
			return MOVE;
		}

		@Override
		public Transferable createTransferable(JComponent c) {
			JList<Sequence> list = (JList<Sequence>)c;
			List<Sequence> values = list.getSelectedValuesList();
			this.seqCount = values.size();
			return new TransferableSequences(values);			
		}

		@Override
		public void exportDone(JComponent c, Transferable t, int action) {
			this.seqCount=0;
		}
		
		// IMPORT
		@Override
		public boolean canImport(TransferSupport supp) {
			// Check for Sequence flavor
			if (!supp.isDataFlavorSupported(GUIConstants.SEQUENCE_FLAVOR)) {
				return false;
			}
			return true;
		}
		
		@Override
		public boolean importData(TransferSupport support) {
			if (!canImport(support)) {
				return false;
			}
			JList<Sequence> target = (JList) support.getComponent();
			IndexedTreeSetListModel<Sequence> targetModel = (IndexedTreeSetListModel) target.getModel();
			int group = listModels.indexOf(targetModel);
			try {
				List<Sequence> data = (List) support.getTransferable().getTransferData(GUIConstants.SEQUENCE_FLAVOR);
				sequenceGroups.setValueIsAdjusting(true);
				for (Sequence s:data) {
					sequenceGroups.put(s, group); // if group is default the map will remove the key instead
				}
				sequenceGroups.setValueIsAdjusting(false);
			} catch (UnsupportedFlavorException | IOException ex) {
				ex.printStackTrace();
			} 
			return true;
		}

		@Override
		public Image getDragImage() {
			return AlvisResources.createDnDIcon(seqCount);
		}
		
	}
}
