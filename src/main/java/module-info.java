module cl.duoc.aquasur {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    exports cl.duoc.aquasur;
    exports cl.duoc.aquasur.model;
    opens cl.duoc.aquasur.controller to javafx.fxml;
    opens cl.duoc.aquasur.model to javafx.base;
}
