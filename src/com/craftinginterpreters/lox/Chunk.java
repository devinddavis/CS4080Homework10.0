package com.craftinginterpreters.lox;

import java.util.ArrayList;
import java.util.List;

public class Chunk {
    public final List<Byte> code = new ArrayList<>();
    public final List<Integer> lines = new ArrayList<>();
    public final ValueArray constants = new ValueArray();

    public void writeChunk(byte byteValue, int line) {
        code.add(byteValue);
        lines.add(line);
    }

    public int addConstant(Object value) {
        return constants.writeValue(value);
    }

    public void disassembleChunk(String name) {
        System.out.println("== " + name + " ==");
        int offset = 0;
        while (offset < code.size()) {
            offset = disassembleInstruction(offset);
        }
    }

    public int disassembleInstruction(int offset) {
        System.out.print(String.format("%04d ", offset));
        byte instruction = code.get(offset);
        OpCode[] opcodes = OpCode.values();

        if (instruction >= 0 && instruction < opcodes.length) {
            OpCode op = opcodes[instruction];
            switch (op) {
                case OP_CONSTANT:
                case OP_DEFINE_GLOBAL:
                case OP_GET_GLOBAL:
                case OP_SET_GLOBAL:
                    int constant = Byte.toUnsignedInt(code.get(offset + 1));
                    System.out.print(String.format("%-16s %4d [", op.name(), constant));
                    Object val = constants.values.get(constant);
                    if (val instanceof String) System.out.print("\"" + val + "\"");
                    else System.out.print(val);
                    System.out.println("]");
                    return offset + 2;
                default:
                    System.out.println(op.name());
                    return offset + 1;
            }
        } else {
            System.out.println("Unknown opcode " + instruction);
            return offset + 1;
        }
    }
}