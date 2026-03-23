# 📚 Smelly Library — Projet de démonstration de Code Smells
### MGL804 : Réalisation et maintenance de logiciels — Hiver 2026

Ce projet est un système de gestion de bibliothèque **intentionnellement mal structuré**
pour illustrer les code smells du **Chapitre 4** du cours MGL804 (Prof. Ali Ouni, ÉTS).

---

## 🗂️ Structure du projet

```
src/main/java/com/library/
├── model/
│   ├── Book.java
│   ├── Member.java
│   ├── Loan.java
│   ├── Address.java
│   └── Publisher.java
├── service/
│   ├── LibraryManager.java    ⚠️ God Class + Long Method + Duplicate Code + Dead Code
│   ├── PricingService.java    ⚠️ Switch Smell + Shotgun Surgery
│   ├── ReportService.java     ⚠️ Feature Envy + Message Chain + Long Parameter List
│   └── NotificationService.java ⚠️ Divergent Change
└── util/
    └── SearchUtils.java       ⚠️ Data Clump + Speculative Generality
```

---

## 🔴 Code Smells présents

### 1. God Class (`LibraryManager.java`)
> **Cours4, slide 69** — "Monopolise le comportement de système, trop d'attributs et de méthodes"

`LibraryManager` gère les livres, les membres, les prêts, les stocks, le logging et les emails.
Elle possède 20+ attributs et 10+ méthodes couvrant des responsabilités complètement différentes.

**Refactoring suggéré :** Extract Class → `BookRepository`, `MemberRepository`, `LoanService`

---

### 2. Long Method (`LibraryManager.processLoan`)
> **Cours4, slide 67** — "trop de responsabilités à la fois, mauvaises abstractions"

`processLoan()` fait en une seule méthode : validation du membre, validation du livre,
vérification des limites, calcul des pénalités, création du prêt, mise à jour du stock,
envoi de notification et logging.

**Refactoring suggéré :** Extract Method → `validateMember()`, `validateBook()`, `createLoanRecord()`, etc.

---

### 3. Duplicate Code (`LibraryManager`)
> **Cours4, slide 65** — "Un des symptômes les plus prévalents"

La validation du membre et du livre est dupliquée mot pour mot dans :
- `processLoan()`
- `processReturn()`
- `renewLoan()`

**Refactoring suggéré :** Extract Method → `validateMemberId()`, `findMemberOrThrow()`

---

### 4. Dead Code (`LibraryManager`)
> **Cours4, slide 74** — "Variable/paramètre/méthode jamais appelée ou exécutée"

Méthodes jamais appelées : `sendWelcomeEmail()`, `calculateMemberScore()`, `exportToCSV()`.
Attribut jamais utilisé : `librarySlogan`, `lastBackupDate`.

**Refactoring suggéré :** Remove Dead Code (après vérification)

---

### 5. Switch Smell + Shotgun Surgery (`PricingService.java`)
> **Cours4, slide 88** — "Cause la duplication de code, puisque les mêmes conditions se retrouvent souvent à plusieurs endroits"

Le même `switch (book.getType())` est répété dans **4 méthodes différentes**.
Ajouter un nouveau type de livre (`AUDIOBOOK`) nécessite de modifier les 4 méthodes → Shotgun Surgery.

**Refactoring suggéré :** Replace Conditional with Polymorphism → `NovelPricingStrategy`, `TextbookPricingStrategy`, etc.

---

### 6. Feature Envy (`ReportService.java`)
> **Cours4, slide 80** — "Une méthode appelle trop de méthodes ou fonctions d'une autre classe"

`formatBookInfo()` accède à **tous** les getters de `Book` pour faire un calcul qui devrait
être une méthode `toString()` ou `getSummary()` directement dans `Book`.

**Refactoring suggéré :** Move Method → déplacer dans `Book.getSummary()`

---

### 7. Message Chain (`ReportService.java`)
> **Cours4, slide 86** — "client -> getA() -> getB() -> getC()"

```java
loan.getMember().getAddress().getCity()
loan.getBook().getPublisher().getAddress().getCountry()
```

**Refactoring suggéré :** Hide Delegate → `loan.getMemberCity()`, `loan.getBookPublisherCountry()`

---

### 8. Long Parameter List (`ReportService.java`)
> **Cours4, slide 71** — "Les longues listes de paramètres sont difficiles à comprendre, à utiliser et à modifier"

`generateFullReport()` prend **7 paramètres**.
`createBookFromForm()` prend **8 paramètres**.

**Refactoring suggéré :** Introduce Parameter Object → `ReportConfig`, `BookDTO`

---

### 9. Data Clump (`SearchUtils.java`)
> **Cours4, slide 84** — "Un ensemble de variables souvent utilisées ensemble → transformer en objet"

`street`, `city`, `postalCode`, `country` apparaissent toujours ensemble dans 4 méthodes.

**Refactoring suggéré :** Extract Class → `Address` (déjà dans le modèle, mais pas utilisé ici!)

---

### 10. Speculative Generality (`SearchUtils.java`)
> **Cours4, slide 82** — "'Nous aurons peut-être besoin de ceci un jour…' — augmente la complexité sans bénéfice"

`AbstractSearchStrategy<T>`, `SearchFilter<T>`, `BaseBookSearchStrategy` — jamais instanciés,
jamais utilisés. Créés "pour le futur".

**Refactoring suggéré :** Collapse Hierarchy, Inline Class, Remove Parameter

---

### 11. Divergent Change (`NotificationService.java`)
> **Cours4, slide 76** — "classe doit changer de façon différente pour des raisons différentes"

`NotificationService` doit changer si : on change le provider email, le format des messages,
la politique de notification, ou si on ajoute SMS/Push. Trop de raisons de changer.

**Refactoring suggéré :** Extract Class → `EmailTemplateService`, `EmailSenderService`, `NotificationPolicy`

---

## 🔬 Analyse avec CodeScene

1. Aller sur [codescene.io](https://codescene.io)
2. Connecter votre repository GitHub
3. Lancer une analyse
4. Observer dans le **Code Health** les hot spots correspondant aux smells ci-dessus

### Métriques attendues (Cours5)
| Fichier | Smell attendu | Métrique CodeScene |
|---------|--------------|-------------------|
| `LibraryManager.java` | God Class, Long Method | WMC élevé, LOC élevé |
| `PricingService.java` | Switch Smell | Complexité cyclomatique élevée |
| `ReportService.java` | Feature Envy | CBO élevé |
| `NotificationService.java` | Divergent Change | LCOM élevé |

---

## 🚀 Lancer le projet

```bash
git clone <votre-repo>
cd smelly-library
mvn compile
mvn test
```

---

*Projet créé pour le cours MGL804 — École de Technologie Supérieure, Hiver 2026*
