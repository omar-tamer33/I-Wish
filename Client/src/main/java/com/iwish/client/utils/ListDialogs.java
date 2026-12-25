/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.client.utils;

import com.iwish.client.App;
import com.iwish.client.controllers.components.EditListController;
import com.iwish.client.controllers.components.ListDialog;
import com.iwish.client.controllers.components.NewListController;
import com.iwish.client.services.ListService;
import dto.response.ListResponse;
import java.util.List;
import java.util.function.Consumer;
import javafx.application.Platform;
import javafx.stage.Window;
import models.WishList;

/**
 *
 * @author Hany
 */
public class ListDialogs {
    private static final String NEW_LIST_FXML = "/views/components/newList.fxml";
    private static final String EDIT_LIST_FXML = "/views/components/editList.fxml";
    private static final ListService service = new ListService();

    private ListDialogs() { }

    private interface Call {
        ListResponse run() throws Exception;
    }

    private static void runRequest(Call call, ListDialog dialog, String doneMessage,
                                   Consumer<List<WishList>> onChanged) {
        dialog.setBusy(true);
        Thread thread = new Thread(() -> {
            try {
                ListResponse response = call.run();
                Platform.runLater(() -> {
                    if (response.isSuccess()) {
                        dialog.close();
                        App.showToast(doneMessage, true);
                        onChanged.accept(response.getLists());
                    } else {
                        dialog.setBusy(false);
                        dialog.showError(response.getMessage());
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    dialog.setBusy(false);
                    dialog.showError("Could not reach the server.");
                });
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    public static void openNewList(Window owner, Consumer<List<WishList>> onChanged) {
        DialogHelper.<NewListController>show(NEW_LIST_FXML, owner, c ->
                c.setData(name -> runRequest(
                        () -> service.createList(name), c,
                        "List created.", onChanged)));
    }

    public static void openEditList(Window owner, WishList list,
                                    Consumer<List<WishList>> onChanged) {
        DialogHelper.<EditListController>show(EDIT_LIST_FXML, owner, c ->
                c.setData(list.getName(), list.getProtectedWishes(),
                        list.getProtectedTotal(),
                        newName -> runRequest(
                                () -> service.renameList(list.getId(), newName), c,
                                "List renamed.", onChanged),
                        () -> runRequest(
                                () -> service.deleteList(list.getId()), c,
                                "List deleted.", onChanged)));
    }
}