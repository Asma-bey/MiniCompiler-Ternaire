package mycompiler;

import java.util.ArrayList;
import java.util.List;

public class ScannerM {
    private String src;
    private int[][] mat;
    
    public ScannerM(String src) {
        this.src = src + "#"; 
        initMatrix();
    }

    private void initMatrix() {
        // 12 États, 12 colonnes (la 11ème sera pour le EOF/#/Autres)
        mat = new int[12][12]; 
        // Initialisation à -1
        for (int i = 0; i < 12; i++) 
            for (int j = 0; j < 12; j++) mat[i][j] = -1;

        // ÉTAT 0 : Départ
        mat[0][0] = 1;  // Lettre
        mat[0][1] = 2;  // Chiffre
        mat[0][3] = 5;  // =
        mat[0][4] = 6;  // !
        mat[0][5] = 7;  // <
        mat[0][6] = 8;  // >
        mat[0][7] = 9;  // +
        mat[0][8] = 10; // -
        mat[0][9] = 11; // Symboles (; : ? etc)
        mat[0][10] = 0; // Espace (boucle sur 0)
     // mat[0][11] (Le #) reste à -1 -> L'automate s'arrêtera tout seul

        // Autres États (Identique à avant)
        mat[1][0] = 1; mat[1][1] = 1; // Ident
        mat[2][1] = 2; mat[2][2] = 3; // Entier -> Point
        mat[3][1] = 4; // Point -> Float
        mat[4][1] = 4; // Float
        
        // États composés (simplifiés)
        mat[5][3] = 11; // ==
        mat[6][3] = 11; // !=
        mat[7][3] = 11; // <=
        mat[8][3] = 11; // >=
        mat[9][7] = 11; // ++
        mat[10][8] = 11; // --
    }

    private int numColonne(char c) {
        if (c == '#') return 11;
        
        if (Character.isLetter(c)) return 0;
        if (Character.isDigit(c)) return 1;
        if (c == '.') return 2;
        if (c == '=') return 3;
        if (c == '!') return 4;
        if (c == '<') return 5;
        if (c == '>') return 6;
        if (c == '+') return 7;
        if (c == '-') return 8;
        if (";:?(){}*/".indexOf(c) >= 0) return 9;
        if (Character.isWhitespace(c)) return 10;
        
        return 11; // Caractère inconnu ou #
    }

    // est ce que c'est un état final qui permet de créer un token 
    private boolean estEtatFinal(int state) {
        // 0 et 3 ne sont pas finaux (0=rien, 3=incomplet ,  exemple float 12.  the point needs to be fellowed by another digit)
        return (state != 0 && state != 3);
    }

