package util;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class SingletonConnection {

    private static Connection connect;
    private SingletonConnection() {
        try {
            Properties props = new Properties();
            props.load(new FileInputStream("conf.properties"));

            String url = props.getProperty("jdbc.url");
            String user = props.getProperty("jdbc.user");
            String password = props.getProperty("jdbc.password");

            connect = DriverManager.getConnection(url, user, password);
            System.out.println("Connexion établie");

        } catch (IOException e) {
            System.out.println("Erreur fichier conf.properties");
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println("Erreur connexion DB");
            e.printStackTrace();
        }
    }

    public static Connection getInstance() {
        if (connect == null) {
            new SingletonConnection();
        }
        return connect;
    }
}