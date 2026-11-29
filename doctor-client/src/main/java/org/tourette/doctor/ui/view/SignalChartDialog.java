package org.tourette.doctor.ui.view;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.SamplingXYLineRenderer;
import org.jfree.data.xy.DefaultXYDataset;
import org.tourette.doctor.model.MonitoringSession;
import org.tourette.doctor.model.Patient;
import org.tourette.doctor.model.SignalRecording;
import org.tourette.doctor.model.enums.SignalMeasured;

import javax.swing.*;
import java.awt.*;
import java.util.Locale;

import static org.tourette.doctor.ui.view.TicTrackStyle.*;

/**
 * Window with the chart of one signal (ECG or EMG) of a monitoring session, drawn with JFreeChart.
 * <ul>
 *     <li>X axis: time in seconds (sample n is at n / 100 s). Y axis: the signal in millivolts, converted from the
 *     raw BITalino values with the transfer function of the sensor (see SignalRecording).</li>
 *     <li>A recording has 60,000 samples (10 minutes), too many to read on one screen, so the chart shows a window
 *     (10 seconds at the start) and a scroll bar moves it along the recording. The doctor can also zoom by dragging
 *     the mouse over the chart.</li>
 *     <li>SamplingXYLineRenderer is a JFreeChart renderer made for long signals: it draws at most a few lines for
 *     each pixel column, so the chart is fast even with all the samples.</li>
 * </ul>
 * The dialog is not modal: the doctor can open the ECG and the EMG of the same session side by side.
 */
public class SignalChartDialog extends JDialog {

    private static final String[] WINDOW_NAMES = {"5 seconds", "10 seconds", "30 seconds", "1 minute", "Whole recording"};
    private static final double[] WINDOW_SECONDS = {5, 10, 30, 60, 0}; // 0 = whole recording
    private static final int DEFAULT_WINDOW = 1; // 10 seconds
    private static final int SCROLL_STEPS_PER_SECOND = 10; // the scroll bar moves in tenths of a second

    private final double durationSeconds;
    private final NumberAxis timeAxis;
    private final JScrollBar scrollBar = new JScrollBar(JScrollBar.HORIZONTAL);
    private final JComboBox<String> windowBox = new JComboBox<>(WINDOW_NAMES);

