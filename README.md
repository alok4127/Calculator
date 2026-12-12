# Forma Calculator

A compact, dependency-free Java 17 desktop calculator with standard and scientific modes.

[Try the interactive browser companion](https://alokramtekeportfolio.vercel.app/demos/forma/). The browser version recreates the desktop controls using JavaScript number arithmetic; the Java application uses BigDecimal for basic arithmetic.

![Scientific calculator](docs/calculator.png)

## Launch

Double-click **run.bat** on Windows, or run `java -jar Forma.jar` with Java 17 or newer installed. Use **build.bat** to rebuild and run the automated tests.

## Modes

Click **SCIENTIFIC / STANDARD** in the display (or press F2) to switch modes. The displayed number carries across; unfinished expressions do not. Scientific mode is the default, and both modes use the same compact window.

![Standard calculator](docs/standard.png)

- **Standard:** arithmetic, decimal entry, percentages, sign change, delete, repeated equals and immediate execution (`2 + 3 × 4 = 20`).
- **Scientific:** expression precedence (`2 + 3 × 4 = 14`), parentheses, π, e, degree/radian angles, trigonometry and inverse trigonometry, powers, roots, logarithms, factorial, absolute value, remainder and scientific exponent entry.
- **2nd:** hyperbolic and inverse hyperbolic functions, memory controls (MC, MR, M+, M−, MS), rounding, cube and custom-base logarithm.

Scientific functions operate on the preceding number or parenthesized expression: enter `30`, press `sin` in DEG mode, then `=` to get `0.5`. For a power, nth root or custom-base logarithm, enter the value, choose the operator, enter the exponent/root degree/base, then press `=`. For `2 × 10⁻³`, enter `2`, `EE`, `−`, `3`, `=`. Percent converts its operand to a fraction.

Arithmetic uses BigDecimal with 16 significant digits. Transcendental calculations use double-precision Java math, rounded to 15 significant digits. Scientific mode follows algebraic precedence; power is right-associative. Factorial supports integers 0–170. Results may appear in scientific notation. Invalid operations show an error; AC or a new number clears it.

## Keyboard controls

| Action | Shortcut |
| --- | --- |
| Digits, decimal, arithmetic | `0–9`, `.`, `+`, `-`, `*`, `/` |
| Parentheses and powers (scientific) | `(`, `)`, `^` |
| Percentage | `%` |
| Equals | Enter or `=` |
| All clear | Esc |
| Delete | Backspace or Delete |
| Switch mode | F2 |
| Copy displayed value | Ctrl/Cmd+C |

## Source and tests

- `Calculator.java`: Swing interface and keyboard controls
- `CalculatorEngine.java`: standard immediate-execution arithmetic
- `ScientificEngine.java`: scientific expressions and operations
- `CalculatorEngineTest.java`, `ScientificEngineTest.java`, `CalculatorUiTest.java`: automated checks

On Windows, run **build.bat** to compile, test and rebuild `Forma.jar`. Alternatively, build using Maven with `mvn package` inside `GUICalculator`.

## Browser companion

Open `web/index.html` in a browser, or serve the web directory with a static HTTP server. Run `node web/engine.test.js` to verify its calculation engine. The browser companion uses a dedicated expression parser and supports keyboard and touch input.

