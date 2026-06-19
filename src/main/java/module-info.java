module com.example.euterpediscos {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;
    requires com.almasb.fxgl.all;
    requires org.apache.pdfbox;
    requires java.desktop;
    requires org.jfree.jfreechart;

    opens com.example.euterpediscos to javafx.fxml;
    exports com.example.euterpediscos;
    exports com.example.euterpediscos.Negocio.Beans;
    opens com.example.euterpediscos.Negocio.Beans to javafx.fxml;
    exports com.example.euterpediscos.Dados;
    opens com.example.euterpediscos.Dados to javafx.fxml;
    exports com.example.euterpediscos.Negocio;
    opens com.example.euterpediscos.Negocio to javafx.fxml;
    exports com.example.euterpediscos.Negocio.Beans.Enums;
    opens com.example.euterpediscos.Negocio.Beans.Enums to javafx.fxml;
    exports com.example.euterpediscos.Controllers;
    opens com.example.euterpediscos.Controllers to javafx.fxml;
    exports com.example.euterpediscos.Interfaces;
    opens com.example.euterpediscos.Interfaces to javafx.fxml;
    exports com.example.euterpediscos.Exceptions;
    opens com.example.euterpediscos.Exceptions to javafx.fxml;
    exports com.example.euterpediscos.Utils;
    opens com.example.euterpediscos.Utils to javafx.fxml;
}