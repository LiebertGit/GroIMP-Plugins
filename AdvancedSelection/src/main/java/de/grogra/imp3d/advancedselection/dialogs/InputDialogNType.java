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

public class InputDialogNType {

    public static final I18NBundle I18N = I18NBundle.getInstance(DialogTool.class);

    private String ntype;
    private JTextField ntypeField;
    private JPanel swingPanel;
    private Panel panel;

    private void buildSwingPanel() {
        swingPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 5, 5, 20);

        JLabel label = new JLabel(I18N.getString("nodeType"));
        ntypeField = new JTextField(10);

        gbc.gridx = 0;
        gbc.gridy = 0;
        swingPanel.add(label, gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        swingPanel.add(ntypeField, gbc);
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

        boolean success = DialogTool.showInputDialog("inputTitleNType", panel);
        if (!success) {
            return false;
        }

        try {
            ntype = ntypeField.getText().trim();
            if (ntype.isEmpty()) {
                return DialogTool.handleException("errorDataType", I18N.getString("labelErrorDataType"));
            }

            // Optionally: resolve against registry, as suggested in original comment
            /*
            Registry r = Workbench.current().getRegistry();
            Item classesDirectory = r.getItem("/classes");
            Item[] classes = Item.findAll(classesDirectory, ItemCriterion.INSTANCE_OF, TypeItem.class, true);
            for (Item type : classes) {
                if (ntype.equals(type.getName())) {
                    if (((TypeItem) type).getObject() instanceof NType) {
                        this.ntype = (NType) ((TypeItem) type).getObject();
                        return true;
                    }
                }
            }
            return DialogTool.handleException("errorInvalidNType", I18N.getString("labelErrorInvalidNType"));
            */

        } catch (Exception e) {
            return DialogTool.handleException("errorDataType", I18N.getString("labelErrorDataType"));
        }

        return true;
    }

    public String getNType() {
        return this.ntype;
    }
}
