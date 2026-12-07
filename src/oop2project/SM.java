package oop2project;

import java.sql.*;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class SM extends Application {

    TextField loginUser;
    PasswordField loginPass;

    TextField studentId, studentName, studentEmail, studentMajor;
    TextField courseId, courseName, courseHours;

    TextField widthTxt, heightTxt;

    Button loginBtn, exitBtn;
    Button studentsBtn, coursesBtn, settingsBtn, logoutBtn;
    Button addStudentBtn, updateStudentBtn, deleteStudentBtn, displayStudentBtn, backStudentBtn;
    Button addCourseBtn, updateCourseBtn, deleteCourseBtn, displayCourseBtn, backCourseBtn;
    Button updateSettingsBtn, backSettingsBtn;

    TextArea studentOutput, courseOutput;

    Label sizeLbl;
    Label welcomeLbl;
    Label mouseLbl;
    Label statLbl;

    String url = "jdbc:mysql://localhost:3306/oop2_project";
    String dbUser = "root";
    String dbPass = "";

    public void start(Stage primaryStage) {

        Scene loginScene = createLoginScene();
        Scene homeScene = createHomeScene();
        Scene studentsScene = createStudentsScene();
        Scene coursesScene = createCoursesScene();
        Scene settingsScene = createSettingsScene();

        primaryStage.setScene(loginScene);
        primaryStage.setTitle("Login");
        primaryStage.setWidth(700);
        primaryStage.setHeight(700);
        primaryStage.show();

        primaryStage.widthProperty().addListener((obs, oldVal, newVal) -> {
            sizeLbl.setText("Window Width : " + newVal.intValue());
        });

        homeScene.setOnKeyPressed(e -> {
            if (e.getCode().toString().equals("F1")) {
                Alert a = new Alert(Alert.AlertType.INFORMATION, "Student Management System");
                a.show();
            }
        });

        homeScene.setOnMouseMoved(e -> {
            mouseLbl.setText("Mouse: X=" + (int) e.getX() + "  Y=" + (int) e.getY());
        });

        loginBtn.setOnAction(e -> {

            if (loginUser.getText().isEmpty() || loginPass.getText().isEmpty()) {
                Alert a = new Alert(Alert.AlertType.ERROR, "Please fill all fields");
                a.show();
            } else {
                try {
                    Connection con = getConnection();

                    String sql = "SELECT * FROM users WHERE username=? AND password=?";
                    PreparedStatement st = con.prepareStatement(sql);

                    st.setString(1, loginUser.getText());
                    st.setString(2, loginPass.getText());

                    ResultSet rs = st.executeQuery();

                    if (rs.next()) {
                        welcomeLbl.setText("Welcome, " + loginUser.getText() + "!");
                        try {
                            Connection con2 = getConnection();
                            Statement st2 = con2.createStatement();
                            ResultSet rs2 = st2.executeQuery("SELECT COUNT(*) FROM students");
                            rs2.next(); int sCount = rs2.getInt(1);
                            rs2 = st2.executeQuery("SELECT COUNT(*) FROM courses");
                            rs2.next(); int cCount = rs2.getInt(1);
                            statLbl.setText("Students: " + sCount + "   |   Courses: " + cCount);
                            con2.close();
                        } catch (Exception ex) { statLbl.setText("Stats unavailable"); }
                        primaryStage.setScene(homeScene);
                        primaryStage.setTitle("Home");
                    } else {
                        Alert a = new Alert(Alert.AlertType.ERROR, "Wrong username or password");
                        a.show();
                    }

                    con.close();

                } catch (Exception exp) {
                    Alert a = new Alert(Alert.AlertType.ERROR, exp.getMessage());
                    a.show();
                }
            }
        });

        exitBtn.setOnAction(e -> {
            primaryStage.close();
        });

        studentsBtn.setOnAction(e -> {
            primaryStage.setScene(studentsScene);
            primaryStage.setTitle("Students");
        });

        coursesBtn.setOnAction(e -> {
            primaryStage.setScene(coursesScene);
            primaryStage.setTitle("Courses");
        });

        settingsBtn.setOnAction(e -> {
            primaryStage.setScene(settingsScene);
            primaryStage.setTitle("Settings");
        });

        logoutBtn.setOnAction(e -> {
            loginUser.clear();
            loginPass.clear();
            primaryStage.setScene(loginScene);
            primaryStage.setTitle("Login");
        });

        backStudentBtn.setOnAction(e -> {
            try {
                Connection con = getConnection();
                Statement st = con.createStatement();
                ResultSet rs2 = st.executeQuery("SELECT COUNT(*) FROM students");
                rs2.next(); int sCount = rs2.getInt(1);
                rs2 = st.executeQuery("SELECT COUNT(*) FROM courses");
                rs2.next(); int cCount = rs2.getInt(1);
                statLbl.setText("Students: " + sCount + "   |   Courses: " + cCount);
                con.close();
            } catch (Exception ex) { statLbl.setText("Stats unavailable"); }
            primaryStage.setScene(homeScene);
            primaryStage.setTitle("Home");
        });

        backCourseBtn.setOnAction(e -> {
            try {
                Connection con = getConnection();
                Statement st = con.createStatement();
                ResultSet rs2 = st.executeQuery("SELECT COUNT(*) FROM students");
                rs2.next(); int sCount = rs2.getInt(1);
                rs2 = st.executeQuery("SELECT COUNT(*) FROM courses");
                rs2.next(); int cCount = rs2.getInt(1);
                statLbl.setText("Students: " + sCount + "   |   Courses: " + cCount);
                con.close();
            } catch (Exception ex) { statLbl.setText("Stats unavailable"); }
            primaryStage.setScene(homeScene);
            primaryStage.setTitle("Home");
        });

        backSettingsBtn.setOnAction(e -> {
            primaryStage.setScene(homeScene);
            primaryStage.setTitle("Home");
        });

        addStudentBtn.setOnAction(e -> {

            if (studentId.getText().isEmpty() || studentName.getText().isEmpty()
                    || studentEmail.getText().isEmpty() || studentMajor.getText().isEmpty()) {

                Alert a = new Alert(Alert.AlertType.ERROR, "Please fill all fields");
                a.show();

            } else {
                try {
                    Connection con = getConnection();

                    String sql = "INSERT INTO students VALUES(?,?,?,?)";
                    PreparedStatement st = con.prepareStatement(sql);

                    st.setInt(1, Integer.parseInt(studentId.getText()));
                    st.setString(2, studentName.getText());
                    st.setString(3, studentEmail.getText());
                    st.setString(4, studentMajor.getText());

                    st.executeUpdate();

                    Alert a = new Alert(Alert.AlertType.INFORMATION, "Student Added");
                    a.show();

                    con.close();

                } catch (Exception exp) {
                    Alert a = new Alert(Alert.AlertType.ERROR, exp.getMessage());
                    a.show();
                }
            }
        });

        updateStudentBtn.setOnAction(e -> {

            if (studentId.getText().isEmpty()) {
                Alert a = new Alert(Alert.AlertType.ERROR, "Enter student ID");
                a.show();
            } else {
                try {
                    Connection con = getConnection();

                    String sql = "UPDATE students SET name=?, email=?, major=? WHERE id=?";
                    PreparedStatement st = con.prepareStatement(sql);

                    st.setString(1, studentName.getText());
                    st.setString(2, studentEmail.getText());
                    st.setString(3, studentMajor.getText());
                    st.setInt(4, Integer.parseInt(studentId.getText()));

                    st.executeUpdate();

                    Alert a = new Alert(Alert.AlertType.INFORMATION, "Student Updated");
                    a.show();

                    con.close();

                } catch (Exception exp) {
                    Alert a = new Alert(Alert.AlertType.ERROR, exp.getMessage());
                    a.show();
                }
            }
        });

        deleteStudentBtn.setOnAction(e -> {

            if (studentId.getText().isEmpty()) {
                Alert a = new Alert(Alert.AlertType.ERROR, "Enter student ID");
                a.show();
            } else {
                try {
                    Connection con = getConnection();


                    String sql = "DELETE FROM courses WHERE id=?";
                    PreparedStatement st = con.prepareStatement(sql);

                    st.setInt(1, Integer.parseInt(courseId.getText()));

                    st.executeUpdate();
                    Alert a= new Alert(Alert.AlertType.INFORMATION,"students delete");
                    a.show();
                    
                   

                } catch (Exception exp) {
                    Alert a = new Alert(Alert.AlertType.ERROR, exp.getMessage());
                    a.show();
                }
            }
        });

        displayStudentBtn.setOnAction(e -> {

            String data = "";

            try {
                Connection con = getConnection();

                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery("SELECT * FROM students");

                while (rs.next()) {
                    data += "ID: " + rs.getInt("id") + "\n";
                    data += "Name: " + rs.getString("name") + "\n";
                    data += "Email: " + rs.getString("email") + "\n";
                    data += "Major: " + rs.getString("major") + "\n";
                    data += "----------------------\n";
                }

                studentOutput.setText(data);

                con.close();

            } catch (Exception exp) {
                studentOutput.setText(exp.getMessage());
            }
        });

        addCourseBtn.setOnAction(e -> {

            if (courseId.getText().isEmpty() || courseName.getText().isEmpty()
                    || courseHours.getText().isEmpty()) {

                Alert a = new Alert(Alert.AlertType.ERROR, "Please fill all fields");
                a.show();

            } else {
                try {
                    Connection con = getConnection();

                    String sql = "INSERT INTO courses VALUES(?,?,?)";
                    PreparedStatement st = con.prepareStatement(sql);

                    st.setInt(1, Integer.parseInt(courseId.getText()));
                    st.setString(2, courseName.getText());
                    st.setInt(3, Integer.parseInt(courseHours.getText()));

                    st.executeUpdate();

                    Alert a = new Alert(Alert.AlertType.INFORMATION, "Course Added");
                    a.show();

                    con.close();

                } catch (Exception exp) {
                    Alert a = new Alert(Alert.AlertType.ERROR, exp.getMessage());
                    a.show();
                }
            }
        });

        updateCourseBtn.setOnAction(e -> {

            if (courseId.getText().isEmpty()) {
                Alert a = new Alert(Alert.AlertType.ERROR, "Enter course ID");
                a.show();
            } else {
                try {
                    Connection con = getConnection();

                    String sql = "UPDATE courses SET course_name=?, hours=? WHERE id=?";
                    PreparedStatement st = con.prepareStatement(sql);

                    st.setString(1, courseName.getText());
                    st.setInt(2, Integer.parseInt(courseHours.getText()));
                    st.setInt(3, Integer.parseInt(courseId.getText()));

                    st.executeUpdate();

                    Alert a = new Alert(Alert.AlertType.INFORMATION, "Course Updated");
                    a.show();

                    con.close();

                } catch (Exception exp) {
                    Alert a = new Alert(Alert.AlertType.ERROR, exp.getMessage());
                    a.show();
                }
            }
        });

        deleteCourseBtn.setOnAction(e -> {

            if (courseId.getText().isEmpty()) {
                Alert a = new Alert(Alert.AlertType.ERROR, "Enter course ID");
                a.show();
            } else {
                try {
                    Connection con = getConnection();

                    String sql = "DELETE FROM courses WHERE id=?";
                    PreparedStatement st = con.prepareStatement(sql);

                    st.setInt(1, Integer.parseInt(courseId.getText()));

                    st.executeUpdate();

                    Alert a = new Alert(Alert.AlertType.INFORMATION, "Course Deleted");
                    a.show();

                    con.close();

                } catch (Exception exp) {
                    Alert a = new Alert(Alert.AlertType.ERROR, exp.getMessage());
                    a.show();
                }
            }
        });

        displayCourseBtn.setOnAction(e -> {

            String data = "";

            try {
                Connection con = getConnection();

                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery("SELECT * FROM courses");

                while (rs.next()) {
                    data += "ID: " + rs.getInt("id") + "\n";
                    data += "Course: " + rs.getString("course_name") + "\n";
                    data += "Hours: " + rs.getInt("hours") + "\n";
                    data += "----------------------\n";
                }

                courseOutput.setText(data);

                con.close();

            } catch (Exception exp) {
                courseOutput.setText(exp.getMessage());
            }
        });

        updateSettingsBtn.setOnAction(e -> {

            if (widthTxt.getText().isEmpty() || heightTxt.getText().isEmpty()) {
                Alert a = new Alert(Alert.AlertType.ERROR, "Please fill all fields");
                a.show();
            } else {
                try {
                    primaryStage.setWidth(Double.parseDouble(widthTxt.getText()));
                    primaryStage.setHeight(Double.parseDouble(heightTxt.getText()));
                } catch (Exception exp) {
                    Alert a = new Alert(Alert.AlertType.ERROR, "Invalid input");
                    a.show();
                }
            }
        });
    }

    public Connection getConnection() throws Exception {
        return DriverManager.getConnection(url, dbUser, dbPass);
    }

    public Scene createLoginScene() {

        Label title = new Label("Login Page");
        title.setStyle("-fx-font-size:22;");

        Label userLbl = new Label("Username:");
        Label passLbl = new Label("Password:");

        loginUser = new TextField();
        loginPass = new PasswordField();

        loginBtn = new Button("Login");
        exitBtn = new Button("Exit");

        loginBtn.setStyle("-fx-background-color:#d9ead3;");
        exitBtn.setStyle("-fx-background-color:#f4cccc;");

        GridPane root1 = new GridPane();

        root1.add(title, 0, 0, 2, 1);
        root1.add(userLbl, 0, 1);
        root1.add(loginUser, 1, 1);
        root1.add(passLbl, 0, 2);
        root1.add(loginPass, 1, 2);
        root1.add(loginBtn, 0, 3);
        root1.add(exitBtn, 1, 3);

        root1.setAlignment(Pos.CENTER);
        root1.setVgap(15);
        root1.setHgap(15);
        root1.setPadding(new Insets(20));
        root1.setStyle("-fx-background-color:#f5f5f5;");

        Scene s1 = new Scene(root1);
        return s1;
    }

    public Scene createHomeScene() {

        Label title = new Label("Student Management System");
        title.setStyle("-fx-font-size:22;");

        welcomeLbl = new Label("Welcome!");
        welcomeLbl.setStyle("-fx-font-size:14;");

        sizeLbl = new Label("Window Width : ");

        mouseLbl = new Label("Move mouse over window");
        mouseLbl.setStyle("-fx-text-fill:#888888;");

        statLbl = new Label("Loading stats...");
        statLbl.setStyle("-fx-font-size:13;");

        studentsBtn = new Button("Students");
        coursesBtn = new Button("Courses");
        settingsBtn = new Button("Settings");
        logoutBtn = new Button("Logout");

        studentsBtn.setPrefSize(140, 35);
        coursesBtn.setPrefSize(140, 35);
        settingsBtn.setPrefSize(140, 35);
        logoutBtn.setPrefSize(140, 35);

        studentsBtn.setStyle("-fx-background-color:#cfe2f3;");
        coursesBtn.setStyle("-fx-background-color:#cfe2f3;");
        settingsBtn.setStyle("-fx-background-color:#eadcf8;");
        logoutBtn.setStyle("-fx-background-color:#f4cccc;");

        VBox root2 = new VBox(title, welcomeLbl, sizeLbl, mouseLbl, statLbl, studentsBtn, coursesBtn, settingsBtn, logoutBtn);
        root2.setAlignment(Pos.CENTER);
        root2.setSpacing(15);
        root2.setPadding(new Insets(30));
        root2.setStyle("-fx-background-color:#f5f5f5;");

        Scene s2 = new Scene(root2);
        return s2;
    }

    public Scene createStudentsScene() {

        Label title = new Label("Students Page");
        title.setStyle("-fx-font-size:22;");

        Label idLbl = new Label("ID:");
        Label nameLbl = new Label("Name:");
        Label emailLbl = new Label("Email:");
        Label majorLbl = new Label("Major:");

        studentId = new TextField();
        studentName = new TextField();
        studentEmail = new TextField();
        studentMajor = new TextField();

        addStudentBtn = new Button("Add");
        updateStudentBtn = new Button("Update");
        deleteStudentBtn = new Button("Delete");
        displayStudentBtn = new Button("Display");
        backStudentBtn = new Button("Back");

        addStudentBtn.setStyle("-fx-background-color:#d9ead3;");
        updateStudentBtn.setStyle("-fx-background-color:#fff2cc;");
        deleteStudentBtn.setStyle("-fx-background-color:#f4cccc;");
        displayStudentBtn.setStyle("-fx-background-color:#cfe2f3;");
        backStudentBtn.setStyle("-fx-background-color:#dddddd;");

        studentOutput = new TextArea();

        GridPane root3 = new GridPane();

        root3.add(idLbl, 0, 0);
        root3.add(studentId, 1, 0);
        root3.add(nameLbl, 0, 1);
        root3.add(studentName, 1, 1);
        root3.add(emailLbl, 0, 2);
        root3.add(studentEmail, 1, 2);
        root3.add(majorLbl, 0, 3);
        root3.add(studentMajor, 1, 3);

        root3.setVgap(10);
        root3.setHgap(10);
        root3.setAlignment(Pos.CENTER);
        root3.setPadding(new Insets(15));
        root3.setStyle("-fx-background-color:white;");

        HBox root4 = new HBox(addStudentBtn, updateStudentBtn, deleteStudentBtn,
                displayStudentBtn, backStudentBtn);
        root4.setSpacing(10);
        root4.setAlignment(Pos.CENTER);

        VBox root5 = new VBox(title, root3, root4, studentOutput);
        root5.setSpacing(20);
        root5.setPadding(new Insets(20));
        root5.setAlignment(Pos.CENTER);
        root5.setStyle("-fx-background-color:#f5f5f5;");

        Scene s3 = new Scene(root5);
        return s3;
    }

    public Scene createCoursesScene() {

        Label title = new Label("Courses Page");
        title.setStyle("-fx-font-size:22;");

        Label idLbl = new Label("ID:");
        Label nameLbl = new Label("Course Name:");
        Label hoursLbl = new Label("Hours:");

        courseId = new TextField();
        courseName = new TextField();
        courseHours = new TextField();

        addCourseBtn = new Button("Add");
        updateCourseBtn = new Button("Update");
        deleteCourseBtn = new Button("Delete");
        displayCourseBtn = new Button("Display");
        backCourseBtn = new Button("Back");

        addCourseBtn.setStyle("-fx-background-color:#d9ead3;");
        updateCourseBtn.setStyle("-fx-background-color:#fff2cc;");
        deleteCourseBtn.setStyle("-fx-background-color:#f4cccc;");
        displayCourseBtn.setStyle("-fx-background-color:#cfe2f3;");
        backCourseBtn.setStyle("-fx-background-color:#dddddd;");

        courseOutput = new TextArea();

        GridPane root3 = new GridPane();

        root3.add(idLbl, 0, 0);
        root3.add(courseId, 1, 0);
        root3.add(nameLbl, 0, 1);
        root3.add(courseName, 1, 1);
        root3.add(hoursLbl, 0, 2);
        root3.add(courseHours, 1, 2);

        root3.setVgap(10);
        root3.setHgap(10);
        root3.setAlignment(Pos.CENTER);
        root3.setPadding(new Insets(15));
        root3.setStyle("-fx-background-color:white;");

        HBox root4 = new HBox(addCourseBtn, updateCourseBtn, deleteCourseBtn,
                displayCourseBtn, backCourseBtn);
        root4.setSpacing(10);
        root4.setAlignment(Pos.CENTER);

        VBox root8 = new VBox(title, root3, root4, courseOutput);
        root8.setSpacing(20);
        root8.setPadding(new Insets(20));
        root8.setAlignment(Pos.CENTER);
        root8.setStyle("-fx-background-color:#f5f5f5;");

        Scene s4 = new Scene(root8);
        return s4;
    }

    public Scene createSettingsScene() {

        Label title = new Label("Settings Page");
        title.setStyle("-fx-font-size:22;");

        Label widthLbl = new Label("Width:");
        Label heightLbl = new Label("Height:");

        widthTxt = new TextField();
        heightTxt = new TextField();

        updateSettingsBtn = new Button("Update");
        backSettingsBtn = new Button("Back");

        updateSettingsBtn.setStyle("-fx-background-color:#d9ead3;");
        backSettingsBtn.setStyle("-fx-background-color:#dddddd;");

        GridPane root5 = new GridPane();

        root5.add(title, 0, 0, 2, 1);
        root5.add(widthLbl, 0, 1);
        root5.add(widthTxt, 1, 1);
        root5.add(heightLbl, 0, 2);
        root5.add(heightTxt, 1, 2);
        root5.add(updateSettingsBtn, 0, 3);
        root5.add(backSettingsBtn, 1, 3);

        root5.setAlignment(Pos.CENTER);
        root5.setVgap(15);
        root5.setHgap(15);
        root5.setPadding(new Insets(20));
        root5.setStyle("-fx-background-color:#f5f5f5;");

        Scene s5 = new Scene(root5);
        return s5;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
