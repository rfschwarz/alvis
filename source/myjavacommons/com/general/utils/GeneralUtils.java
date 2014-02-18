/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package com.general.utils;

import java.util.Collection;
import javax.swing.JList;
import javax.swing.ListSelectionModel;

/**
 *
 * @author Roland Schwarz (rfs32@cam.ac.uk)
 */
public class GeneralUtils {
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
	
	public static double sum(double[] in) {
		double retval=0;
		for (double i:in){
			retval += i;
		}
		return retval;
	}
	
	public static int sum(int[] in) {
		int retval=0;
		for (int i:in){
			retval += i;
		}
		return retval;
	}

	public static Double sum(Double[] in) {
		double retval=0;
		for (double i:in){
			retval += i;
		}
		return retval;
	}
	
	public static Integer sum(Integer[] in) {
		int retval=0;
		for (int i:in){
			retval += i;
		}
		return retval;
	}
	
	public static int[] range(int from, int to) {
		return range(from, to, 1);
	}
	public static int[] range(int from, int to, int stepsize) {
		int length = Math.abs(to-from);
		int[] retval = new int[length];
		int value=from;
		for (int count=0;count<length;count++){
			retval[count]=value;
			value+=stepsize;
		}
		return retval;
	}

	public static int cumsum(int in){
		int sum=0;
		for (int i=1;i<=in;i++){
			sum+=i;
		}
		return sum;
	}
	
	public static float[] doubleArrayToFloat(double[] in){
		float[] retval = new float[in.length];
		for (int i=0;i<in.length;i++){
			retval[i]=(float)in[i];
		}
		return retval;
	}
}
