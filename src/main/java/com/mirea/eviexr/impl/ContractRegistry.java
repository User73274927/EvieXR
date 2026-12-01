package com.mirea.eviexr.impl;

import com.mirea.eviexr.api.DeviceState;
import com.mirea.eviexr.api.InputContract;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/** Внутренний реестр контрактов чтения, индексированных по классу модели. */
public final class ContractRegistry {
    private final Map<Class<? extends DeviceState>, InputContract<? extends DeviceState>> contracts =
            new HashMap<>();

    /** Создаёт пустой реестр. */
    public ContractRegistry() {
    }

    /**
     * Регистрирует контракт по точному классу состояния модели.
     *
     * @param <D> тип состояния модели
     * @param model класс состояния модели
     * @param contract контракт чтения модели
     * @throws IllegalArgumentException если контракт для этого класса уже зарегистрирован
     */
    public <D extends DeviceState> void registerContract(Class<D> model, InputContract<D> contract) {
        Objects.requireNonNull(model, "Нужен класс состояния модели");
        Objects.requireNonNull(contract, "Нужен контракт чтения");
        if (contracts.putIfAbsent(model, contract) != null) {
            throw new IllegalArgumentException("Контракт уже зарегистрирован: " + model.getName());
        }
    }

    /**
     * Находит контракт по точному классу состояния.
     *
     * @param <D> тип состояния модели
     * @param adapterId идентификатор адаптера для сообщения об ошибке
     * @param model класс состояния модели
     * @return контракт чтения указанной модели
     * @throws IllegalStateException если контракт отсутствует
     */
    public <D extends DeviceState> InputContract<D> contractFor(String adapterId, Class<D> model) {
        InputContract<? extends DeviceState> contract = contracts.get(model);
        if (contract == null) {
            throw new IllegalStateException("У адаптера " + adapterId
                    + " отсутствует контракт для модели " + model.getName());
        }
        return localId -> contract.getState(localId).map(model::cast);
    }
}
