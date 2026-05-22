package com.mobilecompany.gui;

import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.api.FxAssert;
import org.testfx.matcher.control.LabeledMatchers;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;

public class MainGuiTest extends ApplicationTest {

    @Override
    public void start(Stage stage) throws Exception {
        var fxmlLocation = getClass().getResource("/src/main/resources/main_view.fxml");

        if (fxmlLocation == null) {
            throw new RuntimeException("Критична помилка: Файл main_view.fxml не знайдено за вказаним шляхом!");
        }

        Parent root = FXMLLoader.load(fxmlLocation);
        stage.setScene(new Scene(root));
        stage.show();
    }

    @Test
    void should_have_add_button_with_text() {

        FxAssert.verifyThat("#addButton", LabeledMatchers.hasText("Зареєструвати"));
    }

    @Test
    void should_show_error_when_fields_empty() {

        clickOn("#addButton");

    }
}