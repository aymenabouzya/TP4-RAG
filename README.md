# TP 4 — RAG avancé

Projet Java 25 / LangChain4j 1.22.0. Les programmes couvrent l'ingestion explicite des PDF (`RagNaif`), la transformation des questions, le routage entre deux sources, le routage qui désactive le RAG hors sujet, et la recherche Tavily (`TestRagWeb`). `TAVILY_API_KEY` est nécessaire uniquement pour ce dernier exercice.

L'application Jakarta EE/JSF utilise les deux documents PDF fournis, un routeur par modèle et la transformation de question pour garder les suivis exploitables. Les PDFs fournis sont des documents d'exemple car le support de cours n'était pas parmi les pièces jointes. Définir `GEMINI_KEY`; déployer sur Payara 7 avec Jakarta EE 11.
