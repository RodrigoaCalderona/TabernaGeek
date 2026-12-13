package com.tabernageek;

import com.tabernageek.controller.MainController;
import com.tabernageek.dao.MySqlClienteDao;
import com.tabernageek.dao.MySqlConsolaAccesorioDao;
import com.tabernageek.dao.MySqlJuegoMesaDao;
import com.tabernageek.dao.MySqlVideojuegoDao;
import com.tabernageek.repository.ClienteRepository;
import com.tabernageek.repository.ItemRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        Scene scene = new Scene(loader.load(), 1120, 660);
        scene.getStylesheets().add(App.class.getResource("view/estilos.css").toExternalForm());

        ClienteRepository clienteRepository = new ClienteRepository(new MySqlClienteDao());
        ItemRepository itemRepository = new ItemRepository(
                new MySqlVideojuegoDao(), new MySqlJuegoMesaDao(), new MySqlConsolaAccesorioDao());

        MainController controller = loader.getController();
        controller.setRepositorios(itemRepository, clienteRepository);

        stage.setTitle("TabernaGeek - Arriendo de juegos");
        stage.setMinWidth(900);
        stage.setMinHeight(520);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}