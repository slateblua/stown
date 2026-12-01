# Town Economy

A Java simulation modeling how different governance strategies shape a town's economic and civic health over time. It combines a 4-sector Lotka-Volterra dynamical system with random environmental shocks and runs Monte Carlo trials to compare strategy outcomes.

## Requirements & Running

Written with Java SDK 21 using language level 21. If your installed Java version is incompatible, you can use [sdkman](https://sdkman.io/) to switch to Java 21 or import the project into IntelliJ IDEA.

To compile and run from the command line:

```bash
javac -d out/production/stown -sourcepath src src/com/slateblua/game/Main.java
java -cp out/production/stown com.slateblua.game.Main
```
