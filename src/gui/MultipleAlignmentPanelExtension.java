/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui;

import gui.search.RegexpSequenceSearcher;
import gui.search.ISequenceSearcher;
import gui.search.AQLSequenceSearcher;
import com.general.Range;
import com.general.gui.layers.ValidationLayerUI;
import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import de.biozentrum.bioinformatik.alignment.MultipleAlignmentPanel;
import de.biozentrum.bioinformatik.alignment.MultipleAlignmentView;
import de.biozentrum.bioinformatik.alignment.selection.AlignmentSelectionModel;
import de.biozentrum.bioinformatik.sequence.Sequence;
import de.biozentrum.bioinformatik.sequence.SequenceColorModel;
import alvis.aql.ParseException;
import alvis.aql.TokenMgrError;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Rectangle;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.PatternSyntaxException;
import javax.swing.JCheckBox;
import javax.swing.JColorChooser;
import javax.swing.JLayer;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import org.codehaus.commons.compiler.CompileException;
import org.codehaus.janino.ExpressionEvaluator;

/**
 *
 * @author rfs
 */
public class MultipleAlignmentPanelExtension extends MultipleAlignmentPanel{
	SearchPanel searchPanel;
    public MultipleAlignmentPanelExtension() {
        super();
		this.searchPanel = new SearchPanel();
        getSpacerPanel().add(searchPanel, BorderLayout.CENTER);
		getSplitPane().setDividerSize(3);
		addColorChooserAndDoubleClickFunctionality();
    }
    
    private void addColorChooserAndDoubleClickFunctionality() {
        this.getAlignmentView().addMouseListener( new MouseAdapter() {
			public void mouseClicked(MouseEvent e) {
				MultipleAlignmentView view = (MultipleAlignmentView)e.getSource();
				int seqPos = view.yToSequence( e.getY());
				int sitePos = view.xToColumn( e.getX());
				if (e.getClickCount()==2 && e.getButton() == MouseEvent.BUTTON1) {
					selectAllMatchesInSameColumn(seqPos, sitePos);
				} else { 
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
			}
        });
    }

	@Override
	public void setAlignment(MultipleAlignment alignment) {
		super.setAlignment(alignment); 
		searchPanel.setSequenceSearcher(new AQLSequenceSearcher(alignment.getSequences()));
		getNameList().getSelectionModel().setValueIsAdjusting(true);
		getNameList().getSelectionModel().clearSelection();
		getNameList().getSelectionModel().setValueIsAdjusting(false);
		getAlignmentView().getSelectionModel().deselectAll();
	}

		/** If a cell is selected in the AlignmentSelection model all other cells that have
	 * the same character in the affected columns need to be selected as well. That's what
	 * this method does.
	 * 
	 * @param sel the rectangle in which the AlignmentSelectionModel changed
	 */
	private void selectAllMatchesInSameColumn(int i, int j) {
		getAlignmentView().getSelectionModel().begin();
		char letter = getAlignmentView().getAlignment().characterAt(i, j);
		boolean select = !getAlignmentView().getSelectionModel().isSelected(i, j, false);
		for (int row=0;row<getAlignmentView().getAlignment().rows();row++){
			if (getAlignmentView().getAlignment().characterAt(row, j)==letter) {
				if (select) {
					getAlignmentView().getSelectionModel().select(row, j,false);
				} else {
					getAlignmentView().getSelectionModel().deselect(row, j);
				}
			}
		}
		getAlignmentView().getSelectionModel().end();
	}

    private class SearchPanel extends JPanel implements KeyListener{
        private JTextField txtSearch = new JTextField("Enter search string");
		private ISequenceSearcher sequenceSearcher=new RegexpSequenceSearcher(new ArrayList<Sequence>());
		private JPanel panOptions = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 0));
		private JCheckBox chkSubstring = new JCheckBox("Substring");
		private ValidationLayerUI layerUI = new ValidationLayerUI();
		
		//private JLabel lblSearch = new JLabel("Search:");
		
        SearchPanel(){
            super();
            init();
        }
        
        private void init() {
            this.setLayout(new BorderLayout(0, 0));
            this.setBorder(null);
            this.add(new JLayer(txtSearch, layerUI), BorderLayout.CENTER);
			panOptions.setBorder(null);
			this.add(panOptions, BorderLayout.NORTH);
			txtSearch.addFocusListener(new FocusAdapter() {
				@Override
				public void focusGained(FocusEvent e) {
					txtSearch.selectAll();
				}
			});
            txtSearch.requestFocus();			
			txtSearch.addKeyListener(this);
			panOptions.add(chkSubstring);			
			chkSubstring.setBorder(null);
			chkSubstring.setSelected(true);
			chkSubstring.addItemListener(new ItemListener() {
				@Override
				public void itemStateChanged(ItemEvent e) {
					sequenceSearcher.setMatchingSubstring(chkSubstring.isSelected());
				}
			});
        }

        @Override
        public void keyTyped(KeyEvent e) {
        }

        @Override
        public void keyPressed(KeyEvent e) {
            
        }

        @Override
        public void keyReleased(KeyEvent e) {
            String searchString = txtSearch.getText().trim();
			try {
				getSequenceSearcher().setSearchString(searchString);
				layerUI.setValid(true);
				txtSearch.setToolTipText(null);
			} catch (ParseException | PatternSyntaxException | TokenMgrError ex) {
				layerUI.setValid(false);
				txtSearch.setToolTipText(ex.getMessage());
			} catch (Exception ex) {
				ex.printStackTrace();
			}
			
			if (e.getKeyCode()==KeyEvent.VK_ENTER) {
				int[] result = getSequenceSearcher().search();
				// set selected sequences
				JList list = getNameList();
				ListSelectionModel listModel = list.getSelectionModel();
				listModel.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
				listModel.setValueIsAdjusting(true);
				listModel.clearSelection();
				
				AlignmentSelectionModel alignmentSelection = getAlignmentView().getSelectionModel();
				alignmentSelection.begin();
				alignmentSelection.deselectAll();
				
				// select the results from the search
				for (int i=0; i<result.length; i++) {
					listModel.addSelectionInterval(result[i], result[i]);
					// set selected alignment areas
					List<Range<Integer>> sequenceHits = getSequenceSearcher().getSequenceHits().get(result[i]);
					for (Range<Integer> hit:sequenceHits) {
						alignmentSelection.select(new Rectangle(hit.getFrom(), result[i], hit.getTo()-hit.getFrom(), 1), true);
					}
				}
				alignmentSelection.end();
				listModel.setValueIsAdjusting(false);
			} else if (e.getKeyCode()== KeyEvent.VK_ESCAPE) { // clear selection
				getNameList().clearSelection();
				getAlignmentView().getSelectionModel().deselectAll();
			} 
        }

		/**
		 * @return the searcher
		 */
		public ISequenceSearcher getSequenceSearcher() {
			return sequenceSearcher;
		}

		/**
		 * @param searcher the searcher to set
		 */
		public void setSequenceSearcher(ISequenceSearcher searcher) {
			this.sequenceSearcher = searcher;
		}

    }
}
