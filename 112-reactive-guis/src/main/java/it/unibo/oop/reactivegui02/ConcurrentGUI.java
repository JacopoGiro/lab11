package it.unibo.oop.reactivegui02;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import it.unibo.oop.JFrameUtil;

import java.io.Serial;
import java.lang.reflect.InvocationTargetException;

/**
 * Second example of reactive GUI.
 */
public final class ConcurrentGUI extends JFrame {

    @Serial
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = LoggerFactory.getLogger(ConcurrentGUI.class);
    private final JLabel display = new JLabel("0");

    /**
     * construction of the GUI.
     */
    public ConcurrentGUI() {
        //frame
        super();
        JFrameUtil.dimensionJFrame(this);
        this.setDefaultCloseOperation(EXIT_ON_CLOSE);

        //components
        final JPanel panel = new JPanel();
        final JButton up = new JButton("up");
        final JButton down = new JButton("down");
        final JButton stop = new JButton("stop");

        //GUI
        this.setContentPane(panel);
        panel.add(display);
        panel.add(up);
        panel.add(down);
        panel.add(stop);

        //frame ending
        this.setVisible(true);

        //agent declaration
        final Agent agent = new Agent();
        new Thread(agent).start();

        //listeners
        up.addActionListener(e -> agent.goUp());
        down.addActionListener(e -> agent.goDown());

        stop.addActionListener(e -> {
            down.setEnabled(false);
            up.setEnabled(false);
            stop.setEnabled(false);
            agent.stopCounting();
        });
    }

    private final class Agent implements Runnable {

        private int counter;
        private volatile boolean stop;
        private volatile boolean up = true;

        @Override
        public void run() {
            while (!stop) {
                try {
                    final String nextText = Integer.toString(counter);
                    SwingUtilities.invokeAndWait(() -> display.setText(nextText));
                    if (up) {
                        counter++;
                    } else {
                        counter--;
                    }
                    Thread.sleep(100);
                } catch (InvocationTargetException | InterruptedException e) {
                    LOGGER.error(e.getMessage(), e);
                }
            }
        }

        public void goUp() {
            up = true;
        }

        public void goDown() {
            up = false;
        }

        public void stopCounting() {
            this.stop = true;
        }
    }
}
