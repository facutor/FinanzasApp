package com.facundo.finanzas.converters;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

public abstract class ModelConverter<T, Y> {
    public List<T> convertList(List<Y> models) {
        return Optional.ofNullable(models).orElse(Collections.emptyList()).stream().map(this::convert).toList();
    }

    public List<Y> unconvertList(List<T> models) {
        return Optional.ofNullable(models).orElse(Collections.emptyList()).stream().map(this::unconvert).toList();
    }

    public T convert(Y model) {
        if (model == null)
            return null;
        return convertToDest(model);
    }

    public Y unconvert(T model) {
        if (model == null)
            return null;
        return convertFromDest(model);
    }

    protected abstract T convertToDest(Y model);

    protected abstract Y convertFromDest(T model);

}
