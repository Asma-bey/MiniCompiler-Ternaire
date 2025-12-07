/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mycompiler;

/**
 *
 * @author Asma
 */
public class Token {

    public enum Type {

        // keywords (int, float, char, if, while, etc.)
        KEYWORD,

        // identifiers, numbers
        IDENT, NUMBER,

        // operators
        ASSIGN, EQ, LT, LE, GT, GE, NE,

        PLUS, MINUS, MUL, DIV,

        // ++ and --
        INCR, DECR,

        // punctuation
        QUESTION, COLON, SEMICOLON,
        LPAREN, RPAREN,
        LBRACE, RBRACE,

        // end of file + error
        EOF, ERROR
    }

    public Type type;
    public String lexeme;

    public Token(Type type, String lexeme) {
        this.type = type;
        this.lexeme = lexeme;
    }

    public Type getType() {
        return type;
    }

    public String lexeme() {
        return lexeme;
    }

    @Override
    public String toString() {
        return "Token(" + type + ", '" + lexeme + "')";
    }
}