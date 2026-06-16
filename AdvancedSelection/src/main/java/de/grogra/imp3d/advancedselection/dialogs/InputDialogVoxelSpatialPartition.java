package de.grogra.imp3d.advancedselection.dialogs;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import de.grogra.pf.ui.Context;
import de.grogra.pf.ui.Panel;
import de.grogra.pf.ui.UIToolkit;
import de.grogra.pf.ui.util.ComponentWrapperImpl;
import de.grogra.pf.ui.ComponentWrapper;
import de.grogra.util.I18NBundle;
import de.grogra.util.Map;
import de.grogra.util.StringMap;

public class InputDialogVoxelSpatialPartition {

    public static final I18NBundle I18N = I18NBundle.getInstance(DialogTool.class);

    private double distance;
    private JTextField distanceField;
    private JPanel swingPanel;
    private Panel panel;

    private void buildSwingPanel() {
        swingPanel = new JPanel(new GridBagLayout());
        distanceField = new JTextField(10);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 5, 5, 20);

        gbc.gridwidth = 3;
        gbc.gridx = 0;
        gbc.gridy = 0;
        swingPanel.add(new JLabel(I18N.getString("voxelSectorLabel")), gbc);

        gbc.gridwidth = 3;
        gbc.gridx = 0;
        gbc.gridy = 1;
        swingPanel.add(new JLabel(" "), gbc); // spacing

        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 2;
        swingPanel.add(new JLabel(I18N.getString("voxelSectorDistance")), gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 2;
        gbc.gridy = 2;
        swingPanel.add(distanceField, gbc);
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

        boolean success = DialogTool.showInputDialog("inputTitleVoxel", panel);
        if (!success) {
            return false;
        }

        try {
            this.distance = Double.parseDouble(distanceField.getText().trim());
            if (this.distance <= 0) {
                return DialogTool.handleException("errorInvalidNumberValue", "labelInvalidNumberValue");
            }
        } catch (NumberFormatException nfe) {
            return DialogTool.handleException("errorDataType", "labelErrorDataType");
        }

        return true;
    }

    public double getDistance() {
        return this.distance;
    }
}
