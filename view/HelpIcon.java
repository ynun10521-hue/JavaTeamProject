package view;

import java.awt.Image;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JToolTip;
import javax.swing.ToolTipManager;

public class HelpIcon extends JLabel {

    private static final int ICON_SIZE = 50;

    static {
        ToolTipManager.sharedInstance().setInitialDelay(150);
        ToolTipManager.sharedInstance().setDismissDelay(10000);
    }
    
    public HelpIcon(String message) {
        ImageIcon originalIcon = new ImageIcon(getClass().getResource("/images/images.help/question-mark.png"));
        Image resizedImage = originalIcon.getImage().getScaledInstance(ICON_SIZE, ICON_SIZE, Image.SCALE_SMOOTH);
        setIcon(new ImageIcon(resizedImage));
        setToolTipText("<html>" + message + "</html>");
    }
    @Override
    public JToolTip createToolTip() {
        JToolTip toolTip = super.createToolTip();
        toolTip.setFont(ThemeManager.bodyFont(24));
        return toolTip;
    }
}