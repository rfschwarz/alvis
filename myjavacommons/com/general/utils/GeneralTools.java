/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package com.general.utils;

import javax.swing.JList;
import javax.swing.ListSelectionModel;

/**
 *
 * @author rfs
 */
public class GeneralTools {
	public static int[] getSelectedIndices(ListSelectionModel sm){
		// this code is stolen from Oracle JDK 7 JList.getSelectedIndices
        int iMin = sm.getMinSelectionIndex();
        int iMax = sm.getMaxSelectionIndex();

        if ((iMin < 0) || (iMax < 0)) {
            return new int[0];
        }

        int[] rvTmp = new int[1+ (iMax - iMin)];
        int n = 0;
        for(int i = iMin; i <= iMax; i++) {
            if (sm.isSelectedIndex(i)) {
                rvTmp[n++] = i;
            }
        }
        int[] rv = new int[n];
        System.arraycopy(rvTmp, 0, rv, 0, n);
        return rv;
	}
	
	public static int[] whichTrue(boolean[] in) {
		// translate array of boolean into array of matching indices
		int nMatches=0;
		for (int i=0;i<in.length;i++){
			if (in[i]) nMatches++;
		}
		
		int[] result = new int[nMatches];
		if (nMatches>0) {
			int k=0;
			for (int j=0;j<in.length;j++){
				if (in[j]) {
					result[k++]=j;
				}
			}	
		}
		return result;
	}
}
