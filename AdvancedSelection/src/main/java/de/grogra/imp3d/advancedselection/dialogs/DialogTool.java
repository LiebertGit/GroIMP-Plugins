package de.grogra.imp3d.advancedselection.dialogs;

import javax.swing.JLabel;
import javax.swing.JPanel;

import de.grogra.pf.ui.Context;
import de.grogra.pf.ui.Panel;
import de.grogra.pf.ui.UIToolkit;
import de.grogra.pf.ui.Window;
import de.grogra.pf.ui.Workbench;
import de.grogra.util.I18NBundle;
import de.grogra.util.Map;

public class DialogTool {

	//I18NBundle is used for translation purposes (see Ressources.properties)
	public static final I18NBundle I18N = I18NBundle.getInstance(DialogTool.class);
	
	private static int showDialog(String titleKey, Panel panel, int windowType) {
		
		return Workbench.current().getWindow().showDialog(
				I18N.getString(titleKey), 
				panel.getComponent(),
				windowType);

	}
	
	
	
	protected static void showMessageDialog(String titleKey, Panel panel) {
		
		DialogTool.showDialog(titleKey, panel, Window.RESIZABLE_PLAIN_MESSAGE);
	}
	
	
	public static boolean showInputDialog(String titleKey, Panel panel) {
		
		int result = DialogTool.showDialog(titleKey, panel, Window.RESIZABLE_OK_CANCEL_MESSAGE);
		return result == Window.YES_OK_RESULT;
	}
	
	//error management
	//if it doesnt work, the string has to be put in the Resources.property file in
	//src/main/resources
	public static boolean handleException (String output, String label) {
		
		JPanel error = new JPanel();
		JLabel errorLabel = new JLabel(I18N.getString(label));
		error.add(errorLabel);
		
		Workbench.current().getWindow().showDialog(
			I18N.getString(output), 
			error,
			Window.RESIZABLE_PLAIN_MESSAGE);
		
		return false;
	}
}
