package com.craftinginterpreters.lox;

public class Scanner {
    private final String source;
    private int start = 0;
    private int current = 0;
    private int line = 1;

    public Scanner(String source) { this.source = source; }

    public Token scanToken() {
        skipWhitespace();
        start = current;
        if (isAtEnd()) return makeToken(TokenType.EOF);
        char c = advance();
        if (isAlpha(c)) return identifier();
        if (isDigit(c)) return number();
        switch (c) {
            case '(': return makeToken(TokenType.LEFT_PAREN);
            case ')': return makeToken(TokenType.RIGHT_PAREN);
            case '{': return makeToken(TokenType.LEFT_BRACE);
            case '}': return makeToken(TokenType.RIGHT_BRACE);
            case ';': return makeToken(TokenType.SEMICOLON);
            case ',': return makeToken(TokenType.COMMA);
            case '.': return makeToken(TokenType.DOT);
            case '-': return makeToken(TokenType.MINUS);
            case '+': return makeToken(TokenType.PLUS);
            case '/': return makeToken(TokenType.SLASH);
            case '*': return makeToken(TokenType.STAR);
            case '!': return makeToken(match('=') ? TokenType.BANG_EQUAL : TokenType.BANG);
            case '=': return makeToken(match('=') ? TokenType.EQUAL_EQUAL : TokenType.EQUAL);
            case '<': return makeToken(match('=') ? TokenType.LESS_EQUAL : TokenType.LESS);
            case '>': return makeToken(match('=') ? TokenType.GREATER_EQUAL : TokenType.GREATER);
            case '"': return string();
        }
        return errorToken("Unexpected character.");
    }

    private boolean isAtEnd() { return current >= source.length(); }
    private char advance() { current++; return source.charAt(current - 1); }
    private char peek() { if (isAtEnd()) return '\0'; return source.charAt(current); }
    private char peekNext() { if (current + 1 >= source.length()) return '\0'; return source.charAt(current + 1); }
    private boolean match(char expected) {
        if (isAtEnd() || source.charAt(current) != expected) return false;
        current++; return true;
    }
    private Token makeToken(TokenType type) { return new Token(type, source.substring(start, current), line); }
    private Token errorToken(String message) { return new Token(TokenType.ERROR, message, line); }
    private void skipWhitespace() {
        while (true) {
            char c = peek();
            switch (c) {
                case ' ': case '\r': case '\t': advance(); break;
                case '\n': line++; advance(); break;
                case '/':
                    if (peekNext() == '/') { while (peek() != '\n' && !isAtEnd()) advance(); }
                    else return;
                    break;
                default: return;
            }
        }
    }
    private Token string() {
        while (peek() != '"' && !isAtEnd()) { if (peek() == '\n') line++; advance(); }
        if (isAtEnd()) return errorToken("Unterminated string.");
        advance(); return makeToken(TokenType.STRING);
    }
    private boolean isDigit(char c) { return c >= '0' && c <= '9'; }
    private boolean isAlpha(char c) { return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_'; }
    private Token number() {
        while (isDigit(peek())) advance();
        if (peek() == '.' && isDigit(peekNext())) { advance(); while (isDigit(peek())) advance(); }
        return makeToken(TokenType.NUMBER);
    }
    private Token identifier() {
        while (isAlpha(peek()) || isDigit(peek())) advance();
        String text = source.substring(start, current);
        switch (text) {
            case "false": return makeToken(TokenType.FALSE);
            case "nil": return makeToken(TokenType.NIL);
            case "true": return makeToken(TokenType.TRUE);
            case "print": return makeToken(TokenType.PRINT);
            case "var": return makeToken(TokenType.VAR);
        }
        return makeToken(TokenType.IDENTIFIER);
    }
}