package com.optiserve.console.menu;

import com.optiserve.common.dao.CrudDao;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/** Builds the menu every table with a single-column key needs. */
public final class CrudMenu {

    private CrudMenu() {
    }

    /**
     * @param printer prints rows as a table
     * @param askKey  reads the key of one row from the console
     * @param newRow  creates an empty entity
     * @param form    asks for the fields and puts them into the entity
     */
    public static <T, K> Menu create(String title, CrudDao<T, K> dao, Consumer<List<T>> printer,
                                     Supplier<K> askKey, Supplier<T> newRow, UnaryOperator<T> form) {
        return new Menu(title)
                .add("List all", () -> printer.accept(dao.findAll()))
                .add("Find by id", () -> MenuSupport.showOne(dao.findById(askKey.get()), printer))
                .add("Add", () -> printer.accept(List.of(dao.insert(form.apply(newRow.get())))))
                .add("Update", () -> dao.findById(askKey.get()).ifPresentOrElse(
                        row -> MenuSupport.showChanged(dao.update(form.apply(row))),
                        MenuSupport::notFound))
                .add("Delete", () -> MenuSupport.showChanged(dao.deleteById(askKey.get())))
                .add("Count", () -> MenuSupport.showCount(dao.count()));
    }
}
