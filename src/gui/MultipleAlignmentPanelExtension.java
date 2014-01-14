/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui;

import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import de.biozentrum.bioinformatik.alignment.MultipleAlignmentPanel;
import de.biozentrum.bioinformatik.alignment.MultipleAlignmentView;
import de.biozentrum.bioinformatik.alignment.events.AlignmentChangedEvent;
import de.biozentrum.bioinformatik.alignment.events.AlignmentListener;
import de.biozentrum.bioinformatik.alignment.events.AlignmentStructureChangedEvent;
import de.biozentrum.bioinformatik.alignment.selection.AlignmentSelectionModel;
import de.biozentrum.bioinformatik.sequence.Sequence;
import de.biozentrum.bioinformatik.sequence.SequenceColorModel;
import de.biozentrum.bioinformatik.sequence.selection.SequenceSelectionModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import javax.swing.JColorChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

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
	}
	
    private class SearchPanel extends JPanel implements KeyListener{
        private JTextField txtSearch = new JTextField();
		private SequenceSearcher sequenceSearcher=null;
		
        SearchPanel(){
            super();
            init();
        }
        
        private void init() {
            this.setLayout(new BorderLayout());
            this.setBorder(null);
            this.add(new JLabel("Search:"), BorderLayout.NORTH);
            this.add(txtSearch, BorderLayout.CENTER);
            txtSearch.addKeyListener(this);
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
				if (txtSearch.getBackground().equals(Color.RED)) {
					txtSearch.setBackground(Color.WHITE);
				}
			} catch (PatternSyntaxException ex) {
				txtSearch.setBackground(Color.RED);
			}
			
			if (e.getKeyCode()==KeyEvent.VK_ENTER) {
				boolean[] result=null;
				result = getSequenceSearcher().search();
				// set selected sequences
				ListSelectionModel sequenceSelection = getAlignmentView().getSequenceSelectionModel();
				sequenceSelection.clearSelection();
				sequenceSelection.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
				AlignmentSelectionModel alignmentSelection = getAlignmentView().getSelectionModel();
				alignmentSelection.deselectAll();
				
				// select the results from the search
				for (int i=0; i<result.length; i++) {
					if (result[i]) {
						sequenceSelection.addSelectionInterval(i, i);
						// set selected alignment areas
						List<Region> sequenceHits = getSequenceSearcher().getSequenceHits().get(i);
						for (Region hit:sequenceHits) {
							alignmentSelection.select(new Rectangle(hit.from, i, hit.to-hit.from, 1), true);
						}
					}
				}
				
				//alignmentSelection.select(WIDTH, WIDTH, true);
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
		
        public SequenceSearcher(List<Sequence> sequences){
            this.sequences = sequences;
			this.sequenceHits = new ArrayList<>(sequences.size());
        }
        
		private void compilePattern() throws PatternSyntaxException {
			this.pattern = Pattern.compile(regexp, Pattern.CASE_INSENSITIVE);
		}
		
        public boolean[] search() {
			boolean[] matches = new boolean[sequences.size()];
			int i = 0;
            for (Sequence s:sequences) {
				Matcher matcherName = pattern.matcher(s.getName());
				Matcher matcherSequence = pattern.matcher(s.getSequence());
				boolean nameMatches = matcherName.find();
				boolean sequenceMatches = matcherSequence.find();
				
				matches[i] = nameMatches || sequenceMatches;
				this.getSequenceHits().add(i, new ArrayList<Region>());				
				
				// now look where it matches
				if (sequenceMatches) {
					Matcher matcherSequenceArea = pattern.matcher(s.getAlignedSequence());
					while(matcherSequenceArea.find()) {
						int start = matcherSequenceArea.start();
						int end = matcherSequenceArea.end();
						this.getSequenceHits().get(i).add(new Region(start,end));
					}
				}
				
				i++;
            }
			return matches;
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
    }
}
