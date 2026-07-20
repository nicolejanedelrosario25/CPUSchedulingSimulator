package ui;

/**
 * Backward-compatible launcher for older NetBeans references.
 * The actual GUI is implemented in CPUSchedulingSimulatorFrame.
 */
public class MainFrame extends CPUSchedulingSimulatorFrame {

    public MainFrame() {
        super();
    }

    public static void main(String[] args) {
        CPUSchedulingSimulatorFrame.main(args);
    }
}
