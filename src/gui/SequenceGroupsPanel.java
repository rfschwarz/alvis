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
import gui.sequencebundles.SequenceBundleColorModel;
import java.awt.BorderLayout;
import java.awt.Color;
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
	private static final int MAX_GROUPS=7;
	private JPanel panBoxes;
	MapListenerDecorator<Sequence, Integer> sequenceGroups;
	MapListenerDecorator<Integer, Color> groupColors;
	private List<IndexedTreeSetListModel<Sequence>> listModels;
	private JSpinner spnGroups;
	private JPanel panTop;
	private JButton cmdClearAll;
	
	public SequenceGroupsPanel() {
		this(null, null);
	}
	
	public SequenceGroupsPanel(Map<Sequence, Integer> sequenceGroupMap, Map<Integer, Color> groupColors){
		super(new BorderLayout());
		this.sequenceGroups = MapListenerDecorator.getInstance(sequenceGroupMap);
		if (groupColors==null) {
			groupColors = new MapDefaultValueDecorator<>(new HashMap<Integer, Color>(), SequenceBundleColorModel.DEFAULT_GROUP_COLOR);
		}
		this.groupColors = MapListenerDecorator.getInstance(groupColors);
		init();
	}
	
	private void init() {
		this.removeAll();
		int ngroups=0;
		if (sequenceGroups != null) {
			try{
				ngroups = Math.max(INITIAL_GROUPS, Collections.max(this.sequenceGroups.values()));
			} catch (NoSuchElementException ex){
				ngroups = INITIAL_GROUPS;
			}
			this.sequenceGroups.addCollectionListener(this);		
		}
		this.listModels = new ArrayList<>(ngroups);
		Border border = BorderFactory.createTitledBorder(BorderFactory.createEmptyBorder(), "Sequence groups:");
		setBorder(border);
		this.spnGroups = new JSpinner(new SpinnerNumberModel(ngroups, 0, MAX_GROUPS, 1));		
		this.spnGroups.addChangeListener(new ChangeListener() {
			@Override
			public void stateChanged(ChangeEvent e) {
				Integer target = (Integer)((JSpinner)e.getSource()).getValue();
				while (listModels.size()<target) {
					addListBox();
				}
				while (listModels.size()>target) {
					removeListBox();
				}
			}
		});
		((DefaultEditor)spnGroups.getEditor()).getTextField().setEditable(false);
		spnGroups.setEnabled(sequenceGroups!=null);
		panBoxes = new JPanel();
		panBoxes.setLayout(new GridLayout(0,1,0,3));		
		for (int i=0;i<ngroups;i++){
			addListBox();
		}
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
		if (sequenceGroups!=null) {
			for (Entry<Sequence,Integer>e:sequenceGroups.entrySet()) {
				int group = e.getValue();
				Sequence seq = e.getKey();
				listModels.get(group).addElement(seq);
			}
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
		IndexedTreeSetListModel<Sequence> listModel = new IndexedTreeSetListModel<>(new SequenceComparator());
		listModels.add(listModel);
		final JList<Sequence> list = new JList<>(listModel);
		list.setBorder(null);
		Color c = groupColors.get(listModels.size()-1);
		list.setBackground(Color.WHITE);
		list.setTransferHandler(new SequenceTransferHandler());
		list.setDropMode(DropMode.INSERT);
		list.setDragEnabled(true);
		list.setCellRenderer(new SequenceListCellRenderer(sequenceGroups, groupColors));
		JScrollPane scroll;
		if (listModels.size()>1) { // default group not editable
			list.addKeyListener(new KeyAdapter() {
				@Override
				public void keyPressed(KeyEvent e) {
					if (e.getKeyCode()==KeyEvent.VK_DELETE){
						removeSelectedItems((JList)e.getSource());
					}
				}
			});
			ListButtonLayerUI layerui = new ListButtonLayerUI(GUIConstants.BACKGROUND_COLOR);
			layerui.setDeleteButtonActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					removeSelectedItems((JList)((JLayer)e.getSource()).getView());
				}
			});
			JLayer<JList> layer = new JLayer<>(list, layerui);
			scroll = new JScrollPane(layer);
		} else {
			scroll = new JScrollPane(list);
		}
		scroll.setBorder(BorderFactory.createLineBorder(c, 1, false));
		scroll.setViewportBorder(null);
		panBoxes.add(scroll);
		this.revalidate();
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
		if (listModels.size()==1) { // can't remove default group
			throw new ArrayIndexOutOfBoundsException("Can't remove default group!");
		}
		GridLayout layout = (GridLayout)panBoxes.getLayout();
		layout.setRows(layout.getRows()-1);
		listModels.remove(listModels.size()-1);
		panBoxes.remove(panBoxes.getComponentCount()-1);
		this.revalidate();
	}

	// COLLECTION LISTENER EVENTS
	@Override
	public void itemAdded(CollectionEvent<Sequence> e) {
		for (Sequence s:e.getChangedElements()){
			int group = sequenceGroups.get(s);
			listModels.get(group).addElement(s);
		}
	}

	@Override
	public void itemRemoved(CollectionEvent<Sequence> e) {
//		for (Sequence s:e.getChangedElements()){
//			for (int i=1;i<listModels.size();i++){
//				listModels.get(i).removeElement(s);
//			}
//		}
//		throw new IllegalStateException("itemRemoved should never happen");
	}

	@Override
	public void itemChanged(CollectionEvent<Sequence> e) {
		for (Sequence s:e.getChangedElements()){
			int group = sequenceGroups.get(s);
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
	public void setSequenceGroups(Map<Sequence, Integer> sequenceGroups, Map<Integer, Color> groupColors) {
		this.sequenceGroups = MapListenerDecorator.getInstance(sequenceGroups);
		this.groupColors = MapListenerDecorator.getInstance(groupColors);
		this.groupColors.addCollectionListener(new CollectionListener<Integer>() {
			@Override
			public void itemAdded(CollectionEvent<Integer> e) {
				init();
			}

			@Override
			public void itemRemoved(CollectionEvent<Integer> e) {
				init();
			}

			@Override
			public void itemChanged(CollectionEvent<Integer> e) {
				init();
			}

			@Override
			public void collectionChanged(CollectionEvent<Integer> e) {
				init();
			}
		});
		init();
	}

	/**
	 * @return the groupColors
	 */
	public MapListenerDecorator<Integer, Color> getGroupColors() {
		return groupColors;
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
