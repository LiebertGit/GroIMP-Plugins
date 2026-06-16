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
 * Dialog for specifying an interval on an axis for selection.
 */
public class InputDialogAxisIntervalSelection {

    private static final String[] choicesAxis = {
        DialogTool.I18N.getString("X-Axis"),
        DialogTool.I18N.getString("Y-Axis"),
        DialogTool.I18N.getString("Z-Axis")
    };

    private JTextField startIntervalField;
    private JTextField endIntervalField;
    private JComboBox<String> axisSelection;

    private double start = Double.MAX_VALUE;
    private double end = Double.MIN_VALUE;
    private int axisMask = -1;

    private JPanel swingPanel;
    private Panel panel;

    private void buildSwingPanel() {
    	
        swingPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        
        startIntervalField = new JTextField(3);
        startIntervalField.setPreferredSize(new Dimension(50, startIntervalField.getPreferredSize().height));

        endIntervalField = new JTextField(3);
        endIntervalField.setPreferredSize(new Dimension(50, endIntervalField.getPreferredSize().height));

        axisSelection = new JComboBox<>(choicesAxis);
        axisSelection.setSelectedIndex(0); // default X-Axis
        axisSelection.setPreferredSize(new Dimension(80, axisSelection.getPreferredSize().height));

        // Row 0: Start interval
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        swingPanel.add(new JLabel(DialogTool.I18N.getString("intervalStart")), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        swingPanel.add(startIntervalField, gbc);

        // Row 1: End interval
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        swingPanel.add(new JLabel(DialogTool.I18N.getString("intervalEnd")), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        swingPanel.add(endIntervalField, gbc);

        // Row 2: Axis selection
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        swingPanel.add(new JLabel(DialogTool.I18N.getString("intervalAxisSelection")), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        swingPanel.add(axisSelection, gbc);
    }

    public void wrapPanel(Context ctx, Map params) {
        if (params == null) {
            params = new StringMap();
            ((StringMap) params).put("context", ctx);
        }

        UIToolkit ui = UIToolkit.get(ctx);
        Panel p = ui.createPanel(ctx, null, params);

        ComponentWrapper wrapper = new ComponentWrapperImpl(swingPanel, null);
        p.setContent(wrapper);

        this.panel = p;
    }

    public boolean getInput(Context ctx, Map params) {
        buildSwingPanel();
        wrapPanel(ctx, params);

        if (!DialogTool.showInputDialog("inputTitleInterval", panel)) {
            return false;
        }

        try {
            start = Double.parseDouble(startIntervalField.getText());
            end = Double.parseDouble(endIntervalField.getText());

            if (start >= end) {
                return DialogTool.handleException("errorIntervalBoundaries",
                        DialogTool.I18N.getString("labelErrorIntervalBoundaries"));
            }

        } catch (NumberFormatException nfe) {
            return DialogTool.handleException("errorNumber",
                    DialogTool.I18N.getString("labelErrorNumber"));
        }

        if (axisSelection.getSelectedItem() == null) {
            return DialogTool.handleException("errorComboBoxNullItem",
                    DialogTool.I18N.getString("labelErrorComboBoxNullItem"));
        }

        String axisString = (String) axisSelection.getSelectedItem();
        if (axisString.equals(DialogTool.I18N.getString("X-Axis"))) {
            axisMask = Interval.X_AXIS;
        } else if (axisString.equals(DialogTool.I18N.getString("Y-Axis"))) {
            axisMask = Interval.Y_AXIS;
        } else if (axisString.equals(DialogTool.I18N.getString("Z-Axis"))) {
            axisMask = Interval.Z_AXIS;
        } else {
            System.err.println(axisString);
            return DialogTool.handleException("errorAxisSelection",
                    DialogTool.I18N.getString("labelErrorAxisSelection"));
        }

        return true;
    }

    // Getters
    public double getStart() {
        return this.start;
    }

    public double getEnd() {
        return this.end;
    }

    public int getAxisMask() {
        return this.axisMask;
    }
}
