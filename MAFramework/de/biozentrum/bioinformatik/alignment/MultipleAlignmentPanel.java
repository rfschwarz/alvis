package de.biozentrum.bioinformatik.alignment;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseWheelListener;

import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.ListModel;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;

import de.biozentrum.bioinformatik.alignment.AlignmentEditor.EditorMode;
import de.biozentrum.bioinformatik.alignment.events.AlignmentChangedEvent;
import de.biozentrum.bioinformatik.alignment.events.AlignmentListener;
import de.biozentrum.bioinformatik.alignment.events.AlignmentStructureChangedEvent;
import de.biozentrum.bioinformatik.alignment.visibility.SequenceVisibilityModel;

public class MultipleAlignmentPanel extends JPanel {
	
	private NameModel nameModel;
	private JScrollPane alignmentScroll;
	private SequenceNameList nameList;
	private MultipleAlignmentView alignmentView;
	private SequenceVisibilityModel visibilityModel;
	
	public MultipleAlignmentPanel() {
		nameModel = new NameModel();
		nameList = new SequenceNameList( nameModel );
		
		JScrollPane nameScroll = new JScrollPane( nameList );
		nameScroll.setHorizontalScrollBarPolicy( JScrollPane.HORIZONTAL_SCROLLBAR_NEVER );
		nameScroll.setVerticalScrollBarPolicy( JScrollPane.VERTICAL_SCROLLBAR_NEVER );
		
		alignmentView = new MultipleAlignmentView();
		nameList.setSelectionModel( alignmentView.getSequenceSelectionModel());
		
		
		alignmentScroll = new JScrollPane( alignmentView );
		alignmentScroll.getVerticalScrollBar().setModel( nameScroll.getVerticalScrollBar().getModel() );
		alignmentScroll.setHorizontalScrollBarPolicy( JScrollPane.HORIZONTAL_SCROLLBAR_NEVER );
		alignmentScroll.setVerticalScrollBarPolicy( JScrollPane.VERTICAL_SCROLLBAR_NEVER );

		JScrollBar horizontalSequenceBar = alignmentScroll.getHorizontalScrollBar();
		JScrollBar verticalSequenceBar = alignmentScroll.getVerticalScrollBar();
		
		JPanel alignmentPanel = new JPanel();
		alignmentPanel.setLayout( new BorderLayout() );
		alignmentPanel.add( horizontalSequenceBar, BorderLayout.NORTH);
		alignmentPanel.add( alignmentScroll, BorderLayout.CENTER );
		
		
		JScrollPane headerPane = new JScrollPane( alignmentView.getLogoView() );
		headerPane.setHorizontalScrollBarPolicy( JScrollPane.HORIZONTAL_SCROLLBAR_NEVER );
		headerPane.setVerticalScrollBarPolicy( JScrollPane.VERTICAL_SCROLLBAR_NEVER );
		headerPane.getHorizontalScrollBar().setModel( horizontalSequenceBar.getModel() );
		headerPane.setBorder(null);
		
		int scrollBarWidth = (int) verticalSequenceBar.getPreferredSize().getWidth();
		
		
		JPanel scrollSpacer = new JPanel();
		scrollSpacer.setBackground( Color.WHITE );
		scrollSpacer.setPreferredSize( new Dimension( scrollBarWidth, 10 ));
		JPanel headerView = new JPanel();
		headerView.setLayout( new BorderLayout() );
		headerView.add( headerPane, BorderLayout.CENTER );
		headerView.add( scrollSpacer, BorderLayout.EAST );
		
		JPanel verticalScrollBarWrapper = new JPanel();
		JPanel cornerView = new JPanel();
		cornerView.setBackground( Color.WHITE );
		cornerView.setPreferredSize( new Dimension( scrollBarWidth, scrollBarWidth ));
		
		verticalScrollBarWrapper.setLayout( new BorderLayout() );
		verticalScrollBarWrapper.add( cornerView, BorderLayout.NORTH);
		verticalScrollBarWrapper.add( verticalSequenceBar, BorderLayout.CENTER);
		
		JPanel alignmentScroller = new JPanel();
		alignmentScroller.setLayout( new BorderLayout() );
		alignmentScroller.add( headerView , BorderLayout.NORTH );
		alignmentScroller.add( alignmentPanel, BorderLayout.CENTER );
		//alignmentScroller.add( horizontalSequenceBar, BorderLayout.SOUTH );
		alignmentScroller.add( verticalScrollBarWrapper, BorderLayout.EAST );
	
		JPanel leftPanel = new JPanel();
		leftPanel.setLayout( new BorderLayout() );
		leftPanel.add( nameScroll.getHorizontalScrollBar(), BorderLayout.NORTH );
		leftPanel.add( nameScroll, BorderLayout.CENTER );
		
		JPanel spacer = new JPanel();
		spacer.setPreferredSize( new Dimension( 0,30 ) );
		spacer.setBackground( Color.WHITE );
		
		JPanel namesScroller = new JPanel();
		namesScroller.setLayout( new BorderLayout() );
		namesScroller.add( spacer, BorderLayout.NORTH );
		namesScroller.add( leftPanel, BorderLayout.CENTER );
		
		
		JSplitPane split = new JSplitPane( JSplitPane.HORIZONTAL_SPLIT );
		split.add( namesScroller, SwingConstants.LEFT );
		split.add( alignmentScroller, SwingConstants.RIGHT );
		split.setDividerLocation(200);
		split.setResizeWeight(0.0);
		
		setLayout( new BorderLayout() );	
		add( split, BorderLayout.CENTER );
		
		setFont( new Font("d",Font.BOLD, 12) );
	}
	
