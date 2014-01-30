/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui;

import alvis.SequenceComparator;
import com.dictiography.collections.IndexedNavigableMap;
import com.general.containerModel.CollectionEvent;
import com.general.containerModel.CollectionListener;
import com.general.containerModel.impl.IndexedMapListenerDecorator;
import com.general.containerModel.impl.MapListenerDecorator;
import com.general.gui.IndexedTreeSetListModel;
import de.biozentrum.bioinformatik.sequence.Sequence;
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
import java.io.IOException;
import java.util.Collections;
import java.util.Map;
import java.util.NoSuchElementException;
import javax.swing.DropMode;
import javax.swing.JComponent;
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
	private static final int INITIAL_GROUPS=2;
	private static final int MAX_GROUPS=6;
	private final JPanel panBoxes=new JPanel();
	private final MapListenerDecorator<Sequence, Integer> sequenceGroupMap;
	private final List<IndexedTreeSetListModel<Sequence>> listModels;
	private final JSpinner spnGroups;
	private final JPanel panTop;
	
	public SequenceGroupsPanel(Map<Sequence, Integer> sequenceGroupMap){
		super(new BorderLayout());
		this.sequenceGroupMap = MapListenerDecorator.getInstance(sequenceGroupMap);
		this.sequenceGroupMap.addCollectionListener(this);
		int ngroups;
		try{
			ngroups = Collections.max(this.sequenceGroupMap.values())+1;
		} catch (NoSuchElementException ex){
			ngroups =INITIAL_GROUPS;
		}
		this.listModels = new ArrayList<>(ngroups);
		Border border = BorderFactory.createTitledBorder(BorderFactory.createEmptyBorder(), "Sequence groups:");
		setBorder(border);
		this.spnGroups = new JSpinner(new SpinnerNumberModel(ngroups, 1, MAX_GROUPS, 1));		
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
		panBoxes.setLayout(new GridLayout(0,1,0,3));		
		for (int i=0;i<ngroups;i++){
			addListBox();
		}
		this.add(panBoxes, BorderLayout.CENTER);
		panBoxes.setBackground(Color.WHITE);
		panBoxes.setBorder(null);
		this.setBackground(Color.WHITE);
		panTop = new JPanel(new FlowLayout());
		panTop.add(new JLabel("Number of groups:"));
		panTop.add(spnGroups);
		panTop.setBackground(Color.WHITE);
		this.add(panTop, BorderLayout.NORTH);
		panBoxes.setPreferredSize(panTop.getPreferredSize());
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
		Color c = GUIConstants.GROUP_COLORS[listModels.size()-1];
		list.setBackground(Color.WHITE);
		list.setTransferHandler(new SequenceTransferHandler());
		list.setDropMode(DropMode.INSERT);
		list.setDragEnabled(true);
		list.setCellRenderer(new SequenceListCellRenderer(this.sequenceGroupMap));
		JScrollPane scroll = new JScrollPane(list);
		scroll.setBorder(BorderFactory.createLineBorder(c, 1, false));
		scroll.setViewportBorder(null);
		panBoxes.add(scroll);
		this.revalidate();
	}
	
	private void removeListBox() {
		GridLayout layout = (GridLayout)panBoxes.getLayout();
		layout.setRows(layout.getRows()-11);
		listModels.remove(listModels.size()-1);
		panBoxes.remove(panBoxes.getComponentCount()-1);
		this.revalidate();
	}

	// COLLECTION LISTENER EVENTS
	@Override
	public void itemAdded(CollectionEvent<Sequence> e) {
		for (Sequence s:e.getChangedElements()){
			int group = sequenceGroupMap.get(s);
			listModels.get(group).addElement(s);
		}
	}

	@Override
	public void itemRemoved(CollectionEvent<Sequence> e) {
		for (Sequence s:e.getChangedElements()){
			int group = sequenceGroupMap.get(s);
			listModels.get(group).removeElement(s);
		}
	}

	@Override
	public void itemChanged(CollectionEvent<Sequence> e) {
		for (Sequence s:e.getChangedElements()){
			int group = sequenceGroupMap.get(s);
			for (int i=0;i<listModels.size();i++){
				listModels.get(i).removeElement(s);
			}
			listModels.get(group).addElement(s);
		}
	}
	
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
//			JList<Sequence> list = (JList)c;
//			IndexedTreeSetListModel<Sequence> model = (IndexedTreeSetListModel) list.getModel();
//			int group = listModels.indexOf(model);
//			try {
//				List<Sequence> sequences = (List) t.getTransferData(GUIConstants.SEQUENCE_FLAVOR);
//				for (Sequence s: sequences) {
//					model.removeElement(s);
//				}
//			} catch (UnsupportedFlavorException | IOException ex) {
//				ex.printStackTrace();
//			}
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
				for (Sequence s:data) {
					sequenceGroupMap.put(s, group);
				}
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
