package org.tourette.common.network;

import org.tourette.common.exceptions.TelemedicineException;

import javax.swing.SwingWorker;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/**
 * Runs a server call in a background thread and then gives the result back on the Swing thread
 * <p>
 * As a network call can take a while, if it ran on the Swing thread (the one that draws the
 * window and handles clicks), the window would freeze until the server answered.
 * {@link SwingWorker} runs {@code doInBackground()} in another thread and {@code done()} back on
 * the Swing thread, where it is safe to change the screens.
 * <p>
 * Example in a controller:
 * <pre>
 * BackgroundCall.run(
 *         () -> connection.listDoctors(),                        // background thread
 *         doctors -> showFindADoctorPanel(doctors),              // Swing thread, if it worked
 *         error -> JOptionPane.showMessageDialog(appFrame, error.getMessage())); // Swing thread, if it failed
 * </pre>
 */
public final class BackgroundCall {

    /** A piece of work that talks to the server and returns a result. */
    @FunctionalInterface
    public interface ServerCall<T> {
        T call() throws TelemedicineException;
    }

    /** A piece of work that talks to the server and returns nothing (for example assignDoctor). */
    @FunctionalInterface
    public interface ServerAction {
        void run() throws TelemedicineException;
    }

    private BackgroundCall() {
        //Utility class so only static methods
    }

    /**
     * @param call      runs in a background thread
     * @param onSuccess runs on the Swing thread with the result
     * @param onFailure runs on the Swing thread with the error (its message can be shown to the user)
     */
    public static <T> void run(ServerCall<T> call, Consumer<T> onSuccess, Consumer<TelemedicineException> onFailure) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws TelemedicineException {
                return call.call();
            }

            @Override
            protected void done() {
                try {
                    onSuccess.accept(get()); // get() gives the result of doInBackground, or its exception
                } catch (ExecutionException e) {
                    onFailure.accept(asTelemedicineException(e.getCause()));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    /**
     * Same as {@link #run(ServerCall, Consumer, Consumer)} for calls without a result, fro example
     * {@code BackgroundCall.runAction(() -> connection.assignDoctor(id), this::showMyDoctor, this::showError)}
     */
    public static void runAction(ServerAction action, Runnable onSuccess, Consumer<TelemedicineException> onFailure) {
        run(() -> {
            action.run();
            return null;
        }, ignored -> onSuccess.run(), onFailure);
    }

    /** Our calls only throw TelemedicineException; anything else is an unexpected bug, wrapped so the GUI can show it. */
    private static TelemedicineException asTelemedicineException(Throwable cause) {
        if (cause instanceof TelemedicineException telemedicineException) {
            return telemedicineException;
        }
        return new TelemedicineException("Unexpected error: " + cause, cause);
    }
}
