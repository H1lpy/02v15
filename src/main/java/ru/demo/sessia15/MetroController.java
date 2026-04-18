package ru.demo.sessia15;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import ru.demo.sessia15.model.MetroLine;
import ru.demo.sessia15.repository.MetroLineDao;

import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class MetroController implements Initializable {

    @FXML public TableColumn<MetroLine, String> numberpp;
    @FXML public TableColumn<MetroLine, Integer> lineCode;
    @FXML public TableColumn<MetroLine, String> lineName;
    @FXML public TableColumn<MetroLine, Integer> stationsCount;
    @FXML public TableColumn<MetroLine, Double> length;
    @FXML public TableView<MetroLine> tableView;
    @FXML private TextField searchByNameField;
    @FXML private TextField filterByCodeField;
    @FXML private ComboBox<String> sortComboBox;

    private MetroLineDao metroLineDao = new MetroLineDao();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setCellTable();
        initSortComboBox();
        setupListeners();
        filterData();
    }

    private void setCellTable() {
        numberpp.setCellValueFactory(new PropertyValueFactory<>("id"));
        lineCode.setCellValueFactory(new PropertyValueFactory<>("lineCode"));
        lineName.setCellValueFactory(new PropertyValueFactory<>("lineName"));
        stationsCount.setCellValueFactory(new PropertyValueFactory<>("stationsCount"));
        length.setCellValueFactory(new PropertyValueFactory<>("length"));
    }

    private void initSortComboBox() {
        sortComboBox.getItems().addAll("Без сортировки", "По возрастанию", "По убыванию");
        sortComboBox.setValue("Без сортировки");
    }

    private void setupListeners() {
        searchByNameField.textProperty().addListener((obs, old, val) -> filterData());
        filterByCodeField.textProperty().addListener((obs, old, val) -> filterData());
        sortComboBox.valueProperty().addListener((obs, old, val) -> filterData());
    }

    private void filterData() {
        List<MetroLine> lines = metroLineDao.findAll();

        // Поиск по названию
        String searchText = searchByNameField.getText();
        if (searchText != null && !searchText.isEmpty()) {
            lines = lines.stream()
                    .filter(l -> l.getLineName() != null && l.getLineName().toLowerCase().contains(searchText.toLowerCase()))
                    .collect(Collectors.toList());
        }

        // Фильтрация по коду линии метро
        String codeText = filterByCodeField.getText();
        if (codeText != null && !codeText.isEmpty()) {
            try {
                int code = Integer.parseInt(codeText);
                lines = lines.stream()
                        .filter(l -> l.getLineCode() == code)
                        .collect(Collectors.toList());
            } catch (NumberFormatException e) {
                System.err.println("Ошибка: код линии должен быть числом");
            }
        }

        // Сортировка по протяженности линии
        String sortValue = sortComboBox.getValue();
        if (sortValue != null) {
            if (sortValue.equals("По возрастанию")) {
                lines.sort((l1, l2) -> Double.compare(l1.getLength(), l2.getLength()));
            } else if (sortValue.equals("По убыванию")) {
                lines.sort((l1, l2) -> Double.compare(l2.getLength(), l1.getLength()));
            }
        }

        tableView.getItems().clear();
        tableView.getItems().addAll(lines);
    }

    @FXML
    public void onAddClick(ActionEvent event) {
        showAddDialog();
        filterData();
    }

    @FXML
    public void onRemoveClick(ActionEvent event) {
        MetroLine selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите запись для удаления", Alert.AlertType.ERROR);
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Подтверждение удаления");
        alert.setHeaderText("Удаление записи");
        alert.setContentText("Вы действительно хотите удалить линию \"" + selected.getLineName() + "\"?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            metroLineDao.delete(selected);
            filterData();
            showAlert("Успех", "Запись успешно удалена", Alert.AlertType.INFORMATION);
        }
    }

    @FXML
    public void onUpdateClick(ActionEvent event) {
        MetroLine selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите запись для изменения", Alert.AlertType.ERROR);
            return;
        }
        showEditDialog(selected);
        filterData();
    }

    private void showAddDialog() {
        Dialog<MetroLine> dialog = new Dialog<>();
        dialog.setTitle("Добавление линии метро");
        dialog.setHeaderText("Введите данные линии метро");

        TextField lineCodeField = new TextField();
        lineCodeField.setPromptText("Код линии метро");
        TextField lineNameField = new TextField();
        lineNameField.setPromptText("Название");
        TextField stationsCountField = new TextField();
        stationsCountField.setPromptText("Количество станций");
        TextField lengthField = new TextField();
        lengthField.setPromptText("Протяженность линии");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20));
        grid.add(new Label("Код линии метро:"), 0, 0);
        grid.add(lineCodeField, 1, 0);
        grid.add(new Label("Название:"), 0, 1);
        grid.add(lineNameField, 1, 1);
        grid.add(new Label("Количество станций:"), 0, 2);
        grid.add(stationsCountField, 1, 2);
        grid.add(new Label("Протяженность линии:"), 0, 3);
        grid.add(lengthField, 1, 3);

        dialog.getDialogPane().setContent(grid);

        ButtonType saveBtn = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        dialog.setResultConverter(button -> {
            if (button == saveBtn) {
                try {
                    int lineCode = Integer.parseInt(lineCodeField.getText());
                    int stationsCount = Integer.parseInt(stationsCountField.getText());
                    double length = Double.parseDouble(lengthField.getText());
                    return new MetroLine(lineCode, lineNameField.getText(), stationsCount, length);
                } catch (NumberFormatException e) {
                    showAlert("Ошибка", "Проверьте правильность ввода числовых полей", Alert.AlertType.ERROR);
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(line -> {
            metroLineDao.save(line);
            showAlert("Успех", "Линия метро успешно добавлена", Alert.AlertType.INFORMATION);
        });
    }

    private void showEditDialog(MetroLine line) {
        Dialog<MetroLine> dialog = new Dialog<>();
        dialog.setTitle("Редактирование линии метро");
        dialog.setHeaderText("Измените данные линии метро");

        TextField lineCodeField = new TextField(String.valueOf(line.getLineCode()));
        TextField lineNameField = new TextField(line.getLineName());
        TextField stationsCountField = new TextField(String.valueOf(line.getStationsCount()));
        TextField lengthField = new TextField(String.valueOf(line.getLength()));

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20));
        grid.add(new Label("Код линии метро:"), 0, 0);
        grid.add(lineCodeField, 1, 0);
        grid.add(new Label("Название:"), 0, 1);
        grid.add(lineNameField, 1, 1);
        grid.add(new Label("Количество станций:"), 0, 2);
        grid.add(stationsCountField, 1, 2);
        grid.add(new Label("Протяженность линии:"), 0, 3);
        grid.add(lengthField, 1, 3);

        dialog.getDialogPane().setContent(grid);

        ButtonType saveBtn = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        dialog.setResultConverter(button -> {
            if (button == saveBtn) {
                try {
                    line.setLineCode(Integer.parseInt(lineCodeField.getText()));
                    line.setLineName(lineNameField.getText());
                    line.setStationsCount(Integer.parseInt(stationsCountField.getText()));
                    line.setLength(Double.parseDouble(lengthField.getText()));
                    return line;
                } catch (NumberFormatException e) {
                    showAlert("Ошибка", "Проверьте правильность ввода числовых полей", Alert.AlertType.ERROR);
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(updated -> {
            metroLineDao.update(updated);
            showAlert("Успех", "Линия метро успешно обновлена", Alert.AlertType.INFORMATION);
        });
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}