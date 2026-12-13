module com.tabernageek {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    opens com.tabernageek to javafx.fxml;

    exports com.tabernageek;
    exports com.tabernageek.model;
    opens com.tabernageek.model to javafx.fxml;
}