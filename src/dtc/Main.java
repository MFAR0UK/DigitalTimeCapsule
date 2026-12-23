package dtc;

import dtc.ui.TimeCapsuleApp;
import javafx.application.Application;

/**
 * The start point of the GUI version.
 * It only starts the JavaFX window.
 * All the rules live in dtc.core, the same core as the console version.
 */
public class Main {

    public static void main(String[] args) {
        Application.launch(TimeCapsuleApp.class, args);
    }
}
