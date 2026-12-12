# Swing Calculator

A Java desktop calculator that handles arithmetic through Swing button events. The [implementation](GUICalculator/src/main/java/Calculator.java) keeps the current operand, pending operator and display state together.

[Watch a calculation](https://alokramtekeportfolio.vercel.app/assets/demos/calculator.webm) · [Screenshot](https://alokramtekeportfolio.vercel.app/assets/demos/calculator.webp)

## Run

Use a desktop JDK and Maven:

```sh
cd GUICalculator
mvn package
java -jar target/SwingCalculator-1.0-jar-with-dependencies.jar
```

To reproduce the recording, enter `125 × 8 =`, then `+ 25 =`. The display should read 1025. Use **C** to reset.
