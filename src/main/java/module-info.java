module com.farrelad.taskmanager {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;

    opens com.farrelad.taskmanager to
            javafx.fxml;

    exports com.farrelad.taskmanager;
    exports com.farrelad.taskmanager.controllers;

    opens com.farrelad.taskmanager.controllers to
            javafx.fxml;

    exports com.farrelad.taskmanager.storage;

    opens com.farrelad.taskmanager.storage to
            javafx.fxml;
}
