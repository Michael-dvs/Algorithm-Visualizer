# Java Algorithm Visualizer

A modern, high-performance desktop application built in Java that visualizes popular pathfinding algorithms. Designed with a sleek IDE-like dark aesthetic using FlatLaf.

![Java Algorithm Visualizer](https://img.shields.io/badge/Java-17-blue) ![FlatLaf](https://img.shields.io/badge/UI-FlatLaf-orange)

## Features

- **Interactive Grid**: Draw and erase custom wall obstacles dynamically using your mouse.
- **Multiple Algorithms**:
  - `A* Search`: The industry standard, uses a heuristic to efficiently target the destination.
  - `Dijkstra's Algorithm`: Explores all paths based on distance cost.
  - `Breadth-First Search (BFS)`: Searches evenly in all directions to guarantee the shortest path.
  - `Depth-First Search (DFS)`: Dives deep into a path; looks cool but does not guarantee the shortest route.
- **Live Statistics Engine**:
  - Tracks true execution computational time (nanoseconds converted to ms).
  - Counts the number of nodes visited.
  - Tracks the final path length.
  - **Smart Comparison**: Automatically compares the speed and efficiency of your current run against your previous run!
- **Modern UI**: Built with `GridBagLayout` and customized FlatLaf properties for rounded buttons and vibrant neon accents.

## How to Run

1. Ensure you have Java (JDK 17 or newer) installed.
2. Clone this repository:
   ```bash
   git clone https://github.com/Michael-dvs/Algorithm-Visualizer.git
   ```
3. Open the folder in your favorite IDE (VS Code, IntelliJ IDEA, or Eclipse).
4. Let the IDE resolve the Maven dependencies (downloads FlatLaf).
5. Run the `Main.java` file.

Alternatively, via terminal (if Maven is installed):
```bash
mvn clean compile exec:java -Dexec.mainClass="com.visualizer.Main"
```

## Tech Stack
- **Language**: Java
- **UI Framework**: Java Swing
- **Theming**: [FlatLaf](https://www.formdev.com/flatlaf/)
- **Build Tool**: Maven
