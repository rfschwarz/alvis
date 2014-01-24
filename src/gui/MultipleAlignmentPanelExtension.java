/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui;

import com.general.gui.layers.ValidationLayerUI;
import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import de.biozentrum.bioinformatik.alignment.MultipleAlignmentPanel;
import de.biozentrum.bioinformatik.alignment.MultipleAlignmentView;
import de.biozentrum.bioinformatik.alignment.selection.AlignmentSelectionModel;
import de.biozentrum.bioinformatik.sequence.Sequence;
import de.biozentrum.bioinformatik.sequence.SequenceColorModel;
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
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import javax.swing.JCheckBox;
import javax.swing.JColorChooser;
import javax.swing.JComboBox;
import javax.swing.JFormattedTextField;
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

	@Override
	public void setAlignment(MultipleAlignment alignment) {
		super.setAlignment(alignment); 
		searchPanel.setSequenceSearcher(new SequenceSearcher(alignment.getSequences()));
		getNameList().getSelectionModel().setValueIsAdjusting(true);
		getNameList().getSelectionModel().clearSelection();
		getNameList().getSelectionModel().setValueIsAdjusting(false);
		getAlignmentView().getSelectionModel().deselectAll();
	}
	
    private class SearchPanel extends JPanel implements KeyListener{
        private JTextField txtSearch = new JTextField("Enter search string");
		private SequenceSearcher sequenceSearcher=new SequenceSearcher(new ArrayList<Sequence>());
		private JPanel panOptions = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 0));
		private JCheckBox chkSubstring = new JCheckBox("Substring");
		private JComboBox cmbTarget = new JComboBox(sequenceSearcher.TARGETS);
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
			cmbTarget.setEditable(false);
			cmbTarget.setBorder(null);
			panOptions.add(cmbTarget);
			cmbTarget.addItemListener(new ItemListener() {
				@Override
				public void itemStateChanged(ItemEvent e) {
					sequenceSearcher.setTarget((String)e.getItem());
				}
			});
			cmbTarget.setSelectedItem(sequenceSearcher.TARGET_ALL); // default is all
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
				getSequenceSearcher().setRegexp(searchString);
				layerUI.setValid(true);
			} catch (PatternSyntaxException ex) {
				layerUI.setValid(false);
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
				alignmentSelection.deselectAll();
				
				// select the results from the search
				for (int i=0; i<result.length; i++) {
					listModel.addSelectionInterval(result[i], result[i]);
					// set selected alignment areas
					List<Region> sequenceHits = getSequenceSearcher().getSequenceHits().get(result[i]);
					for (Region hit:sequenceHits) {
						alignmentSelection.select(new Rectangle(hit.from, result[i], hit.to-hit.from, 1), true);
					}
				}
				listModel.setValueIsAdjusting(false);
			} else if (e.getKeyCode()== KeyEvent.VK_ESCAPE) { // clear selection
				getNameList().clearSelection();
				getAlignmentView().getSelectionModel().deselectAll();
			} else if (e.getKeyCode() == KeyEvent.VK_PRINTSCREEN) { // janino test
				String text = txtSearch.getText();
				try{ 
					ExpressionEvaluator ev = new ExpressionEvaluator();
					ev.setExpressionType(boolean.class);
					ev.setParameters(new String[]{"c"}, new Class[] {Sequence.class});
					ev.cook(text);					
					layerUI.setValid(true);
					boolean[] result = new boolean[getAlignmentView().getAlignment().getSequenceCount()];
					for (int i=0;i<getAlignmentView().getAlignment().getSequenceCount();i++){
						char[] seq = getAlignmentView().getAlignment().getSequence(i).getAlignedSequence().toCharArray();
//						result[i] = ev.selected(seq);
					}
					System.out.println(result);
				} catch (CompileException ex) {
					layerUI.setValid(false);
				}
			}
        }

		/**
		 * @return the searcher
		 */
		public SequenceSearcher getSequenceSearcher() {
			return sequenceSearcher;
		}

		/**
		 * @param searcher the searcher to set
		 */
		public void setSequenceSearcher(SequenceSearcher searcher) {
			this.sequenceSearcher = searcher;
		}

    }

	private class Region {
		public int from=0;
		public int to=0;
		public Region(int from, int to) {
			this.from=from;
			this.to=to;
		}
	}

    private class SequenceSearcher {
        private Pattern pattern=null;
        private final List<Sequence> sequences;
		private String regexp="";
		private final List<List<Region>> sequenceHits; // list of lists of regions
		private boolean matchingSubstring=true;
		public final String TARGET_ALL="Name&Seq";
		public final String TARGET_NAME="Name only";
		public final String TARGET_SEQ="Seq only";
		public final String[] TARGETS={TARGET_ALL, TARGET_NAME, TARGET_SEQ};
		private String target=TARGET_ALL;
		
        public SequenceSearcher(List<Sequence> sequences){
            this.sequences = sequences;
			this.sequenceHits = new ArrayList<>(sequences.size());
        }
        
		private void compilePattern() throws PatternSyntaxException {
			this.pattern = Pattern.compile(regexp, Pattern.CASE_INSENSITIVE);
		}
		
        public int[] search() {
			boolean[] matches = new boolean[sequences.size()];
			int i = 0;
			int nMatches=0;
			this.sequenceHits.clear();
            for (Sequence s:sequences) {
				Matcher matcherName = pattern.matcher(s.getName());
				Matcher matcherSequence = pattern.matcher(s.getSequence());
				boolean nameMatches=false;
				boolean sequenceMatches=false;
				if (isMatchingSubstring()) {
					if (target==TARGET_ALL || target==TARGET_NAME) {
						nameMatches = matcherName.find();
					}
					if (target==TARGET_ALL || target==TARGET_SEQ) {
						sequenceMatches = matcherSequence.find();
					}
				} else {
					if (target==TARGET_ALL || target==TARGET_NAME) {
						nameMatches = matcherName.matches();
					}
					if (target==TARGET_ALL || target==TARGET_SEQ) {
						sequenceMatches = matcherSequence.matches();
					}
				}
				matches[i] = nameMatches || sequenceMatches;
				if (matches[i]) {
					nMatches++;
				}
				this.getSequenceHits().add(i, new ArrayList<Region>());				
				
				// now look where it matches
				if (sequenceMatches) { // can only happen if sequence was targeted
					Matcher matcherSequenceArea = pattern.matcher(s.getAlignedSequence());
					while(matcherSequenceArea.find()) {
						int start = matcherSequenceArea.start();
						int end = matcherSequenceArea.end();
						this.getSequenceHits().get(i).add(new Region(start,end));
					}
				}
				
				i++;
            }
			
			// translate array of boolean into array of matching indices
			int[] result = new int[nMatches];
			if (nMatches>0) {
				int k=0;
				for (int j=0;j<matches.length;j++){
					if (matches[j]) {
						result[k++]=j;
					}
				}	
			}
			return result;
        }

		/**
		 * @return the regexp
		 */
		public String getRegexp() {
			return regexp;
		}

		/**
		 * @param regexp the regexp to set
		 */
		public void setRegexp(String regexp) throws PatternSyntaxException{
			this.regexp = regexp;
			compilePattern();
		}

		/**
		 * @return the sequenceHits
		 */
		public List<List<Region>> getSequenceHits() {
			return sequenceHits;
		}

		/**
		 * @return the matchingSubstring
		 */
		public boolean isMatchingSubstring() {
			return matchingSubstring;
		}

		/**
		 * @param matchingSubstring the matchingSubstring to set
		 */
		public void setMatchingSubstring(boolean matchingSubstring) {
			this.matchingSubstring = matchingSubstring;
		}

		/**
		 * @return the target
		 */
		public String getTarget() {
			return target;
		}

		/**
		 * @param target the target to set
		 */
		public void setTarget(String target) {
			this.target = target;
		}
    }
}
