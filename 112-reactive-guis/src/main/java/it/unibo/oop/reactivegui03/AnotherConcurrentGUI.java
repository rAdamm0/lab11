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
    private final JLabel display = new JLabel();

    public AnotherConcurrentGUI() {
        super();
        JFrameUtil.dimensionJFrame(this);
        final JPanel panel = new JPanel();
        panel.add(display);

        final JButton stop = new JButton("stop");
        final JButton up = new JButton("up");
        final JButton down = new JButton("down");

        final Agent agent = new Agent();
        new Thread(agent).start();

        stop.addActionListener(e -> agent.shutdownRequest());
        up.addActionListener(e -> agent.upDirection());
        down.addActionListener(e -> agent.downDirection());

        panel.add(up);
        panel.add(down);
        panel.add(stop);

        this.getContentPane().add(panel);
        this.setVisible(true);

        try {
            Thread.sleep(10000);
            agent.shutdownRequest();
            up.setEnabled(false);
            down.setEnabled(false);
            stop.setEnabled(false);

        } catch (final InterruptedException ex) {
            LOGGER.error(ex.getMessage(), ex);

        }
    }

    private final class Agent implements Runnable {

        public volatile boolean shutdownRequested = false;
        // false = up and true = down
        public volatile boolean direction = false;
        private int counter = 0;

        @Override
        public void run() {
            while (!shutdownRequested) {
                try {
                    final var nextText = Integer.toString(this.counter);
                    SwingUtilities.invokeAndWait(() -> AnotherConcurrentGUI.this.display.setText(nextText));
                    if (direction) {
                        this.counter--;
                    } else {
                        this.counter++;
                    }
                    Thread.sleep(100);
                } catch (InvocationTargetException | InterruptedException ex) {
                    LOGGER.error(ex.getMessage(), ex);
                }
            }
        }

        public void upDirection() {
            this.direction = false;
        }

        public void downDirection() {
            this.direction = true;
        }

        public void shutdownRequest() {
            this.shutdownRequested = true;
        }

    }
}