    /**
     * @param owner     main window of the application
     * @param patient   patient of the session (for the title)
     * @param session   monitoring session of the signal
     * @param recording the signal downloaded from the server
     */
    public SignalChartDialog(Frame owner, Patient patient, MonitoringSession session, SignalRecording recording) {
        super(owner, false); // false = not modal
        String signalName = recording.getSignal().name();
        String patientName = (patient == null) ? "Patient" : patient.getFullName();
        String date = session.getStartTime() == null ? "" : " - " + session.getStartTime().format(DATE_TIME);
        setTitle(signalName + " of " + patientName + " - session " + session.getMonitoringSessionID() + date);
        this.durationSeconds = recording.getDurationSeconds();

        // The data: x = time (s), y = millivolts. DefaultXYDataset keeps them in two simple arrays
        int samples = recording.getSampleCount();
        double[] times = new double[samples];
        double[] millivolts = new double[samples];
        double min = Double.MAX_VALUE;
        double max = -Double.MAX_VALUE;
        double sum = 0;
        for (int i = 0; i < samples; i++) {
            times[i] = recording.getTimeSeconds(i);
            millivolts[i] = recording.getMillivolts(i);
            min = Math.min(min, millivolts[i]);
            max = Math.max(max, millivolts[i]);
            sum += millivolts[i];
        }
        DefaultXYDataset dataset = new DefaultXYDataset();
        dataset.addSeries(signalName, new double[][]{times, millivolts});

        // The chart
        JFreeChart chart = ChartFactory.createXYLineChart(null, "Time (s)", signalName + " (mV)", dataset,
                PlotOrientation.VERTICAL, false, true, false);
        XYPlot plot = chart.getXYPlot();
        SamplingXYLineRenderer renderer = new SamplingXYLineRenderer();
        renderer.setSeriesPaint(0, recording.getSignal() == SignalMeasured.ECG ? RED : ACCENT_BLUE);
        plot.setRenderer(renderer);
        plot.setBackgroundPaint(Color.WHITE);
        plot.setDomainGridlinePaint(BORDER_COLOR);
        plot.setRangeGridlinePaint(BORDER_COLOR);
        timeAxis = (NumberAxis) plot.getDomainAxis();
        NumberAxis valueAxis = (NumberAxis) plot.getRangeAxis();
        valueAxis.setAutoRangeIncludesZero(false);
        chart.setBackgroundPaint(Color.WHITE);

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setRangeZoomable(false); // the mouse zooms only in time
        chartPanel.setMouseWheelEnabled(true);

        //Information above the chart
        JPanel top = new JPanel(new GridLayout(2, 1, 0, 2));
        top.setBackground(Color.WHITE);
        top.setBorder(BorderFactory.createEmptyBorder(10, 12, 6, 12));
        top.add(title(signalName + " of " + patientName + "  |  session " + session.getMonitoringSessionID() + date, 15));
        String statistics = samples == 0 ? "No samples" : String.format(Locale.ENGLISH,
                "%,d samples at %d Hz (%s)   |   min %.3f mV   |   max %.3f mV   |   mean %.3f mV",
                samples, recording.getSamplingFrequency(), MainPanelDoctor.formatDuration(Math.round(durationSeconds)),
                min, max, sum / samples);
        JLabel statisticsLabel = new JLabel(statistics);
        statisticsLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        statisticsLabel.setForeground(TEXT_GRAY);
        top.add(statisticsLabel);

        //controls below the chart: size of the window and position in the recording
        JPanel controls = new JPanel(new BorderLayout(10, 4));
        controls.setBackground(Color.WHITE);
        controls.setBorder(BorderFactory.createEmptyBorder(6, 12, 10, 12));
        JPanel windowPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        windowPanel.setBackground(Color.WHITE);
        windowPanel.add(fieldLabel("Show:"));
        windowPanel.add(windowBox);
        controls.add(windowPanel, BorderLayout.WEST);
        controls.add(scrollBar, BorderLayout.CENTER);
        double gain = recording.getSignal() == SignalMeasured.EMG ? SignalRecording.EMG_GAIN : SignalRecording.ECG_GAIN;
        controls.add(paragraph("Raw BITalino values (0-1023) converted to mV with the transfer function of the "
                + signalName + " sensor (gain " + (int) gain + ", VCC 3.3 V). Drag on the chart to zoom; "
                + "right click for more options.", 900), BorderLayout.SOUTH);

        setLayout(new BorderLayout());
        add(top, BorderLayout.NORTH);
        add(chartPanel, BorderLayout.CENTER);
        add(controls, BorderLayout.SOUTH);

        windowBox.addActionListener(e -> applyWindow());
        scrollBar.addAdjustmentListener(e -> moveWindow());
        windowBox.setSelectedIndex(samples == 0 ? WINDOW_NAMES.length - 1 : DEFAULT_WINDOW);
        applyWindow();

        setSize(1050, 560);
        setLocationRelativeTo(owner);
    }

    /** Changes the size of the visible window (or shows the whole recording) */
    private void applyWindow() {
        double window = WINDOW_SECONDS[windowBox.getSelectedIndex()];
        if (window <= 0 || window >= durationSeconds) {
            scrollBar.setEnabled(false);
            timeAxis.setRange(0, Math.max(durationSeconds, 1));
            return;
        }
        int extent = (int) Math.round(window * SCROLL_STEPS_PER_SECOND);
        int maximum = (int) Math.ceil(durationSeconds * SCROLL_STEPS_PER_SECOND);
        int value = Math.min(scrollBar.getValue(), maximum - extent);
        scrollBar.setValues(Math.max(0, value), extent, 0, maximum);
        scrollBar.setUnitIncrement(SCROLL_STEPS_PER_SECOND);  // arrows: 1 second
        scrollBar.setBlockIncrement(extent);                  // click on the bar: one whole window
        scrollBar.setEnabled(true);
        moveWindow();
    }

    /** Shows the part of the recording that the scroll bar points to */
    private void moveWindow() {
        if (!scrollBar.isEnabled()) {
            return;
        }
        double start = (double) scrollBar.getValue() / SCROLL_STEPS_PER_SECOND;
        double window = (double) scrollBar.getVisibleAmount() / SCROLL_STEPS_PER_SECOND;
        timeAxis.setRange(start, start + window);
    }
}
