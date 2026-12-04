package com.tokobuah.ui;

import com.tokobuah.model.RakNode;
import com.tokobuah.pattern.SistemTokoFacade;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import java.util.List;
import java.util.Random;

public class TokoBuahApp extends Application {
    private SistemTokoFacade facade;
    private ListView<String> logView;
    private HBox visualisasiRakBox;
    private Label lblLoadFactor;

    private VBox emailInbox;
    private Label lblSubjek, lblIsiEmail;
    private String buahDipesan = "";
    private int jumlahDipesan = 0;

    @Override
    public void start(Stage stage) {
        try {
            facade = new SistemTokoFacade(5); 
        } catch (Exception e) { e.printStackTrace(); }

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));
        root.setStyle("-fx-background-color: #f4f7f6;");

        root.setTop(buatPanelEdukasi());

        VBox panelTengah = new VBox(15);
        panelTengah.setAlignment(Pos.CENTER);
        lblLoadFactor = new Label("Load Factor: 0.0");
        lblLoadFactor.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        visualisasiRakBox = new HBox(20);
        visualisasiRakBox.setAlignment(Pos.CENTER);
        panelTengah.getChildren().addAll(lblLoadFactor, visualisasiRakBox);
        root.setCenter(panelTengah);

        HBox panelBawah = new HBox(15);
        panelBawah.setAlignment(Pos.BOTTOM_CENTER);
        panelBawah.getChildren().addAll(buatPanelInputDropdown(), buatPanelEmailPelanggan(), buatPanelLog());
        root.setBottom(panelBawah);

        updateVisualisasiUI();

        Scene scene = new Scene(root, 1150, 750);
        stage.setTitle("Simulator Hash Table");
        stage.setScene(scene);
        stage.show();
    }

    private VBox buatPanelInputDropdown() {
        VBox box = new VBox(10);
        box.setPrefWidth(280);
        box.setStyle("-fx-background-color: #fff; -fx-padding: 15; -fx-border-color: #ddd; -fx-border-radius: 8;");
        
        Label h = new Label("📦 Input Stok Buah");
        h.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        
        ComboBox<String> cbBuah = new ComboBox<>(FXCollections.observableArrayList(
            "Apel", "Leci", "Durian", "Sirsak", // Rak [1]
            "Mangga", "Anggur", "Melon", "Nanas", // Rak [2]
            "Pisang", "Jeruk"
        ));
        cbBuah.setPromptText("-- Pilih Buah --");
        cbBuah.setMaxWidth(Double.MAX_VALUE);

        TextField fJumlah = new TextField(); fJumlah.setPromptText("Jumlah (angka)...");
        Button btnTambah = new Button("Tambah ke Rak");
        btnTambah.setMaxWidth(Double.MAX_VALUE);
        btnTambah.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-weight: bold;");

        btnTambah.setOnAction(e -> {
            try {
                String nama = cbBuah.getValue();
                if (nama == null) return;
                List<String> log = facade.prosesTambah(nama, Integer.parseInt(fJumlah.getText()));
                logView.getItems().setAll(log);
                updateVisualisasiUI();
            } catch (Exception ex) { logView.getItems().setAll("⚠️ Input tidak valid!"); }
        });

        box.getChildren().addAll(h, new Label("Pilih buah untuk uji tabrakan:"), cbBuah, fJumlah, btnTambah);
        return box;
    }

    private VBox buatPanelEdukasi() {
        VBox box = new VBox(5);
        box.setStyle("-fx-background-color: #ffffff; -fx-padding: 15; -fx-border-color: #ccc; -fx-border-radius: 8;");
        Label t = new Label("🍎 Simulator Toko Buah");
        t.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        Label d = new Label("Pilih buah dari dropdown yang memiliki Hash Modulo yang sama untuk melihat tabrakan.");
        box.getChildren().addAll(t, d);
        return box;
    }

    private VBox buatPanelEmailPelanggan() {
        VBox box = new VBox(10);
        box.setPrefWidth(320);
        box.setStyle("-fx-background-color: #fff; -fx-padding: 15; -fx-border-color: #ddd; -fx-border-radius: 8;");
        Label h = new Label("📧 Kotak Masuk (Email)");
        h.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        emailInbox = new VBox(5);
        emailInbox.setPrefHeight(100);
        emailInbox.setStyle("-fx-background-color: #fafafa; -fx-border-color: #eee; -fx-padding: 10;");
        lblSubjek = new Label("Subjek: (Kosong)");
        lblSubjek.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        lblIsiEmail = new Label("Belum ada email masuk.");
        lblIsiEmail.setWrapText(true);
        emailInbox.getChildren().addAll(lblSubjek, lblIsiEmail);
        Button btnCek = new Button("Cek Email Baru");
        btnCek.setMaxWidth(Double.MAX_VALUE);
        Button btnKirim = new Button("Proses & Kirim");
        btnKirim.setMaxWidth(Double.MAX_VALUE);
        btnKirim.setDisable(true);
        btnKirim.setStyle("-fx-background-color: #007bff; -fx-text-fill: white; -fx-font-weight: bold;");
        btnCek.setOnAction(e -> {
            String[] list = {"Apel", "Leci", "Mangga", "Jeruk", "Durian", "Sirsak", "Nanas", "Melon"};
            buahDipesan = list[new Random().nextInt(list.length)];
            jumlahDipesan = new Random().nextInt(5) + 1;
            lblSubjek.setText("Subjek: Pesanan " + buahDipesan);
            lblIsiEmail.setText("Halo, saya ingin membeli " + jumlahDipesan + " buah " + buahDipesan + ".");
            btnKirim.setDisable(false);
        });
        btnKirim.setOnAction(e -> {
            try {
                List<String> log = facade.prosesBeli(buahDipesan, jumlahDipesan);
                logView.getItems().setAll(log);
                updateVisualisasiUI();
                btnKirim.setDisable(true);
            } catch (Exception ex) { ex.printStackTrace(); }
        });
        box.getChildren().addAll(h, emailInbox, btnCek, btnKirim);
        return box;
    }

    private VBox buatPanelLog() {
        VBox v = new VBox(5);
        logView = new ListView<>();
        logView.setPrefWidth(400); logView.setPrefHeight(220);
        v.getChildren().addAll(new Label("📜 Jejak Algoritma:"), logView);
        return v;
    }

    private void updateVisualisasiUI() {
        visualisasiRakBox.getChildren().clear();
        RakNode[] rakSaatIni = facade.getStateRak();
        double lf = facade.getLoadFactor();
        lblLoadFactor.setText(String.format("Load Factor (LF): %.2f / 1.0", lf));
        if (lf >= 0.9) { 
        lblLoadFactor.setTextFill(Color.RED);
        lblLoadFactor.setText(lblLoadFactor.getText() + " (🚨 Kritis - Renovasi!)");
        } else {
        lblLoadFactor.setTextFill(Color.DARKGREEN);
        }
        for (int i = 0; i < rakSaatIni.length; i++) {
            VBox kolom = new VBox(5); kolom.setAlignment(Pos.TOP_CENTER);
            kolom.getChildren().add(new Label("Rak [" + i + "]"));
            if (rakSaatIni[i] == null) {
                kolom.getChildren().add(buatKotakVisual("KOSONG", 0, "#eeeeee", "#ccc"));
            } else {
                renderNodeBersertaChain(kolom, rakSaatIni[i]);
            }
            visualisasiRakBox.getChildren().add(kolom);
        }
    }

    private void renderNodeBersertaChain(VBox kolom, RakNode node) {
        kolom.getChildren().add(buatKotakDariNode(node));
        RakNode current = node.next;
        while (current != null) {
            Label arrow = new Label("↓");
            kolom.getChildren().add(arrow);
            kolom.getChildren().add(buatKotakDariNode(current));
            current = current.next;
        }
    }

    private StackPane buatKotakDariNode(RakNode node) {
        return node.isDeleted ? buatKotakVisual("🪦", 0, "#ffebee", "#ef9a9a") : buatKotakVisual(node.buah.getNama(), node.buah.getStok(), "#e8f5e9", "#81c784");
    }

    private StackPane buatKotakVisual(String n, int s, String bg, String bc) {
        StackPane p = new StackPane(); p.setPrefSize(110, 70);
        p.setStyle("-fx-background-color: "+bg+"; -fx-border-color: "+bc+"; -fx-border-width: 2; -fx-border-radius: 5;");
        VBox v = new VBox(2); v.setAlignment(Pos.CENTER);
        Label nl = new Label(n); nl.setFont(Font.font("System", FontWeight.BOLD, 13));
        v.getChildren().add(nl);
        if (s > 0) v.getChildren().add(new Label("Stok: " + s));
        p.getChildren().add(v);
        return p;
    }

    public static void main(String[] args) { launch(args); }
}