	public void setFont( Font font ) {
		super.setFont( font );
		if ( alignmentView != null )
			alignmentView.setFont( font );
		if ( nameList != null )
			nameList.setFont( font );
	}
	
	public JList getNameList() {
		return nameList;
	}
	
	public void addMouseWheelListener( MouseWheelListener listener ) {
		super.addMouseWheelListener( listener );
		alignmentScroll.getViewport().addMouseWheelListener( listener );
	}
	
	public void removeMouseWheelListener( MouseWheelListener listener ) {
		super.removeMouseWheelListener( listener );
		alignmentScroll.getViewport().removeMouseWheelListener( listener );
	}
	
	public MultipleAlignmentView getAlignmentView() {
		return alignmentView;
	}
	
	public void setAlignment( MultipleAlignment alignment ) {
		((NameModel)nameList.getModel()).setModel( alignment );
		alignmentView.setAlignment( alignment );
		visibilityModel = new SequenceVisibilityModel( alignment );
		alignmentView.setVisibilityModel( visibilityModel );
	}
	
	public void showSelectedSequences() {
		ListSelectionModel selectionModel = alignmentView.getSequenceSelectionModel();
		for ( int i = 0; i < alignmentView.getAlignment().getSequenceCount(); i++ ) {
			if ( selectionModel.isSelectedIndex( i ) )
				visibilityModel.show( i, i );
		}
	}
	
	public void hideSelectedSequences() {
		ListSelectionModel selectionModel = alignmentView.getSequenceSelectionModel();
		for ( int i = 0; i < alignmentView.getAlignment().getSequenceCount(); i++ ) {
			if ( selectionModel.isSelectedIndex( i ) )
				visibilityModel.hide( i, i );
		}
	}
	
	private class NameModel extends DefaultListModel implements AlignmentListener {
		private MultipleAlignment model;
		
		public void setModel( MultipleAlignment model ) {
			this.model = model;
			model.addAlignmentListener( this);
			fireContentsChanged( this, 0, model.getLength() );
		}
		
		public int getSize() {
			if (model == null)
				return 0;
			return model.rows();
		}
 
		public Object getElementAt(int index) {
			return model.getSequence(index).getName();
		}

		public void alignmentChanged(AlignmentChangedEvent e) {
			// TODO Auto-generated method stub
			
		}

		public void alignmentStructureChanged(AlignmentStructureChangedEvent e) {
			fireContentsChanged( this, 0, model.getLength() );
		}

	}
	
	private class SequenceNameList extends JList {
		public SequenceNameList( ListModel model ) {
			super( model );
		}
		
		public void setFont( Font font ) {
			super.setFont( font );
			this.setFixedCellHeight( RenderUtils.pixelSizeForFont( font ) + 5 );
		}
	}
}
