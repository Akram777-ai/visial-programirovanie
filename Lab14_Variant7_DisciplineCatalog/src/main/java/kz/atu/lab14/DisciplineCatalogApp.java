package kz.atu.lab14;

import javafx.application.Application;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class DisciplineCatalogApp extends Application {
    private final DisciplineService service = new DisciplineService();
    private final TableView<Discipline> table = new TableView<>();
    private final TextField nameField = new TextField();
    private final TextField codeField = new TextField();
    private final TextField creditsField = new TextField();
    private final TextField semesterField = new TextField();
    private final TextField searchField = new TextField();
    private final Label status = new Label("Готово. Выберите дисциплину или заполните форму.");
    private Discipline editing;

    @Override
    public void start(Stage stage) {
        stage.setTitle("Каталог учебных дисциплин — лабораторная работа №14");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        TableColumn<Discipline, Number> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()));
        idCol.setMaxWidth(65);
        TableColumn<Discipline, String> nameCol = new TableColumn<>("Название дисциплины");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        TableColumn<Discipline, String> codeCol = new TableColumn<>("Код");
        codeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCode()));
        TableColumn<Discipline, Number> creditsCol = new TableColumn<>("Кредиты");
        creditsCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getCredits()));
        TableColumn<Discipline, String> semesterCol = new TableColumn<>("Семестр");
        semesterCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSemester()));
        table.getColumns().addAll(idCol, nameCol, codeCol, creditsCol, semesterCol);
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) fillForm(selected);
        });

        nameField.setPromptText("Например, Java-разработка");
        codeField.setPromptText("Например, JAVA401");
        creditsField.setPromptText("1–10");
        semesterField.setPromptText("1–8");
        searchField.setPromptText("Поиск по названию, коду или семестру");
        searchField.textProperty().addListener((obs, old, value) -> refresh());

        GridPane form = new GridPane();
        form.setHgap(10); form.setVgap(8); form.setPadding(new Insets(12));
        addField(form, 0, "Название:", nameField);
        addField(form, 1, "Код дисциплины:", codeField);
        addField(form, 2, "Кредиты:", creditsField);
        addField(form, 3, "Семестр:", semesterField);

        Button add = new Button("Добавить");
        Button update = new Button("Сохранить изменения");
        Button delete = new Button("Удалить выбранную");
        Button clear = new Button("Очистить форму");
        add.setOnAction(e -> add());
        update.setOnAction(e -> update());
        delete.setOnAction(e -> delete());
        clear.setOnAction(e -> clearForm());

        HBox actions = new HBox(8, add, update, delete, clear);
        HBox search = new HBox(8, new Label("Поиск:"), searchField);
        HBox.setHgrow(searchField, Priority.ALWAYS);
        VBox root = new VBox(12, titleBlock(), search, table, form, actions, status);
        root.setPadding(new Insets(16));
        root.setStyle("-fx-font-family: 'Arial'; -fx-font-size: 13px; -fx-background-color: #f5f7fb;");
        table.setPrefHeight(330);
        status.setStyle("-fx-text-fill: #245b3c; -fx-padding: 8 0 0 0;");
        refresh();
        stage.setScene(new Scene(root, 900, 720));
        stage.show();
    }

    private VBox titleBlock() {
        Label title = new Label("КАТАЛОГ УЧЕБНЫХ ДИСЦИПЛИН");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        Label subtitle = new Label("Вариант 7 • Управление записями: изменение и удаление");
        subtitle.setStyle("-fx-text-fill: #5b6575;");
        return new VBox(4, title, subtitle);
    }

    private void addField(GridPane grid, int row, String label, TextField field) {
        grid.add(new Label(label), 0, row);
        field.setMaxWidth(Double.MAX_VALUE);
        grid.add(field, 1, row);
        GridPane.setHgrow(field, Priority.ALWAYS);
    }

    private void add() {
        try {
            service.addDiscipline(nameField.getText(), codeField.getText(),
                    Integer.parseInt(creditsField.getText().trim()), semesterField.getText());
            refresh(); clearForm(); setStatus("Дисциплина успешно добавлена.");
        } catch (NumberFormatException ex) {
            setStatus("Введите целое число кредитов.");
            creditsField.requestFocus();
        } catch (IllegalArgumentException ex) { setStatus(ex.getMessage()); }
    }

    private void update() {
        if (editing == null) { setStatus("Сначала выберите запись в таблице."); return; }
        try {
            service.updateDiscipline(editing.getId(), nameField.getText(), codeField.getText(),
                    Integer.parseInt(creditsField.getText().trim()), semesterField.getText());
            refresh(); clearForm(); setStatus("Изменения сохранены.");
        } catch (NumberFormatException ex) {
            setStatus("Введите целое число кредитов.");
            creditsField.requestFocus();
        } catch (IllegalArgumentException ex) { setStatus(ex.getMessage()); }
    }

    private void delete() {
        Discipline selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) { setStatus("Выберите дисциплину для удаления."); return; }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение удаления");
        confirm.setHeaderText("Удалить дисциплину «" + selected.getName() + "»?");
        confirm.setContentText("Это действие нельзя отменить.");
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            service.deleteDiscipline(selected.getId());
            refresh(); clearForm(); setStatus("Дисциплина удалена.");
        } else setStatus("Удаление отменено. Данные сохранены.");
    }

    private void fillForm(Discipline d) {
        editing = d;
        nameField.setText(d.getName()); codeField.setText(d.getCode());
        creditsField.setText(String.valueOf(d.getCredits())); semesterField.setText(d.getSemester());
    }

    private void clearForm() {
        editing = null; table.getSelectionModel().clearSelection();
        nameField.clear(); codeField.clear(); creditsField.clear(); semesterField.clear();
    }

    private void refresh() {
        table.setItems(FXCollections.observableArrayList(service.search(searchField.getText())));
    }

    private void setStatus(String message) { status.setText(message); }
    public static void main(String[] args) { launch(args); }
}
