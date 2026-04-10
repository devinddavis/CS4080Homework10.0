package com.craftinginterpreters.lox;

import java.util.ArrayList;
import java.util.List;

public class ValueArray {
    public final List<Object> values = new ArrayList<>();

    public int writeValue(Object value) {
        values.add(value);
        return values.size() - 1;
    }
}