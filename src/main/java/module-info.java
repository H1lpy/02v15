module ru.demo.sessia15 {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.hibernate.orm.core;
    requires jakarta.persistence;
    requires java.desktop;
    requires java.naming;

    opens ru.demo.sessia15 to javafx.fxml;
    exports ru.demo.sessia15;
    opens ru.demo.sessia15.model to org.hibernate.orm.core, javafx.base;
}