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
import java.util.List;


public class Parser {

    private List<Token> tokens;
    
    private int i;          // Index courant 
    private Token tc;     // Term courant 
    private boolean R;      // Booléen de résultat (True = pas d'erreur, False = erreur)

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
        this.i = 0;
        // On récupère le premier token (l'équivalent de tc = mot.charAt(0))
        if (!tokens.isEmpty()) {
            this.tc = tokens.get(0);
        }
        this.R = true; // On suppose que tout est correct au début
        Z();
    }


    public void Z() {
        S();
        // Vérification finale : sommes-nous à la fin (EOF) et sans erreur (R=true) ?
        if (tc.type == Token.Type.EOF &&R ) {
            System.out.println("Chaine acceptée"); // 
        } else {
            System.out.println("Chaine non acceptée (Erreurs détectées)"); // [cite: 72]
        }
    }

    
   // S -->  Classe | Instruction 
    public void S() {
        // Tant qu'on n'est pas à la fin 
        while (tc.type != Token.Type.EOF   ) {
            
            //je rejoute ces instruction pour la gestion des errerus lexicale
            // Si le token est une erreur lexicale (ex: @, $), on le saute simplement
            //pour qu'il continue l'analyse et la détection des erreurs prochaines
            if (tc.type == Token.Type.ERROR) {
                i++;
                tc = tokens.get(i); 
               R=false; // on met R a false pour ne pas afficher chaine acceptée car il existe une erreur lexicale
                continue; // On recommence la boucle avec le nouveau token
           
            }
            
            
            if (tc.type == Token.Type.KEYWORD && tc.lexeme.equals("class")) {
                Classe();
            } else {
                Instruction();
            }
        }
    }

   
   //Classe --> "class" IDENT "{" (Méthode | Instruction)* "}"
    public void Classe() {
        // On vérifie "class"
        if (tc.type == Token.Type.KEYWORD && tc.lexeme.equals("class")) {
               i++;
            tc = tokens.get(i);
            // On attend un IDENT
            if (tc.type == Token.Type.IDENT) {
                   i++;
            tc = tokens.get(i);
                // On attend "{"
                if (tc.type == Token.Type.LBRACE) {
                       i++;
            tc = tokens.get(i);
                    
                    // Corps de la classe : tant que pas "}" et pas EOF
                    while (tc.type != Token.Type.RBRACE && tc.type != Token.Type.EOF   ) {
                        // Distinction subtile : Méthode ou Instruction ?
                        // Une méthode commence par un Type suivi d'un Ident et '('
                        // Une instruction peut aussi commencer par un Type.
                        // Pour simplifier ici (LL1), on va regarder si c'est une méthode.
                        if (isMethodeStart()) { 
                            Methode(); 
                        } else {
                            Instruction();
                        }
                    }

                    // On attend "}" final
                    if (tc.type == Token.Type.RBRACE) {
                           i++;
            tc = tokens.get(i);
                    } else { erreur("Mellque '}' fermante pour la classe"); }

                } else { erreur("Manque '{' après le nom de la classe"); }
            } else { erreur("Identifiant de classe attendu"); }
        } else { erreur("Mot clé 'class' attendu"); }
    }

    // Helper pour voir si c'est le début d'une méthode (Type + Ident + '(')
    private boolean isMethodeStart() {
        if (!isTypeKeyword(tc)) return false;
        // Regarder en avant sans avancer 'i' (Peek)
        if (i + 1 < tokens.size() && tokens.get(i+1).type == Token.Type.IDENT) {
            if (i + 2 < tokens.size() && tokens.get(i+2).type == Token.Type.LPAREN) {
                return true;
            }
        }
        return false;
    }

    // Méthode --> Type IDENT "(" ")" "{" Instruction* "}"
    public void Methode() {
        // Type
        if (isTypeKeyword(tc)) {
               i++;
            tc = tokens.get(i);
            // IDENT
            if (tc.type == Token.Type.IDENT) {
                   i++;
            tc = tokens.get(i);
                // "("
                if (tc.type == Token.Type.LPAREN) {
                       i++;
            tc = tokens.get(i);
                    // ")"
                    if (tc.type == Token.Type.RPAREN) {
                           i++;
            tc = tokens.get(i);
                        // "{"
                        if (tc.type == Token.Type.LBRACE) {
                               i++;
            tc = tokens.get(i);
                            
                            // Instructions de la méthode
                            while(tc.type != Token.Type.RBRACE && tc.type != Token.Type.EOF   ) {
                                Instruction();
                            }

                            // "}"
                            if (tc.type == Token.Type.RBRACE) {
                                   i++;
            tc = tokens.get(i);
                            } else { erreur("Manque '}' fermante de méthode"); }

                        } else { erreur("Manque '{' début méthode"); }
                    } else { erreur("Manque ')' après paramètres"); }
                } else { erreur("Manque '(' après nom méthode"); }
            } else { erreur("Nom de méthode attendu"); }
        } else { erreur("Type de retour attendu"); }
    }

    //Instruction
    public void Instruction() {
        
        // 1. Déclaration : Type ...
        if (isTypeKeyword(tc)) {
            Declaration();
            if (tc.type == Token.Type.SEMICOLON) 
            {
            i++;
            tc = tokens.get(i);
            }
            else erreur("Point-virgule manquant après déclaration");
            return;
        }
        
        // 2. Structure de contrôle (if, while...)
        if (tc.type == Token.Type.KEYWORD) {
            String val = tc.lexeme;
            if (val.equals("if") || val.equals("while") || val.equals("for") || val.equals("switch") ||val.equals("foreach") ||val.equals("case") 
               || val.equals("else") || val.equals("do")) {
                // ignorer les structures de controle 
                IgnorerStructureControle();
                return;
            }
            if (val.equals("return")) {
                   i++;
            tc = tokens.get(i);
                Expression();
                if (tc.type == Token.Type.SEMICOLON)   
                {i++;
            tc = tokens.get(i);
                }
                else erreur("Point-virgule manquant après return");
                return;
            }
        }

        // 3. Affectation ou Incrément : IDENT ...
        if (tc.type == Token.Type.IDENT) {
               i++;
            tc = tokens.get(i); // On consomme l'ident

            // Cas : IDENT = Expression ;
            if (tc.type == Token.Type.ASSIGN) {
                   i++;
            tc = tokens.get(i);
                Expression();
                if (tc.type == Token.Type.SEMICOLON)  
                {i++;
            tc = tokens.get(i);
                }
                
                else erreur("Point-virgule manquant après affectation");
                return;
            }
            // Cas : IDENT ++ ;
            else if (tc.type == Token.Type.INCR) {
                   i++;
                     tc = tokens.get(i);
                if (tc.type == Token.Type.SEMICOLON) 
                {i++;
            tc = tokens.get(i);
                }
                else erreur("Point-virgule manquant après ++");
                return;
            }
            // Cas : IDENT -- ;
            else if (tc.type == Token.Type.DECR) {
                   i++;
            tc = tokens.get(i);
                if (tc.type == Token.Type.SEMICOLON) 
                {
                    i++;
            tc = tokens.get(i);
                }
                else erreur("Point-virgule manquant après --");
                return;
            }
            else {
                erreur("Instruction non reconnue après identifiant");
            }
            return;
        }

        // 4. Instruction vide ;
        if (tc.type == Token.Type.SEMICOLON) {
               i++;
            tc = tokens.get(i);
            return;
        }

        // Sinon erreur
        erreur("Instruction inattendue : " + tc.lexeme);
        // on avance pour ne pas rester coincé dans une boucle infini
           i++;
           tc = tokens.get(i);
    }


    // Déclaration --> Type IDENT ( "=" Expression )?
    public void Declaration() {
        // On sait déjà qu'on est sur un Type
           i++;
            tc = tokens.get(i);
        
        if (tc.type == Token.Type.IDENT) {
               i++;
            tc = tokens.get(i);
            // Optionnel : = Expression
            if (tc.type == Token.Type.ASSIGN) {
                   i++;
            tc = tokens.get(i);
                Expression();
            }
        } else {
            erreur("Identifiant attendu après le type");
        }
    }

    public void IgnorerStructureControle() {
    // 1. On consomme le mot-clé (if, while, else, etc.)
    i++; tc = tokens.get(i);

    // 2. Gestion des parenthèses (ex: la condition du if/while)
    if (tc.type == Token.Type.LPAREN) {
        int p = 0;
        do {
            if (tc.type == Token.Type.LPAREN) p++;
            else if (tc.type == Token.Type.RPAREN) p--;
            
            // On avance aveuglément
            i++; tc = tokens.get(i);
        } while (p > 0 && tc.type != Token.Type.EOF);
    }

    // 3. Gestion du bloc avec accolades { ... }
    if (tc.type == Token.Type.LBRACE) {
        int b = 0;
        do {
            if (tc.type == Token.Type.LBRACE) b++;
            else if (tc.type == Token.Type.RBRACE) b--;
            
            i++; tc = tokens.get(i);
        } while (b > 0 && tc.type != Token.Type.EOF);
    } 
    // 4. Sinon, c'est une instruction simple jusqu'au point-virgule
    else {
        while (tc.type != Token.Type.SEMICOLON && tc.type != Token.Type.EOF) {
            i++; tc = tokens.get(i);
        }
        // On consomme le point-virgule final s'il est présent
        if (tc.type == Token.Type.SEMICOLON) {
            i++; tc = tokens.get(i);
        }
    }
}

  
    // RÈGLES EXPRESSIONS (Gère la priorité et le Ternaire)
    // Expression -> OrExpr TernaryRest
    public void Expression() {
        OrExpr();
        TernaryRest();
    }

    // TernaryRest -> "?" Expression ":" Expression | epsilon
    public void TernaryRest() {
        if (tc.type == Token.Type.QUESTION) {
               i++;
            tc = tokens.get(i); // Mange '?'
            Expression(); // Partie Vrai
            
            if (tc.type == Token.Type.COLON) {
                   i++;
            tc = tokens.get(i); // Mange ':'
                Expression(); // Partie Faux
            } else {
                erreur("Deux-points ':' attendu pour l'opérateur ternaire");
            }
        }
        // Sinon epsilon (rien faire)
    }

    // OrExpr -> AndExpr (CompOp AndExpr)*
    public void OrExpr() {
        AndExpr();
        while (isCompOp()   ) {
               i++;
            tc = tokens.get(i);
            AndExpr();
        }
    }

    // AndExpr -> AddExpr
    public void AndExpr() {
        AddExpr();
    }

    // AddExpr -> Term (("+"|"-") Term)*
    public void AddExpr() {
        Term();
        while ((tc.type == Token.Type.PLUS || tc.type == Token.Type.MINUS)   ) {
               i++;
            tc = tokens.get(i);
            Term();
        }
    }

    // Term -> Factor (("*"|"/") Factor)*
    public void Term() {
        Factor();
        while ((tc.type == Token.Type.MUL || tc.type == Token.Type.DIV)   ) {
               i++;
            tc = tokens.get(i);
            Factor();
        }
    }

    // Factor -> IDENT | NUMBER | "(" Expression ")"
    public void Factor() {
        if (tc.type == Token.Type.IDENT || tc.type == Token.Type.NUMBER) {
               i++;
            tc = tokens.get(i);
        } 
        else if (tc.type == Token.Type.LPAREN) {
               i++;
            tc = tokens.get(i);
            Expression();
            if (tc.type == Token.Type.RPAREN) {
                   i++;
            tc = tokens.get(i);
            } else {
                erreur("Parenthèse fermante manquante");
            }
        } 
        else {
            erreur("Facteur inattendu (ni ident, ni nombre, ni parenthèse): " + tc.lexeme);
        }
    }

    // Vérifie si le token est un type (int, float...)
    private boolean isTypeKeyword(Token t) {
        if (t.type != Token.Type.KEYWORD) return false;
        String s = t.lexeme;
        return s.equals("int") || s.equals("float") || s.equals("char") || s.equals("void");
    }

    // Vérifie si le token est un opérateur de comparaison
    private boolean isCompOp() {
        return tc.type == Token.Type.EQ || tc.type == Token.Type.LT || 
               tc.type == Token.Type.LE || tc.type == Token.Type.GT || 
               tc.type == Token.Type.GE || tc.type == Token.Type.NE;
    }

    // Gestion de l'erreur 
    private void erreur(String msg) {
    System.out.println("Erreur Syntaxique : " + msg + " à la position " + i);
    R = false; 
}
    
}