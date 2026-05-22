package com.mobilecompany.gui;

import com.mobilecompany.service.MobileCompany;
import com.mobilecompany.model.*;
import com.mobilecompany.repository.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.UUID;

public class MainController {
    private static final Logger logger = LoggerFactory.getLogger(MainController.class);

    @FXML private TableView<Tariff> tariffTable;
    @FXML private TableColumn<Tariff, String> colName, colType;
    @FXML private TableColumn<Tariff, Double> colPrice, colInternet;
    @FXML private TableColumn<Tariff, Integer> colMinutes, colSms, colClients;

    @FXML private TextField newNameField, newPriceField, newMinField, newGbField, newSmsField;
    @FXML private TextField clientNameField, clientPhoneField, clientEmailField;
    @FXML private TextField minPriceField, maxPriceField, minGbSearchField;
    @FXML private ChoiceBox<String> typeChoiceBox;
    @FXML private Label clientCountLabel;

    @FXML private VBox extraFieldsBox;
    private CheckBox opt1, opt2, opt3;

    private final TariffRepository tariffRepo = new TariffRepository();
    private final ClientRepository clientRepo = new ClientRepository(tariffRepo);
    private ObservableList<Tariff> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        logger.info("Запуск інтерфейсу користувача...");
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("monthlyPrice"));
        colMinutes.setCellValueFactory(new PropertyValueFactory<>("includedMinutes"));
        colInternet.setCellValueFactory(new PropertyValueFactory<>("includedInternetGB"));
        colSms.setCellValueFactory(new PropertyValueFactory<>("includedSms"));
        colClients.setCellValueFactory(new PropertyValueFactory<>("clientCount"));

        colType.setCellValueFactory(cellData -> {
            String className = cellData.getValue().getClass().getSimpleName();
            return new SimpleStringProperty(className.replace("Tariff", ""));
        });

        typeChoiceBox.setItems(FXCollections.observableArrayList("Base", "Business", "Premium"));
        typeChoiceBox.setValue("Base");
        typeChoiceBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> updateExtraFields(newVal));

        tariffTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                newNameField.setText(newVal.getName());
                newPriceField.setText(String.valueOf(newVal.getMonthlyPrice()));
                newMinField.setText(String.valueOf(newVal.getIncludedMinutes()));
                newGbField.setText(String.valueOf(newVal.getIncludedInternetGB()));
                newSmsField.setText(String.valueOf(newVal.getIncludedSms()));
            }
        });

        updateExtraFields("Base");
        loadData();
    }

    private void updateExtraFields(String type) {
        extraFieldsBox.getChildren().clear();
        opt1 = new CheckBox(); opt2 = new CheckBox(); opt3 = new CheckBox();
        if ("Business".equals(type)) {
            opt1.setText("Корп. сервіси"); opt2.setText("Конференції"); opt3.setText("Менеджер");
            extraFieldsBox.getChildren().addAll(opt1, opt2, opt3);
        } else if ("Premium".equals(type)) {
            opt1.setText("Міжнар. дзвінки"); opt2.setText("Розваги"); opt3.setText("Пріоритет");
            extraFieldsBox.getChildren().addAll(opt1, opt2, opt3);
        } else {
            opt1.setText("Роумінг"); opt2.setText("Соцмережі");
            extraFieldsBox.getChildren().addAll(opt1, opt2);
        }
    }

    @FXML
    private void loadData() {
        logger.debug("Оновлення даних у таблиці.");
        data.setAll(tariffRepo.findAll());
        tariffTable.setItems(data);
        updateTotalStats(data);
    }

    @FXML
    private void onSearchClick() {
        logger.info("Виконання пошуку тарифів за фільтрами.");
        try {
            double minP = minPriceField.getText().isEmpty() ? 0 : Double.parseDouble(minPriceField.getText());
            double maxP = maxPriceField.getText().isEmpty() ? Double.MAX_VALUE : Double.parseDouble(maxPriceField.getText());
            double minGb = minGbSearchField.getText().isEmpty() ? 0 : Double.parseDouble(minGbSearchField.getText());

            ObservableList<Tariff> filtered = data.filtered(t ->
                    t.getMonthlyPrice() >= minP && t.getMonthlyPrice() <= maxP && t.getIncludedInternetGB() >= minGb);

            tariffTable.setItems(filtered);
            updateTotalStats(filtered);
            logger.info("Фільтрація завершена. Відображено {} результатів.", filtered.size());
        } catch (NumberFormatException e) {
            logger.warn("Помилка введення при пошуку: {}", e.getMessage());
            showError("Помилка", "Введіть коректні числа для пошуку.");
        }
    }

    private boolean isTariffInputValid() {
        StringBuilder errorMessage = new StringBuilder();

        if (newNameField.getText() == null || newNameField.getText().trim().isEmpty()) {
            errorMessage.append("Назва тарифу не може бути порожньою!\n");
        }

        try {
            double price = Double.parseDouble(newPriceField.getText());
            if (price < 0) errorMessage.append("Ціна не може бути від'ємною!\n");
        } catch (NumberFormatException e) {
            errorMessage.append("Некоректний формат ціни (введіть число)!\n");
        }

        try {
            int min = Integer.parseInt(newMinField.getText());
            if (min < 0) errorMessage.append("Кількість хвилин не може бути меншою за 0!\n");
        } catch (NumberFormatException e) {
            errorMessage.append("Хвилини мають бути цілим числом!\n");
        }

        try {
            double gb = Double.parseDouble(newGbField.getText());
            if (gb < 0) errorMessage.append("Обсяг інтернету (ГБ) не може бути меншим за 0!\n");
        } catch (NumberFormatException e) {
            errorMessage.append("Некоректний формат ГБ (використовуйте крапку для дробів)!\n");
        }

        try {
            int sms = Integer.parseInt(newSmsField.getText());
            if (sms < 0) errorMessage.append("Кількість SMS не може бути меншою за 0!\n");
        } catch (NumberFormatException e) {
            errorMessage.append("Кількість SMS має бути цілим числом!\n");
        }

        if (typeChoiceBox.getValue() == null) {
            errorMessage.append("Виберіть тип тарифу!\n");
        }

        if (errorMessage.length() == 0) {
            return true;
        } else {
            showError("Помилка заповнення тарифу", errorMessage.toString());
            return false;
        }
    }

    @FXML
    private void onAddTariff() {
        logger.info("Спроба додавання нового тарифу...");

        if (!isTariffInputValid()) {
            return; 
        }

        try {
            String name = newNameField.getText();
            double price = Double.parseDouble(newPriceField.getText());
            int min = Integer.parseInt(newMinField.getText());
            double gb = Double.parseDouble(newGbField.getText());
            int sms = Integer.parseInt(newSmsField.getText());
            String type = typeChoiceBox.getValue();
            String id = UUID.randomUUID().toString();

            Tariff t;
            switch (type) {
                case "Business":
                    t = new BusinessTariff(id, name, price, min, sms, gb, opt1.isSelected(), opt2.isSelected(), opt3.isSelected());
                    break;
                case "Premium":
                    t = new PremiumTariff(id, name, price, min, sms, gb, opt1.isSelected(), opt2.isSelected(), opt3.isSelected());
                    break;
                default:
                    t = new BaseTariff(id, name, price, min, sms, gb, opt1.isSelected(), opt2.isSelected());
                    break;
            }

            tariffRepo.save(t);
            logger.info("Новий тариф успішно додано: {}", name);
            loadData();
            clearFields();

        } catch (Exception e) {
            logger.error("Критична помилка при збереженні в БД: {}", e.getMessage());
            showError("Помилка бази даних", "Не вдалося зберегти тариф у базу даних.");
        }
    }

    @FXML
    private void onEditTariff() {
        Tariff selected = tariffTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            logger.warn("Спроба редагування без вибору тарифу.");
            showError("Помилка", "Оберіть тариф!");
            return;
        }
        logger.info("Редагування тарифу ID={}", selected.getId());
        try {
            String name = newNameField.getText();
            double price = Double.parseDouble(newPriceField.getText());
            int minutes = Integer.parseInt(newMinField.getText());
            double internet = Double.parseDouble(newGbField.getText());
            int sms = Integer.parseInt(newSmsField.getText());

            if (tariffRepo.update(selected.getId(), name, price, minutes, internet, sms)) {
                selected.setName(name);
                selected.setMonthlyPrice(price);
                selected.setIncludedMinutes(minutes);
                selected.setIncludedInternetGB(internet);
                selected.setIncludedSms(sms);
                tariffTable.refresh();
                updateTotalStats(data);
                clearFields();
                logger.info("Зміни збережено для тарифу '{}'", name);
            }
        } catch (NumberFormatException e) {
            logger.warn("Помилка формату при редагуванні.");
            showError("Помилка", "Перевірте числові поля.");
        }
    }

    private boolean isInputValid(String name, String phone, String email) {
        String errorMessage = "";

        if (name == null || name.trim().isEmpty()) {
            errorMessage += "Введіть ім'я\n";
        }

        if (phone == null || !phone.matches("\\+?\\d{10,12}")) {
            errorMessage += "Некоректний формат телефону (має бути 10-12 цифр)!\n";
        }

        if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            errorMessage += "Некоректний формат Email!\n";
        }

        if (errorMessage.isEmpty()) {
            return true;
        } else {

            showError("Помилка заповнення", errorMessage);
            return false;
        }
    }

    @FXML
    private void onAddClient() {

        Tariff selected = (Tariff) tariffTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showError("Помилка", "Будь ласка, виберіть тариф у таблиці!");
            return;
        }

        String name = clientNameField.getText();
        String phone = clientPhoneField.getText();
        String email = clientEmailField.getText();

        if (isInputValid(name, phone, email)) {
            Client newClient = new Client(name, phone, email, selected);
            ClientRepository.save(newClient);

            logger.info("Клієнта {} додано до тарифу {}", name, selected.getName());

            clientNameField.clear();
            clientPhoneField.clear();
            clientEmailField.clear();

            loadData();
        }
    }


    @FXML
    private void onDeleteClick() {
        Tariff selected = tariffTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            logger.warn("Видалення тарифу ID={}", selected.getId());
            tariffRepo.delete(selected.getId());
            loadData();
        } else {
            showError("Помилка", "Оберіть тариф!");
        }
    }

    private void updateTotalStats(ObservableList<Tariff> currentList) {
        MobileCompany company = new MobileCompany("Nadiia Telecom", currentList);
        clientCountLabel.setText("Всього клієнтів: " + company.calculateTotalClients());
    }

    private void clearFields() {
        newNameField.clear(); newPriceField.clear(); newMinField.clear();
        newGbField.clear(); newSmsField.clear();
    }

    private void showError(String t, String m) {
        Alert a = new Alert(Alert.AlertType.ERROR); a.setTitle(t); a.setContentText(m); a.show();
    }
}