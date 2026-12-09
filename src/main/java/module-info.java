module cl.duoc.glowstudio {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens cl.duoc.glowstudio.controller to javafx.fxml;
    opens cl.duoc.glowstudio.model to javafx.base;


    exports cl.duoc.glowstudio;
}