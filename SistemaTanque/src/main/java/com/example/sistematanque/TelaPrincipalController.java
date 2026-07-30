package com.example.sistematanque;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TelaPrincipalController {

    boolean bombaOn = false;
    boolean ventiladorOn = false;
    boolean valvulaOn = false;

    String nome;

    double nivel;
    double temperatura;

    @FXML
    private TextField txtOperador;

    @FXML
    private TextField txtTemperatura;

    @FXML
    private TextField txtNivel;

    @FXML
    private Label lblStatusBomba;

    @FXML
    private Label lblStatusVentilador;

    @FXML
    private Label lblStatusValvula;

    @FXML
    private Label lblCondicao;

    @FXML
    private ListView<String> lstEventos;

    public void initialize() {

        atualizarStatus();
        aplicarRegrasAutomaticas(temperatura, nivel);
        registrarEvento("Simulação iniciada.");

    }

    public void btnProcessar(ActionEvent actionEvent) {

        try {

            nome = txtOperador.getText();

            temperatura = Double.parseDouble(txtTemperatura.getText());
            nivel = Double.parseDouble(txtNivel.getText());

            if (temperatura < 0 || temperatura > 100) {

                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setHeaderText("Temperatura inválida");
                alert.setContentText("A temperatura deve estar entre 0 e 100 °C.");
                alert.showAndWait();
                return;

            }

            if (nivel < 0 || nivel > 100) {

                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setHeaderText("Nível inválido");
                alert.setContentText("O nível deve estar entre 0 e 100%.");
                alert.showAndWait();
                return;

            }

            aplicarRegrasAutomaticas(temperatura, nivel);

            registrarEvento(
                    "Operador " + nome +
                            " processou T=" + temperatura +
                            " °C e N=" + nivel + "%."
            );

        } catch (NumberFormatException e) {

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setHeaderText("Digite apenas números");
            alert.showAndWait();
        }

        if (txtOperador.getText().isEmpty() ||
                txtTemperatura.getText().isEmpty() ||
                txtNivel.getText().isEmpty()) {

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setHeaderText("Preencha todos os campos");
            alert.showAndWait();
            return;
        }

    }

    public void btnLigarBomba(ActionEvent actionEvent) {

        if (valvulaOn) {

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setHeaderText("Feche a válvula antes de ligar a bomba.");
            alert.showAndWait();
            return;

        }

        bombaOn = true;

        atualizarStatus();
        registrarEvento("Bomba ligada manualmente.");

    }

    public void btnDesligarBomba(ActionEvent actionEvent) {

        bombaOn = false;

        atualizarStatus();
        registrarEvento("Bomba desligada manualmente.");

    }

    public void btnLigarVentilador(ActionEvent actionEvent) {

        ventiladorOn = true;

        atualizarStatus();
        registrarEvento("Ventilador ligado manualmente.");

    }

    public void btnDesligarVentilador(ActionEvent actionEvent) {

        ventiladorOn = false;

        atualizarStatus();
        registrarEvento("Ventilador desligado manualmente.");

    }

    public void btnAbrirValvula(ActionEvent actionEvent) {

        if (bombaOn) {

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setHeaderText("Desligue a bomba antes de abir a válvula");
            alert.showAndWait();
            return;

        }

        valvulaOn = true;

        atualizarStatus();
        registrarEvento("Válvula aberta manualmente.");

    }

    public void btnFecharValvula(ActionEvent actionEvent) {

        valvulaOn = false;

        atualizarStatus();
        registrarEvento("Válvula desligada manualmente.");

    }

    public void btnEmergencia(ActionEvent actionEvent) {

        bombaOn = false;
        ventiladorOn = false;
        valvulaOn = false;

        lblCondicao.setText("PARADA DE EMERGÊNCIA ACIONADA");

        lblCondicao.setStyle("-fx-background-color: red; -fx-text-fill: white;");

        atualizarStatus();

        registrarEvento("Parada de emergência acionada.");

    }

    public void btnLimpar(ActionEvent actionEvent) {

        txtOperador.clear();
        txtTemperatura.clear();
        txtNivel.clear();

        lblCondicao.setText("Aguardando leituras...");

        lblCondicao.setStyle("");

        txtOperador.requestFocus();

    }

    public void btnSair(ActionEvent actionEvent) {

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmação");
        alert.setHeaderText(null);
        alert.setContentText("Deseja encerrar a simulação?");

        if (alert.showAndWait().get().getButtonData().isDefaultButton()) {
            javafx.application.Platform.exit();
        }
    }

    private void atualizarStatus() {

        if (bombaOn) {

            lblStatusBomba.setText("BOMBA: LIGADA");
            lblStatusBomba.setStyle("-fx-text-fill: green;");

        } else {

            lblStatusBomba.setText("BOMBA: DESLIGADA");
            lblStatusBomba.setStyle("-fx-text-fill: red;");

        }

        if (ventiladorOn) {

            lblStatusVentilador.setText("VENTILADOR: LIGADO");
            lblStatusVentilador.setStyle("-fx-text-fill: green;");

        } else {

            lblStatusVentilador.setText("VENTILADOR: DESLIGADO");
            lblStatusVentilador.setStyle("-fx-text-fill: red;");

        }

        if (valvulaOn) {

            lblStatusValvula.setText("VALVULA: ABERTA");
            lblStatusValvula.setStyle("-fx-text-fill: green;");

        } else {

            lblStatusValvula.setText("VALVULA: FECHADA");
            lblStatusValvula.setStyle("-fx-text-fill: red;");

        }
    }

    private void registrarEvento(String mensagem) {

        String horario = DateTimeFormatter.ofPattern("HH:mm").format(LocalDateTime.now());
        lstEventos.getItems().add(0, horario + " - " + mensagem);
    }

    private void aplicarRegrasAutomaticas(double temperatura, double nivel) {

        if (temperatura >= 70) {

            ventiladorOn = true;

            lblCondicao.setText("ATENÇÃO: temperatura alta.");
            lblCondicao.setStyle("-fx-background-color: orange; -fx-text-fill: black;");

            registrarEvento("Temperatura alta: ventilador ligado.");

        } else if (temperatura < 65) {

            ventiladorOn = false;

            lblCondicao.setText("Temperatura em faixa normal.");
            lblCondicao.setStyle("-fx-background-color: lightgreen; -fx-text-fill: black;");

            registrarEvento("Temperatura normal.");

        } else {

            lblCondicao.setText("Faixa de transição: estado mantido.");
            lblCondicao.setStyle("-fx-background-color: khaki; -fx-text-fill: black;");
        }

        if (nivel <= 20) {

            bombaOn = true;
            valvulaOn = false;

            registrarEvento("Nível baixo: bomba ligada e válvula fechada.");

        } else if (nivel >= 90) {

            bombaOn = false;
            valvulaOn = true;

            registrarEvento("Nível alto: bomba desligada e válvula aberta.");

        }

        atualizarStatus();
    }
}