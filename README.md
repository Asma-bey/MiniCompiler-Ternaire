
Mini-Compilateur (Opérateur Ternaire)

Étudiante : Asma Bachir Bey
Groupe: A1
Module :Compilation L3
Année :2025

Description

Ce projet est un mini-compilateur pour un sous-ensemble du langage C.
Il contient un analyseur lexical (scanner) basé sur une matrice de transition et un analyseur syntaxique (parser) par descente récursive.

Le compilateur vérifie principalement l’opérateur ternaire : `condition ? vrai : faux`.

Fonctionnalités

* Reconnaissance des tokens avec un automate à états finis.
* Gestion des commentaires (`//` et `/* ... */`).
* Mots-clés personnalisés : *asma*, *bachirbey*.
* Analyse syntaxique de l’opérateur ternaire (y compris imbriqué).
* Ignorer les structures de contrôle (`if`, `while`, etc.).
* Gestion d’erreurs en mode “panic” pour continuer après une erreur.

Comment exécuter

 Pré-requis

Java (JDK 8 ou plus).

 Commande

Dans le dossier du projet, exécutez :

```bash
java -jar MiniCompiler.jar test.c
```

