package com.mirea.eviexr.api;

import com.mirea.eviexr.impl.ContractRegistry;

/** Хранит контракты чтения моделей, предоставленные одной интеграцией. */
public final class InputAdapter {
    private final ContractRegistry contracts = new ContractRegistry();

    /** Создаёт адаптер без зарегистрированных контрактов. */
    public InputAdapter() {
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
        contracts.registerContract(model, contract);
    }

    <D extends DeviceState> InputContract<D> contractFor(String adapterId, Class<D> model) {
        return contracts.contractFor(adapterId, model);
    }
}
