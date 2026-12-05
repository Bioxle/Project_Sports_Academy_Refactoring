package com.example.SprotsAcademy.ui;

import javafx.util.Callback;

import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.Map;

public class ControllerFactory implements Callback<Class<?>, Object> {

    private final Map<Class<?>, Object> dependencies = new HashMap<>();

    public <T> void register(Class<T> type, T instance) {
        dependencies.put(type, instance);
    }

    @Override
    public Object call(Class<?> controllerClass) {
        Constructor<?>[] constructors =
                controllerClass.getConstructors();

        if (constructors.length != 1) {
            throw new IllegalStateException(
                    "Controller must have exactly one public constructor: "
                            + controllerClass.getName()
            );
        }

        Constructor<?> constructor = constructors[0];
        Class<?>[] parameterTypes =
                constructor.getParameterTypes();

        Object[] arguments =
                new Object[parameterTypes.length];

        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = dependencies.get(parameterTypes[i]);

            if (arguments[i] == null) {
                throw new IllegalStateException(
                        "Missing dependency: "
                                + parameterTypes[i].getName()
                );
            }
        }

        try {
            return constructor.newInstance(arguments);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(
                    "Cannot instantiate controller: "
                            + controllerClass.getName(), e
            );
        }
    }
}