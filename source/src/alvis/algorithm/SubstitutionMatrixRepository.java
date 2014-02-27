/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package alvis.algorithm;

import alvis.AlvisDataModel;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import org.biojava.bio.BioException;
import org.biojava.bio.alignment.SubstitutionMatrix;
import org.biojava.bio.seq.DNATools;
import org.biojava.bio.seq.ProteinTools;
import org.biojava.bio.seq.RNATools;
import org.biojava.bio.symbol.FiniteAlphabet;

/**
 *
 * @author Roland Schwarz <rfs32@cam.ac.uk>
 */
public class SubstitutionMatrixRepository {

	private static final String PREFIX = "/res/subsmat/";
	private static final String NAME_LIST = "matrix_ids";
	private static final List<SubstitutionMatrix> matrices = new ArrayList<>();
	private static SubstitutionMatrix defaultAmino;
	private static SubstitutionMatrix defaultNucl;

	static {
		try {
			loadMatrices();
		} catch (IOException | BioException ex) {
			ex.printStackTrace();
		}
	}

	private SubstitutionMatrixRepository() {}
	public static void init(){} // to force loading if desired
	
	private static void loadMatrices() throws IOException, BioException {
		URL listURL = SubstitutionMatrixRepository.class.getResource(PREFIX + NAME_LIST);
		BufferedReader input = new BufferedReader(new InputStreamReader(listURL.openStream()));
		String inputLine;
		while ((inputLine = input.readLine()) != null) {
			URL matrixURL = SubstitutionMatrixRepository.class.getResource(PREFIX + inputLine);
			BufferedReader matrixReader = new BufferedReader(new InputStreamReader(matrixURL.openStream()));
			StringBuilder stringMatrix = new StringBuilder("");
			while (matrixReader.ready()) {
				stringMatrix.append(matrixReader.readLine());
				stringMatrix.append("\n");
			}
			matrixReader.close();
			String mat = stringMatrix.toString();
			FiniteAlphabet alpha;
			if (inputLine.startsWith("NUC")) {
				alpha = DNATools.getDNA();
			} else {
				alpha = ProteinTools.getAlphabet();
			}
			SubstitutionMatrix matrix = new SubstitutionMatrix(alpha, mat, inputLine);
			if (matrix.getName().startsWith("BLOSUM65")) {
				defaultAmino = matrix;
			} else if (matrix.getName().startsWith("NUC.4.4")) {
				defaultNucl = matrix;
			}
			matrices.add(matrix);
		}
	}

	public static List<SubstitutionMatrix> getSubstitutionMatrices(AlvisDataModel.AlignmentType type) {
		List<SubstitutionMatrix> subList = new ArrayList<>();
		FiniteAlphabet testAlpha = null;
		if (type.equals(AlvisDataModel.AlignmentType.AminoAcid)) {
			testAlpha = ProteinTools.getAlphabet();
		} else if (type.equals(AlvisDataModel.AlignmentType.DNA)) {
			testAlpha = DNATools.getDNA();
		} else if (type.equals(AlvisDataModel.AlignmentType.RNA)) {
			testAlpha = RNATools.getRNA();
		}

		if (testAlpha != null) {
			for (SubstitutionMatrix sm : matrices) {
				if (sm.getAlphabet().equals(testAlpha)) {
					subList.add(sm);
				}
			}
		}
		return subList;
	}

	public static SubstitutionMatrix getDefaultSubstitutionMatrix(AlvisDataModel.AlignmentType type) {
		if (type.equals(AlvisDataModel.AlignmentType.AminoAcid)) {
			return defaultAmino;
		} else if (type.equals(AlvisDataModel.AlignmentType.DNA)) {
			return defaultNucl;
		} else {
			return null;
		}
	}

}
