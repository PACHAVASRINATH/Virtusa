
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class PasswordValidatorGUI extends Application {

    private PasswordField passwordField = new PasswordField();
    private PasswordField confirmField = new PasswordField();
    private Label resultLabel = new Label();
    private Label strengthLabel = new Label();

    @Override
    public void start(Stage stage) {

        Label title = new Label("Password Validator");
        title.setStyle("-fx-font-size:20px;-fx-font-weight:bold;");

        passwordField.setPromptText("Enter Password");
        confirmField.setPromptText("Confirm Password");

        Button validate = new Button("Validate");
        Button reset = new Button("Reset");
        Button exit = new Button("Exit");

        validate.setOnAction(e -> validatePassword());

        reset.setOnAction(e -> {
            passwordField.clear();
            confirmField.clear();
            resultLabel.setText("");
            strengthLabel.setText("");
        });

        exit.setOnAction(e -> stage.close());

        VBox root = new VBox(12,
                title,
                new Label("Password"),
                passwordField,
                new Label("Confirm Password"),
                confirmField,
                validate,
                strengthLabel,
                resultLabel,
                reset,
                exit);

        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);

        Scene scene = new Scene(root,400,430);
        stage.setScene(scene);
        stage.setTitle("Password Validator");
        stage.show();
    }

    private void validatePassword() {

        String password = passwordField.getText();
        String confirm = confirmField.getText();

        boolean upper = false;
        boolean lower = false;
        boolean digit = false;
        boolean special = false;

        if(password.length() < 8){
            resultLabel.setText("Password must contain at least 8 characters.");
            strengthLabel.setText("Strength : Weak");
            return;
        }

        for(char ch : password.toCharArray()){

            if(Character.isUpperCase(ch))
                upper = true;
            else if(Character.isLowerCase(ch))
                lower = true;
            else if(Character.isDigit(ch))
                digit = true;
            else
                special = true;
        }

        if(!upper || !lower || !digit || !special){
            String msg = "";

            if(!upper) msg += "Missing Uppercase\n";
            if(!lower) msg += "Missing Lowercase\n";
            if(!digit) msg += "Missing Digit\n";
            if(!special) msg += "Missing Special Character\n";

            resultLabel.setText(msg);

            int score = 0;
            if(upper) score++;
            if(lower) score++;
            if(digit) score++;
            if(special) score++;

            if(score <= 2)
                strengthLabel.setText("Strength : Weak");
            else
                strengthLabel.setText("Strength : Medium");

            return;
        }

        if(!password.equals(confirm)){
            resultLabel.setText("Passwords do not match.");
            strengthLabel.setText("Strength : Strong");
            return;
        }

        resultLabel.setText("Password Accepted Successfully!");
        strengthLabel.setText("Strength : Strong");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
