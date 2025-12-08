package it.unibo.oop.reactivegui03;

import java.io.Serial;
import java.lang.reflect.InvocationTargetException;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import it.unibo.oop.JFrameUtil;

/**
 * Third experiment with reactive gui.
 */
public final class AnotherConcurrentGUI extends JFrame {

    @Serial
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = LoggerFactory.getLogger(AnotherConcurrentGUI.class);
    private final JLabel display = new JLabel("0");
    private final JButton up = new JButton("up");
    private final JButton down = new JButton("down");
    private final JButton stop = new JButton("stop");
    private final transient Agent agent = new Agent();
    private final transient TimerAgent timerAgent = new TimerAgent();

    /**
     * construct the GUI.
     */
    public AnotherConcurrentGUI() {
        //frame
        super();
        JFrameUtil.dimensionJFrame(this);
        this.setDefaultCloseOperation(EXIT_ON_CLOSE);

        //components
        final JPanel panel = new JPanel();

        //GUI
        this.setContentPane(panel);
        panel.add(display);
        panel.add(up);
        panel.add(down);
        panel.add(stop);

        //frame ending
        this.setVisible(true);

        //agent starting
        new Thread(agent).start();
        new Thread(timerAgent).start();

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
        private volatile boolean stopBool;
        private volatile boolean upBool = true;

        @Override
        public void run() {
            while (!stopBool) {
                try {
                    final String nextText = Integer.toString(counter);
                    SwingUtilities.invokeAndWait(() -> display.setText(nextText));
                    if (upBool) {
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
            upBool = true;
        }

        public void goDown() {
            upBool = false;
        }

        public void stopCounting() {
            stopBool = true;
        }
    }

    private final class TimerAgent implements Runnable {
        @Override
        public void run() {
            try {
                Thread.sleep(10_000);
                SwingUtilities.invokeAndWait(() -> {
                    up.setEnabled(false);
                    down.setEnabled(false);
                    stop.setEnabled(false);
                });
                agent.stopCounting();
            } catch (InvocationTargetException | InterruptedException e) {
                LOGGER.error(e.getMessage(), e);
            }
        }
    }
}
