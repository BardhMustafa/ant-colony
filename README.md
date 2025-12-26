# Ant Colony Optimization (ACO) in Java

## Universiteti i Prishtinës "Hasan Prishtina"

**Autorët:** Erjona Shala, Arbenita Kodraliu, Bardh Mustafa

---

## 🐜 Përshkrimi

Ky projekt implementon algoritmin **Ant Colony Optimization (ACO)** për zgjidhjen e problemit të **Traveling Salesman Problem (TSP)** në gjuhën Java.

Sipas Dorigo, M., Maniezzo, V., & Colorni, A. (1996), ACO është një qasje metaheuristike e frymëzuar nga sjellja kolektive e milingonave reale gjatë kërkimit të ushqimit.

### ✨ Features

- **MAX-MIN Ant System bounds** - Prevents stagnation and early convergence
- **Elitist Ant Strategy** - Best-so-far ant deposits extra pheromone
- **2-opt Local Search** - Significantly improves tour quality
- **Swing Visualizer** - Interactive visualization of results

## � Kërkesat

- **Java:** JDK 11 ose më e re (rekomandohet JDK 21)
- **Maven:** 3.6 ose më e re

## �📁 Struktura e Projektit

```
ant-colony/
├── src/
│   └── aco/
│       ├── City.java                  # Përfaqëson një pikë (nyje)
│       ├── Ant.java                   # Përfaqëson një milingonë
│       ├── AntColonyOptimization.java # Algoritmi kryesor ACO
│       ├── ACOVisualizer.java         # Vizualizimi grafik me Swing
│       └── Main.java                  # Klasa kryesore për demonstrim
├── pom.xml
└── README.md
```

## 🚀 Ekzekutimi

### Me Maven (Rekomanduar)

```bash
# Klononi projektin
git clone https://github.com/BardhMustafa/ant-colony.git
cd ant-colony

# Kompilimi
mvn compile

# Ekzekutimi
mvn exec:java -Dexec.mainClass="aco.Main"
```

### Pa Maven (javac)

```bash
# Kompiloni të gjitha klasat
cd ant-colony
javac -d out src/aco/*.java

# Ekzekutoni programin
java -cp out aco.Main
```

## ⚙️ Parametrat e Algoritmit

| Parametri        | Përshkrimi                                      | Vlera Default |
| ---------------- | ----------------------------------------------- | ------------- |
| `α (alpha)`      | Pesha e ndikimit të feromonit                   | 1.0           |
| `β (beta)`       | Pesha e informacionit heuristik (distanca)      | 5.0           |
| `ρ (rho)`        | Shkalla e avullimit të feromonit                | 0.5           |
| `Q`              | Konstanta për llogaritjen e feromonit           | 500           |
| `numberOfAnts`   | Numri i milingonave                             | 50            |
| `maxIterations`  | Numri maksimal i iteracioneve                   | 1000          |
| `minPheromone`   | Niveli minimal i feromonit (MAX-MIN)            | 0.0001        |
| `maxPheromone`   | Niveli maksimal i feromonit (MAX-MIN)           | 10.0          |
| `elitistWeight`  | Pesha e përforcimit elitist                     | 2.0           |
| `use2Opt`        | Aktivizo 2-opt local search                     | true          |

## 📖 Hapat e Algoritmit

1. **Inicializimi i parametrave dhe feromoneve**
2. **Vendosja e milingonave në nyjet fillestare**
3. **Ndërtimi i zgjidhjes** (lëvizja probabilistike)
4. **Vlerësimi i zgjidhjeve** (+ 2-opt local search)
5. **Avullimi i feromonit** (me MAX-MIN bounds)
6. **Përditësimi i feromoneve** (+ elitist reinforcement)
7. **Kontrolli i kushteve të ndalimit**

## 💻 Shembull Përdorimi

```java
// Krijimi i pikave
City[] points = {
    new City(0, 20.0, 50.0, "A"),
    new City(1, 35.0, 80.0, "B"),
    new City(2, 55.0, 90.0, "C"),
    // ... më shumë pika
};

// Krijimi dhe konfigurimi i ACO
AntColonyOptimization aco = new AntColonyOptimization();
aco.setAlpha(1.0);
aco.setBeta(5.0);
aco.setEvaporationRate(0.5);
aco.setNumberOfAnts(50);
aco.setMaxIterations(1000);
aco.setUse2Opt(true);           // Enable 2-opt local search
aco.setElitistWeight(2.0);      // Elitist reinforcement

// Ekzekutimi
aco.initialize(points);
aco.solve();

// Marrja e rezultateve
System.out.println("Best tour length: " + aco.getBestTourLength());
aco.printBestSolution();
```

## 🔧 Advanced Features

### 2-opt Local Search
```java
aco.setUse2Opt(true);  // Improves tour quality by swapping edges
```

### Elitist Strategy
```java
aco.setElitistWeight(2.0);  // Best ant deposits extra pheromone
```

### MAX-MIN Bounds
```java
aco.setMinPheromone(0.0001);  // Prevent stagnation
aco.setMaxPheromone(10.0);    // Prevent early convergence
```

## ✅ Avantazhet

- **Kapacitet i lartë eksplorimi dhe eksploitimi**
- **Flexibilitet** - mund të aplikohet për probleme të ndryshme
- **Përshtatshmëri për paralelizim**
- **Rritje graduale e cilësisë së zgjidhjes**
- **2-opt improves solution quality significantly**

## ⚠️ Disavantazhet

- Kërkon shumë kohë për probleme të mëdha
- Vendosje e ndjeshme e parametrave
- Rreziku i konvergencës së parakohshme
- Kompleksitet llogaritës

## 📚 Referencat

1. Dorigo, M., & Stützle, T. (2004). _Ant Colony Optimization_. MIT Press.
2. Dorigo, M., Di Caro, G., & Gambardella, L. M. (1999). Ant algorithms for discrete optimization.
3. Dorigo, M., Maniezzo, V., & Colorni, A. (1996). Ant system: Optimization by a colony of cooperating agents.
4. Lawler, E. L., et al. (1985). _The Traveling Salesman Problem_. Wiley.
5. Talbi, E.-G. (2009). _Metaheuristics: From Design to Implementation_. Wiley.
