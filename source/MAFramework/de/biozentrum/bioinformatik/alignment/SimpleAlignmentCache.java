/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package de.biozentrum.bioinformatik.alignment;

import de.biozentrum.bioinformatik.alignment.events.AlignmentChangedEvent;
import de.biozentrum.bioinformatik.alignment.events.AlignmentListener;
import de.biozentrum.bioinformatik.alignment.events.AlignmentStructureChangedEvent;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serializable;

/**
 *
 * @author Roland Schwarz (rfs32@cam.ac.uk)
 */
public class SimpleAlignmentCache implements IAlignmentCachingStrategy, AlignmentListener, Serializable{
    private MultipleAlignment alignment;
    private transient char[][] columnCache;
    private static final long serialVersionUID=1L;
	
    public SimpleAlignmentCache() {}
    
    public SimpleAlignmentCache(MultipleAlignment alignment) {
        register(alignment);
    }

	private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
		rebuildCache();
    }
	
    @Override
    public char[] columnAt(int position) {
        return this.columnCache[position];
        //return this.cache[][position];
    }

    @Override
    public void register(MultipleAlignment alignment) {
        this.alignment = alignment;
        this.alignment.addAlignmentListener(this);
        rebuildCache();
    }
    
    protected void rebuildCache() {
        this.columnCache = new char[alignment.getLength()][alignment.getSequenceCount()];
        
        for (int i=0;i<alignment.getSequenceCount();i++) {
            char[] row = alignment.getSequence(i).getAlignedSequence().toCharArray();
            for (int j=0;j<row.length;j++) {
                this.columnCache[j][i]=row[j];
            }
        }
    }

    @Override
    public void alignmentChanged(AlignmentChangedEvent e) {
        rebuildCache();
    }

    @Override
    public void alignmentStructureChanged(AlignmentStructureChangedEvent e) {
        rebuildCache();
    }
    
}
