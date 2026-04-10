package com.craftinginterpreters.lox;

public class Lox {
    public static void main(String[] args) {
        String source = "var message = \"success\"; print message; message = \"updated\"; print message;";
        Chunk chunk = new Chunk();
        Compiler compiler = new Compiler(source, chunk);

        if (!compiler.compile()) {
            System.err.println("Compilation failed");
            return;
        }

        chunk.disassembleChunk("compiled bytecode");

        VM vm = new VM();
        System.out.println("Execution result:");
        vm.interpret(chunk);
    }
}