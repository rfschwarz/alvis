/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package alvis;

/**
 *
 * @author Roland Schwarz <rfs32@cam.ac.uk>
 */
public final class AlvisSettings {
	String pathToJRI;

	public AlvisSettings() {
	}

	public AlvisSettings(AlvisSettings settings){
		setAll(settings);
	}
	

	public void setAll(AlvisSettings settings){
		this.pathToJRI = settings.getPathToJRI();
	}
	/**
	 * @return the pathToJRI
	 */
	public String getPathToJRI() {
		return pathToJRI;
	}

	/**
	 * @param pathToJRI the pathToJRI to set
	 */
	public void setPathToJRI(String pathToJRI) {
		this.pathToJRI = pathToJRI;
	}
	
}