    public List<Token> tokenize() {
        List<Token> tokens = new ArrayList<>();
        int i = 0; 
        
        while (src.charAt(i) != '#') {
            //on doit nettoyer les espaces
            // On doit avancer jusqu'au prochain vrai caractère pour voir si c'est un commentaire
            while (Character.isWhitespace(src.charAt(i))) {
                i++;
                if (src.charAt(i) == '#') break;
            }
            if (src.charAt(i) == '#') break;
            
            if (i + 1 < src.length()) {
              
                // CAS 1 : Commentaire ligne (//)
                if (src.charAt(i) == '/' && src.charAt(i+1) == '/') {
                    i += 2; // On saute les deux //
                    // On avance jusqu'au saut de ligne ou la fin du fichier
                    while (src.charAt(i) != '\n' && src.charAt(i) != '#') {
                        i++;
                    }
                    continue; // On repart au début de la boucle principale
                }

                // CAS 2 : Commentaire multi-lignes (/* ... */)
                if (src.charAt(i) == '/' && src.charAt(i+1) == '*') {
                    i += 2; // On saute /*
                    
                    // On boucle tant qu'on ne trouve pas la fin */ OU le # (sécurité)
                    while (src.charAt(i) != '#') {
                        if (src.charAt(i) == '*' && src.charAt(i+1) == '/') {
                            i += 2; // On saute */
                            break;  // Fin du commentaire trouvée
                        }
                        i++;
                    }
                    continue; // On repart au début de la boucle principale
                }
            }
            
            int ec = 0;    
            int start = i; 
            
            // Tant que la matrice nous donne un chemin valide
            // Si on rencontre '#' ici, numColonne('#') renvoie 11
            // mat[ec][11] renvoie -1 -> La boucle s'arrête.
            while (mat[ec][numColonne(src.charAt(i))] != -1) {
                ec = mat[ec][numColonne(src.charAt(i))];
                i++;
                
               if (ec == 0) start = i;
            }

            //// Extract the token: from 'start' up to 'i' (exclusive, excluding the character that stopped the loop)
            String lexeme = src.substring(start, i);
          
            // Cas d'erreur (si i n'a pas avancé, ex: caractère inconnu comme @)
            if (start == i) {
                if (src.charAt(i) == '#') break;
                tokens.add(new Token(Token.Type.ERROR, "" + src.charAt(i)));
                i++;
                continue;
            }

            if (estEtatFinal(ec)) {
                if (ec == 1) {
                    if (isKeyword(lexeme)) tokens.add(new Token(Token.Type.KEYWORD, lexeme));
                    else tokens.add(new Token(Token.Type.IDENT, lexeme));
                } 
                else if (ec == 2 || ec == 4) {
                    tokens.add(new Token(Token.Type.NUMBER, lexeme));
                }
                else {
                    tokens.add(makeToken(lexeme));
                }
            } else {
                tokens.add(new Token(Token.Type.ERROR, lexeme));
            }
        }

        // Fin du fichier atteinte (on a rencontré #)
        tokens.add(new Token(Token.Type.EOF, ""));
        return tokens;
    }
    
    private boolean isKeyword(String s) {
         return s.equals("int") || s.equals("float") || s.equals("char") || s.equals("asma") ||
               s.equals("bachirbey") || s.equals("do") || s.equals("if") || s.equals("else") || 
               s.equals("while") || s.equals("for") || s.equals("foreach") || s.equals("switch") || 
               s.equals("case") || s.equals("default") || s.equals("break") || s.equals("return") || 
               s.equals("class") || s.equals("public") || s.equals("static") || s.equals("void");
    }

    private Token makeToken(String lex) {
        if (lex.equals("=")) return new Token(Token.Type.ASSIGN, lex);
        if (lex.equals("==")) return new Token(Token.Type.EQ, lex);
        if (lex.equals("<")) return new Token(Token.Type.LT, lex);
        if (lex.equals(">")) return new Token(Token.Type.GT, lex);
        if (lex.equals("<=")) return new Token(Token.Type.LE, lex);
        if (lex.equals(">=")) return new Token(Token.Type.GE, lex);
        if (lex.equals("!=")) return new Token(Token.Type.NE, lex);
        
        if (lex.equals("+")) return new Token(Token.Type.PLUS, lex);
        if (lex.equals("++")) return new Token(Token.Type.INCR, lex);
        if (lex.equals("-")) return new Token(Token.Type.MINUS, lex);
        if (lex.equals("--")) return new Token(Token.Type.DECR, lex);
        
        if (lex.equals("*")) return new Token(Token.Type.MUL, lex);
        if (lex.equals("/")) return new Token(Token.Type.DIV, lex);
        
        if (lex.equals("?")) return new Token(Token.Type.QUESTION, lex);
        if (lex.equals(":")) return new Token(Token.Type.COLON, lex);
        if (lex.equals(";")) return new Token(Token.Type.SEMICOLON, lex);
        if (lex.equals("(")) return new Token(Token.Type.LPAREN, lex);
        if (lex.equals(")")) return new Token(Token.Type.RPAREN, lex);
        if (lex.equals("{")) return new Token(Token.Type.LBRACE, lex);
        if (lex.equals("}")) return new Token(Token.Type.RBRACE, lex);
        
        return new Token(Token.Type.ERROR, lex);
    }
}