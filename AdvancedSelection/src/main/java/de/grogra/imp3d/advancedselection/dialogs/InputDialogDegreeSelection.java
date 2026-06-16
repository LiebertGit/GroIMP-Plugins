package de.grogra.imp3d.advancedselection.dialogs;

import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.*;

import de.grogra.util.Map;
import de.grogra.util.StringMap;
import de.grogra.imp3d.advancedselection.objects.Interval;
import de.grogra.pf.ui.Context;
import de.grogra.pf.ui.util.ComponentWrapperImpl;
import de.grogra.pf.ui.*;


/**
 * a gui that pops up after the polarSelect button is pressed to request parameters for the selection
 * @return an array of objects that contains three elements: 
 * a span of degree with start and end as a boolean to include nodes with a distance of zero
 */

public class InputDialogDegreeSelection {
	
	private static final String[] choicesAxis = {DialogTool.I18N.getString("X-Axis"), 
													DialogTool.I18N.getString("Y-Axis"), 
													DialogTool.I18N.getString("Z-Axis")};
	
	private JTextField startAngleField;
	private JTextField endAngleField;
	private JCheckBox checkBox;
	private JComboBox<String> axisSelection;

	private double startAngle;
	private double endAngle;
	private boolean zeroRadiusNodeIncluded;
	private int axisMask;
	private Panel panel;
	private JPanel swingPanel;

    /**
     * Show the dialog using GroIMP-native window creation (WindowSupport)
     * 
     * @param ctx GroIMP context for UI ownership and lifecycle
     * @return true if user confirmed, false if canceled or input invalid
     */
	private void buildSwingPanel () {
	    this.swingPanel = new JPanel (new GridBagLayout());
	    GridBagConstraints gbc = new GridBagConstraints();
	    gbc.insets = new Insets(5, 5, 5, 5);
	    gbc.fill = GridBagConstraints.NONE;
	    gbc.anchor = GridBagConstraints.WEST;

	    // Text fields with shorter preferred size
	    startAngleField = new JTextField(3); 
	    endAngleField = new JTextField(3);   

	    checkBox = new JCheckBox();  
	    axisSelection = new JComboBox<>(choicesAxis);
	    axisSelection.setSelectedIndex(2); // Default to Z-Axis
	    axisSelection.setPreferredSize(new Dimension(80, axisSelection.getPreferredSize().height));

	    // Row 0: Start angle
	    gbc.gridx = 0;
	    gbc.gridy = 0;
	    gbc.gridwidth = 1;
	    gbc.weightx = 0;
	    swingPanel.add(new JLabel(DialogTool.I18N.getString("degreeStartAngle")), gbc);

	    gbc.gridx = 1;
	    gbc.weightx = 0.1;
	    gbc.fill = GridBagConstraints.HORIZONTAL;
	    swingPanel.add(startAngleField, gbc);

	    // Row 1: End angle
	    gbc.gridx = 0;
	    gbc.gridy = 1;
	    gbc.weightx = 0;
	    gbc.fill = GridBagConstraints.NONE;
	    swingPanel.add(new JLabel(DialogTool.I18N.getString("degreeEndAngle")), gbc);

	    gbc.gridx = 1;
	    gbc.weightx = 0.1;
	    gbc.fill = GridBagConstraints.HORIZONTAL;
	    swingPanel.add(endAngleField, gbc);

	    // Row 2: Axis selection
	    gbc.gridx = 0;
	    gbc.gridy = 2;
	    gbc.weightx = 0;
	    gbc.fill = GridBagConstraints.NONE;
	    swingPanel.add(new JLabel(DialogTool.I18N.getString("degreeAxisRotation")), gbc);

	    gbc.gridx = 1;
	    gbc.weightx = 0.1;
	    gbc.fill = GridBagConstraints.HORIZONTAL;
	    swingPanel.add(axisSelection, gbc);

	    // Row 3: Checkbox label
	    gbc.gridx = 0;
	    gbc.gridy = 3;
	    gbc.weightx = 0;
	    gbc.fill = GridBagConstraints.NONE;
	    swingPanel.add(new JLabel(DialogTool.I18N.getString("degreeSelectionCheckbox")), gbc);

	    // Row 3: Checkbox itself aligned with text fields
	    gbc.gridx = 1;
	    gbc.weightx = 0.1;
	    gbc.anchor = GridBagConstraints.CENTER;
	    swingPanel.add(checkBox, gbc);
	    
	}


	
	public void wrapPanel(Context ctx, Map params) {
	    if (params == null) {
	        params = new StringMap();
	        ((StringMap) params).put("context", ctx);
	    }

	    UIToolkit ui = UIToolkit.get(ctx);
	    Panel p = ui.createPanel(ctx, null, params);

	    // Wrap swingPanel with ComponentWrapper
	    ComponentWrapper wrapper = new ComponentWrapperImpl(this.swingPanel, null);
	    p.setContent(wrapper);

	    this.panel = p;		
	}
	
	
	//store user's input into variables
	public boolean getInput(Context ctx, Map params) {
		
		buildSwingPanel();
		wrapPanel(ctx,params);
		if(!DialogTool.showInputDialog("titleInputPanelDegreeSelection", this.panel)) {
			return false;
		}

		try {
				startAngle = Double.parseDouble(startAngleField.getText());
				endAngle = Double.parseDouble(endAngleField.getText());
				if ( this.startAngle < 0 || this.endAngle < 0 ) {
					//DialogTool.handleException("errorInvalidNumberValue", "labelInvalidNumberValue");
					this.startAngle -= 360;
					this.endAngle -= 360;
				}
				if ( startAngle >= endAngle ) {
					return DialogTool.handleException("errorIntervalBoundaries", DialogTool.I18N.getString("labelErrorIntervalBoundaries"));
				}
				
		} catch (NumberFormatException nfe) {
				return DialogTool.handleException("errorNumber",DialogTool.I18N.getString("labelErrorNumber"));
		}
		if(axisSelection.getSelectedItem() == null) {
			return DialogTool.handleException("errorComboBoxNullItem", DialogTool.I18N.getString("labelErrorComboBoxNullItem"));
		}
		String axisString = (String) axisSelection.getSelectedItem();
		if (axisString.equals("X-Axis")) {
			axisMask = Interval.X_AXIS;
		} else if (axisString.equals("Y-Axis")) {
			axisMask = Interval.Y_AXIS; 
		} else if (axisString.equals("Z-Axis")) {
			axisMask = Interval.Z_AXIS;
		} else {
			System.err.println(axisString);
			return DialogTool.handleException("errorAxisSelection", DialogTool.I18N.getString("labelErrorAxisSelection"));
		}
		
		zeroRadiusNodeIncluded = checkBox.isSelected();
		return true;
	}
	
	//getters
	public double getStartAngle() {	
		return startAngle;
	}
	
	public double getEndAngle() {
		return endAngle;
	}
	
	public boolean isZeroRadiusNodeIncluded () {
		return zeroRadiusNodeIncluded;
	}
	public int getAxisMask () {
		return axisMask;
	}
}

