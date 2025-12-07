/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mycompiler;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;


public class Main {

    public static void main(String[] args) {
        // Vérifier qu’un fichier a été fourni en argument
        if (args.length == 0) {
            System.out.println("Usage: java minicompiler.Main <fichier_source>");
            System.out.println("Exemple: java minicompiler.Main test.c");
            return;
        }
        String filename = args[0];

        try {
            // Lire tout le contenu du fichier dans une seule String
            String prog = new String(Files.readAllBytes(Paths.get(filename)));

            // Lancer l’analyse lexicale
            ScannerM scanner = new ScannerM(prog);
            List<Token> tokens = scanner.tokenize();
            
            //Gestion des erreurs lexicales:
            for (Token t : tokens) {
                // Si c'est une erreur lexicale (caractère inconnu)
                if (t.type == Token.Type.ERROR) {
                    System.out.println("Erreur Lexicale : Caractère non reconnu '" + t.lexeme + "'");
                }
            }
            
            // Lancer le parser
            Parser parser = new Parser(tokens);
          
        } catch (IOException e) {
            System.out.println("Erreur : impossible de lire le fichier « " + filename + " »");
        }
    }
}