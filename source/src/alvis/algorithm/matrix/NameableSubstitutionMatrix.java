/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package alvis.algorithm.matrix;

import com.general.containerModel.Nameable;
import de.biozentrum.bioinformatik.sequence.SequenceAlphabet;
import java.io.File;
import java.io.IOException;

/**
 *
 * @author Roland Schwarz <roland@schwarzlab.de>
 */
public class NameableSubstitutionMatrix extends SubstitutionMatrix implements Nameable {

	public NameableSubstitutionMatrix(SequenceAlphabet alpha, File matrixFile) throws NumberFormatException, IOException {
		super(alpha, matrixFile);
	}

	public NameableSubstitutionMatrix(SequenceAlphabet alpha, String matrixString, String name) throws NumberFormatException, IOException {
		super(alpha, matrixString, name);
	}

	public NameableSubstitutionMatrix(SequenceAlphabet alpha, short match, short replace) {
		super(alpha, match, replace);
	}
}
