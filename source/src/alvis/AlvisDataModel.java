/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package alvis;

import alvis.algorithms.FisherScoring.FisherScoresMatrix;
import cern.colt.matrix.tdouble.DoubleMatrix2D;
import cern.colt.matrix.tdouble.algo.decomposition.DenseDoubleSingularValueDecomposition;
import com.general.containerModel.impl.MapDefaultValueDecorator;
import com.general.containerModel.impl.MapListenerDecorator;
import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import de.biozentrum.bioinformatik.sequence.Sequence;
import gui.sequencebundle.SequenceBundleColorModel;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import org.biojava.bio.alignment.Alignment;
import org.biojava.bio.dp.ProfileHMM;

/**
 *
 * @author rfs
 */
public final class AlvisDataModel implements Serializable {
    public static String PROPERTY_ALIGNMENT="alignment";
	public static String PROPERTY_SEQUENCE_GROUPS="sequenceGroups";
	public static String PROPERTY_COLOR_MODEL="groupColors";
	public static String PROPERTY_PROFILE_HMM="profileHMM";
	public static String PROPERTY_FISHER_SCORES="fisherScores";
	public static String PROPERTY_FISHER_KERNEL="fisherKernel";
	public static String PROPERTY_FISHER_KERNEL_SVD="fisherKernelSVD";
	
	
    public static final char GAP_CHAR = '-';
	private transient Alignment bjAlignment;
    private MultipleAlignment alignment;
    private transient PropertyChangeSupport pcs = new PropertyChangeSupport(this);
	private final Map<Sequence, Integer> sequenceGroups;
	private final static long serialVersionUID=1L;
	private SequenceBundleColorModel colorModel;
	private ProfileHMM profileHMM;
	private FisherScoresMatrix fisherScores;
	private DoubleMatrix2D fisherKernel;
	DenseDoubleSingularValueDecomposition fisherKernelSVD;
	
    public AlvisDataModel() {
		colorModel = new SequenceBundleColorModel();
		sequenceGroups = new MapDefaultValueDecorator<>(new HashMap<Sequence, Integer>(), 0);
    }
	
    public void addPropertyChangeListener(PropertyChangeListener listener) {
		this.pcs.addPropertyChangeListener(listener);
    }
	
    public void addPropertyChangeListener(String property, PropertyChangeListener listener) {
         this.pcs.addPropertyChangeListener(property, listener);
    }

    public void removePropertyChangeListener(PropertyChangeListener listener) {
         this.pcs.removePropertyChangeListener(listener);
    }    

    /**
     * @return the bjAlignment
     */
    public Alignment getBjAlignment() {
        return bjAlignment;
    }

    /**
     * @param bjAlignment the bjAlignment to set
     */
    public void setBjAlignment(Alignment bjAlignment) {
        this.bjAlignment = bjAlignment;
    }

    /**
     * @return the bzAlignment
     */
    public MultipleAlignment getAlignment() {
        return alignment;
    }

    /**
     * @param newAlignment the alignment to set
     */
    public void setAlignment(MultipleAlignment newAlignment) {
		MultipleAlignment oldAlignment = this.alignment;
		this.alignment=newAlignment;
		MapListenerDecorator.getInstance(sequenceGroups).clear();
        this.pcs.firePropertyChange(PROPERTY_ALIGNMENT, oldAlignment, newAlignment);
    }

	/**
	 * @return the sequenceGroupMap
	 */
	public Map<Sequence, Integer> getSequenceGroups() {
		return sequenceGroups;
	}

	private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
		pcs = new PropertyChangeSupport(this);
    }	

	/**
	 * @return the groupColors
	 */
	public SequenceBundleColorModel getColorModel() {
		return colorModel;
	}

	/**
	 * @param colorModel
	 */
	public void setColorModel(SequenceBundleColorModel colorModel) {
		SequenceBundleColorModel oldval = this.colorModel;
		if (!oldval.equals(colorModel)) {
			this.colorModel = colorModel;
			this.pcs.firePropertyChange(PROPERTY_COLOR_MODEL, oldval, this.colorModel);
		}
	}
	
	public static AlvisDataModel load(File file) throws IOException, ClassNotFoundException {
		FileInputStream fis = new FileInputStream(file);
		ObjectInputStream ois = new ObjectInputStream(fis);
		AlvisDataModel loadedModel = (AlvisDataModel)ois.readObject();
		ois.close();
		fis.close();
		return loadedModel;
	}

	/**
	 * @return the profileHMM
	 */
	public ProfileHMM getProfileHMM() {
		return profileHMM;
	}

	/**
	 * @param profileHMM the profileHMM to set
	 */
	public void setProfileHMM(ProfileHMM profileHMM) {
		ProfileHMM oldval = this.profileHMM;
		if (oldval==null || !oldval.equals(profileHMM)) {
			this.profileHMM = profileHMM;			
			this.pcs.firePropertyChange(PROPERTY_PROFILE_HMM, oldval, this.profileHMM);
		}
	}

	/**
	 * @return the fisherScores
	 */
	public FisherScoresMatrix getFisherScores() {
		return fisherScores;
	}

	/**
	 * @param fisherScores the fisherScores to set
	 */
	public void setFisherScores(FisherScoresMatrix fisherScores) {
		DoubleMatrix2D oldval=this.fisherScores;
		this.fisherScores = fisherScores;
		this.pcs.firePropertyChange(PROPERTY_FISHER_SCORES, oldval, this.fisherScores);
	}

	/**
	 * @return the fisherScores
	 */
	public DoubleMatrix2D getFisherKernel() {
		return fisherKernel;
	}

	/**
	 * @param fisherScores the fisherScores to set
	 */
	public void setFisherKernel(DoubleMatrix2D fisherKernel) {
		DoubleMatrix2D oldval=this.fisherKernel;
		this.fisherKernel = fisherKernel;
		this.pcs.firePropertyChange(PROPERTY_FISHER_KERNEL, oldval, this.fisherKernel);
	}

	/**
	 * @return the fisherKernelSVD
	 */
	public DenseDoubleSingularValueDecomposition getFisherKernelSVD() {
		return fisherKernelSVD;
	}

	/**
	 * @param fisherKernelSVD the fisherKernelSVD to set
	 */
	public void setFisherKernelSVD(DenseDoubleSingularValueDecomposition fisherKernelSVD) {
		DenseDoubleSingularValueDecomposition oldval = this.fisherKernelSVD;
		this.fisherKernelSVD = fisherKernelSVD;
		this.pcs.firePropertyChange(PROPERTY_FISHER_KERNEL_SVD, oldval, this.fisherKernel);
	}

}
