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

public class InputDialogRectangleSpatialPartition {

    public static final I18NBundle I18N = I18NBundle.getInstance(DialogTool.class);

    private double size;
    private JTextField sizeField;
    private JPanel swingPanel;
    private Panel panel;

    private void buildSwingPanel() {
        swingPanel = new JPanel(new GridBagLayout());
        sizeField = new JTextField(10);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 5, 5, 20);

        gbc.gridx = 0;
        gbc.gridy = 0;
        swingPanel.add(new JLabel(I18N.getString("rectangleSpatialSize")), gbc);

        gbc.gridx = 1;
        swingPanel.add(sizeField, gbc);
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

        boolean success = DialogTool.showInputDialog("inputTitleCubicSP", panel);
        if (!success) {
            return false;
        }

        try {
            this.size = Double.parseDouble(sizeField.getText().trim());
            if (this.size <= 0) {
                return DialogTool.handleException("errorNoPositiveNumber", "labelErrorNoPositiveNumber");
            }
        } catch (NumberFormatException nfe) {
            return DialogTool.handleException("errorDataType", "labelErrorDataType");
        }

        return true;
    }

    public double getSize() {
        return this.size;
    }
}
