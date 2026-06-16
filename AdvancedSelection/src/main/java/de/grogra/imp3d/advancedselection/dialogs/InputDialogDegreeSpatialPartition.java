package de.grogra.imp3d.advancedselection.dialogs;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.*;

import de.grogra.imp3d.advancedselection.objects.Interval;
import de.grogra.pf.ui.Context;
import de.grogra.pf.ui.Panel;
import de.grogra.pf.ui.UIToolkit;
import de.grogra.pf.ui.util.ComponentWrapperImpl;
import de.grogra.pf.ui.ComponentWrapper;
import de.grogra.util.I18NBundle;
import de.grogra.util.Map;
import de.grogra.util.StringMap;

public class InputDialogDegreeSpatialPartition {

    public static final I18NBundle I18N = I18NBundle.getInstance(DialogTool.class);

    private static final String[] choicesAxis = {DialogTool.I18N.getString("X-Axis"), 
			DialogTool.I18N.getString("Y-Axis"), 
			DialogTool.I18N.getString("Z-Axis")};

    private int nSectors = -1;
    private int axisMask = -1;

    private JTextField nSectorField;
    private JComboBox<String> axisSelection;

    private JPanel swingPanel;
    private Panel panel;

    private void buildSwingPanel() {
        swingPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 5, 5, 20);

        JLabel label = new JLabel(I18N.getString("degreeSpatialPartitionLabel"));
        nSectorField = new JTextField(5);
        axisSelection = new JComboBox<>(choicesAxis);

        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 0;
        swingPanel.add(label, gbc);

        gbc.gridwidth = 4;
        gbc.gridx = 0;
        gbc.gridy = 1;
        swingPanel.add(new JLabel(" "), gbc);

        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 2;
        swingPanel.add(new JLabel(I18N.getString("degreeSpatialPartitionCombobox")), gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 2;
        gbc.gridy = 2;
        swingPanel.add(nSectorField, gbc);

        gbc.gridwidth = 2;
        gbc.gridx = 2;
        gbc.gridy = 0;
        swingPanel.add(axisSelection, gbc);
    }

    private void wrapPanel(Context ctx, Map params) {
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

        boolean success = DialogTool.showInputDialog("degreeSpatialPartitionTitle", panel);
        if (!success) {
            return false;
        }

        try {
            nSectors = Integer.parseInt(nSectorField.getText());
            if (nSectors <= 0) {
                return DialogTool.handleException("errorInvalidNumberValue",
                        I18N.getString("labelInvalidNumberValue"));
            }
        } catch (NumberFormatException nfe) {
            return DialogTool.handleException("errorDataType", I18N.getString("labelErrorDataType"));
        }

        Object selected = axisSelection.getSelectedItem();
        if (selected == null) {
            return DialogTool.handleException("errorComboBoxNullItem",
                    I18N.getString("labelErrorComboBoxNullItem"));
        }

        String axisString = selected.toString();
        switch (axisString) {
            case "X-Axis":
                axisMask = Interval.X_AXIS;
                break;
            case "Y-Axis":
                axisMask = Interval.Y_AXIS;
                break;
            case "Z-Axis":
                axisMask = Interval.Z_AXIS;
                break;
            default:
                System.err.println(axisString);
                return DialogTool.handleException("errorAxisSelection",
                        I18N.getString("labelErrorAxisSelection"));
        }

        return true;
    }

    // Getters
    public int getAxisMask() {
        return axisMask;
    }

    public int getNSectors() {
        return nSectors;
    }
}
