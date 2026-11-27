# Town Economy

A Java simulation modeling how different governance strategies shape a town's economic and civic health over time. It combines a 4-sector Lotka-Volterra dynamical system with random environmental shocks and runs Monte Carlo trials to compare strategy outcomes.

## How It Works

### Town Sectors
Each town is represented by four coupled variables in `[0.0, 1.0]`, all initialized to `0.50`:
- **Production** — economic output
- **Legal** — rule of law and fairness
- **Trust** — civic trust
- **Stability** — social and institutional stability

### Simulation Loop
At each time step (up to `100` steps per run):
1. The active `Strategy` selects an `Action` (`ENCOURAGE_TRADE`, `ENFORCE_FAIRNESS`, or `ENFORCE_HONESTY`) and adjusts the system's growth rates and sector interactions.
2. `LotkaVolterraSystem` advances the state using 4th-order Runge-Kutta (`RK4`) integration.
3. With a 20% probability, a random sector receives a `±0.05` perturbation.
4. `Simulation` checks whether the target `OutcomeCondition` has been met.

### Strategies
- **Economic** — Always chooses `ENCOURAGE_TRADE` and boosts production growth and trade spillovers, at a slight cost to legal growth.
- **Justice-first** — Always chooses `ENFORCE_FAIRNESS` and prioritizes legal strength, at a cost to production.
- **Balanced** — Dynamically picks `ENFORCE_HONESTY`, `ENCOURAGE_TRADE`, or `ENFORCE_FAIRNESS` to support whichever sector is lagging, while giving a modest boost to all four sectors.

### Evaluated Outcomes
`Main` runs `1000` seeded simulations per strategy and prints the success rate and average time to reach:
- `Production >= 0.80`
- `All variables >= 0.60`

## Project Structure

- `src/Main.java` — Entry point running the Monte Carlo benchmark and printing summary tables
- `src/Simulation.java` — Single-run simulation loop and `Result` record
- `src/Town.java` — Town state, step updates, clamping, and stochastic perturbations
- `src/LotkaVolterraSystem.java` — 4-variable Lotka-Volterra ODEs and RK4 solver
- `src/Sector.java` — Enum for the four town sectors
- `src/Action.java` — Policy actions and their growth-rate effects
- `src/Strategy.java` — Strategy interface
- `src/Strategies.java` — Built-in `Economic`, `Justice-first`, and `Balanced` strategies
- `src/OutcomeCondition.java` — Interface for defining simulation goal conditions

## Requirements & Running

Written with Java SDK 21 using language level 21. If your installed Java version is incompatible, you can use [sdkman](https://sdkman.io/) to switch to Java 21 or import the project into IntelliJ IDEA.

To compile and run from the command line:

```bash
javac -d out/production/stown src/*.java
java -cp out/production/stown Main
```
