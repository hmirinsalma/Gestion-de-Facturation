module com.facturix.facturixapp {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires de.jensd.fx.glyphs.fontawesome;

    // Module iText 5 pour PDF
    requires itextpdf;
    requires java.desktop;

    opens com.facturix.facturixapp to javafx.fxml;
    opens com.facturix.facturixapp.controller to javafx.fxml;
    opens com.facturix.facturixapp.model to javafx.base;

    exports com.facturix.facturixapp;
    exports com.facturix.facturixapp.controller;
    exports com.facturix.facturixapp.model;
    exports com.facturix.facturixapp.dao;
    exports com.facturix.facturixapp.util;
}