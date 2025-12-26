# Ant Colony Optimization (ACO) - Dokumentacioni i Plotë

## Universiteti i Prishtinës "Hasan Prishtina"
### Lënda: Analizë e Algoritmeve

**Punuar nga:** Erjona Shala, Arbenita Kodraliu, Bardh Mustafa

---

## 📖 Tabela e Përmbajtjes

1. [Hyrje](#hyrje)
2. [Baza Teorike](#baza-teorike)
3. [Arkitektura e Algoritmit](#arkitektura-e-algoritmit)
4. [Implementimi në Java](#implementimi-në-java)
5. [Optimizimet e Avancuara](#optimizimet-e-avancuara)
6. [Analiza e Kompleksitetit](#analiza-e-kompleksitetit)
7. [Eksperimentet dhe Rezultatet](#eksperimentet-dhe-rezultatet)
8. [Udhëzime për Ekzekutim](#udhëzime-për-ekzekutim)
9. [Referencat](#referencat)

---

## Hyrje

### Çfarë është Ant Colony Optimization?

**Ant Colony Optimization (ACO)** është një algoritëm metaheuristik i frymëzuar nga natyra, konkretisht nga sjellja e milingonave reale gjatë kërkimit të ushqimit. Algoritmi u propozua për herë të parë nga Marco Dorigo në vitin 1992 dhe është bërë një nga metodat më të suksesshme për zgjidhjen e problemeve të optimizimit kombinator.

### Problemi i Traveling Salesman (TSP)

Në këtë projekt, ACO përdoret për të zgjidhur **Traveling Salesman Problem (TSP)**, i cili kërkon:

> Gjetjen e rrugës më të shkurtër që viziton të gjitha pikat/qytetet vetëm një herë dhe kthehet në pikën fillestare.

TSP është një problem **NP-vështirë**, që do të thotë se nuk ekziston algoritëm i njohur që e zgjidh në kohë polinomiale për të gjitha rastet.

### Pse ACO?

| Metoda | Përparësi | Mangësi |
|--------|-----------|---------|
| **Brute Force** | Zgjidhje optimale | O(n!) - e pamundur për n > 15 |
| **Greedy** | I shpejtë | Jo gjithmonë optimal |
| **ACO** | Balancë e mirë midis cilësisë dhe kohës | Kërkon rregullim të parametrave |

---

## Baza Teorike

### Sjellja e Milingonave në Natyrë

Milingonat gjejnë rrugën më të shkurtër drejt ushqimit përmes një mekanizmi të quajtur **stigmergjia** - komunikim indirekt përmes mjedisit:

1. **Eksplorimi:** Milingonat fillimisht ecin në mënyrë të rastësishme
2. **Depozitimi i feromonit:** Kur gjejnë ushqim, kthehen duke lënë feromon
3. **Përforcimi:** Rrugët më të shkurtra marrin më shumë feromon (sepse milingonat kthehen më shpejt)
4. **Ndjekja:** Milingonat e reja priren të ndjekin rrugët me feromon më të lartë
5. **Avullimi:** Feromonet avullohen me kohë, duke eliminuar rrugët e dobëta

### Formula Matematikore

#### Probabiliteti i Zgjedhjes së Rrugës

Probabiliteti që milingona *k* të lëvizë nga pika *i* në pikën *j*:

```
P_ij^k = [τ_ij]^α * [η_ij]^β / Σ [τ_il]^α * [η_il]^β
```

Ku:
- **τ_ij** = Sasia e feromonit në rrugën (i, j)
- **η_ij** = Informacioni heuristik = 1/d_ij (inversi i distancës)
- **α** = Pesha e ndikimit të feromonit
- **β** = Pesha e informacionit heuristik
- Shuma është mbi të gjitha pikat e pavizituara *l*

#### Avullimi i Feromonit

Pas çdo iteracioni, feromoni avullohet:

```
τ_ij = (1 - ρ) * τ_ij
```

Ku **ρ** është shkalla e avullimit (0 < ρ < 1)

#### Depozitimi i Feromonit

Milingonat depozitojnë feromon proporcional me cilësinë e zgjidhjes:

```
Δτ_ij = Q / L_k
```

Ku:
- **Q** = Konstante
- **L_k** = Gjatësia e rrugës së milingonës *k*

---

## Arkitektura e Algoritmit

### Hapat Kryesorë

```
┌─────────────────────────────────────────────────────────────┐
│                    INICIALIZIMI                              │
│  • Vendos parametrat (α, β, ρ, Q)                           │
│  • Inicializo matricën e feromoneve me vlerë uniforme       │
│  • Llogarit matricën e distancave                           │
└─────────────────────────────────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                    CIKLI KRYESOR                            │
│  Për çdo iteracion:                                         │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  1. VENDOSJA E MILINGONAVE                          │   │
│  │     Vendos çdo milingonë në një pikë të rastësishme │   │
│  └─────────────────────────────────────────────────────┘   │
│                            │                                │
│                            ▼                                │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  2. NDËRTIMI I ZGJIDHJEVE                           │   │
│  │     Çdo milingonë ndërton një rrugë të plotë        │   │
│  │     duke zgjedhur pikat sipas probabilitetit        │   │
│  └─────────────────────────────────────────────────────┘   │
│                            │                                │
│                            ▼                                │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  3. OPTIMIZIMI LOKAL (2-opt)                        │   │
│  │     Përmirëso çdo zgjidhje duke shkëmbyer skajet    │   │
│  └─────────────────────────────────────────────────────┘   │
│                            │                                │
│                            ▼                                │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  4. VLERËSIMI                                       │   │
│  │     Llogarit gjatësinë e rrugës për çdo milingonë   │   │
│  │     Përditëso zgjidhjen më të mirë globale          │   │
│  └─────────────────────────────────────────────────────┘   │
│                            │                                │
│                            ▼                                │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  5. AVULLIMI I FEROMONIT                            │   │
│  │     τ_ij = (1 - ρ) * τ_ij                           │   │
│  │     Apliko kufizimet MIN-MAX                        │   │
│  └─────────────────────────────────────────────────────┘   │
│                            │                                │
│                            ▼                                │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  6. DEPOZITIMI I FEROMONIT                          │   │
│  │     Çdo milingonë depoziton feromon në rrugën e saj │   │
│  │     Milingona elitiste depoziton feromon shtesë     │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
└─────────────────────────────────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                    REZULTATI                                 │
│  Kthe rrugën më të mirë të gjetur                           │
└─────────────────────────────────────────────────────────────┘
```

### Diagrami i Klasave

```
┌─────────────────────────────────────────────────────────────┐
│                         Main.java                            │
│  - Pika hyrëse e programit                                  │
│  - Demonstron shembuj të ndryshëm                           │
└─────────────────────────────────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────────┐
│              AntColonyOptimization.java                      │
│  ─────────────────────────────────────────                  │
│  Atributet:                                                 │
│  - alpha, beta, evaporationRate, Q                          │
│  - minPheromone, maxPheromone, elitistWeight                │
│  - pheromones[][], distances[][]                            │
│  - ants[], cities[]                                         │
│  ─────────────────────────────────────────                  │
│  Metodat:                                                   │
│  + initialize(cities)                                       │
│  + solve()                                                  │
│  - initializeAnts()                                         │
│  - constructSolutions()                                     │
│  - evaluateSolutions()                                      │
│  - apply2OptToAnt(ant)                                      │
│  - evaporatePheromones()                                    │
│  - updatePheromones()                                       │
└─────────────────────────────────────────────────────────────┘
         │                                    │
         ▼                                    ▼
┌─────────────────────┐          ┌─────────────────────────────┐
│      Ant.java       │          │         City.java            │
│  ─────────────────  │          │  ─────────────────────────  │
│  - tour: List       │          │  - id: int                   │
│  - visitedCities    │          │  - x, y: double              │
│  - tourLength       │          │  - name: String              │
│  - currentCity      │          │  ─────────────────────────  │
│  ─────────────────  │          │  + distanceTo(other)         │
│  + selectNextCity() │          └─────────────────────────────┘
│  + moveToCity()     │
│  + completeTour()   │
│  + recalculateTour()|
└─────────────────────┘
```

---

## Implementimi në Java

### 1. Klasa City (Pika)

Përfaqëson një pikë në graf me koordinata dhe metodë për llogaritjen e distancës:

```java
public class City {
    private final int id;
    private final double x, y;
    private final String name;
    
    // Llogarit distancën Euklidiane
    public double distanceTo(City other) {
        double dx = this.x - other.x;
        double dy = this.y - other.y;
        return Math.sqrt(dx * dx + dy * dy);
    }
}
```

### 2. Klasa Ant (Milingona)

Çdo milingonë ndërton një zgjidhje duke vizituar pikat:

```java
public class Ant {
    private List<Integer> tour;        // Rruga e ndërtuar
    private Set<Integer> visitedCities; // Pikat e vizituara
    private double tourLength;          // Gjatësia totale
    
    // Zgjedhja e pikës së ardhshme bazuar në probabilitet
    public int selectNextCity(double[][] pheromones, double[][] distances, 
                              double alpha, double beta, int numberOfCities) {
        // Llogarit probabilitetet për çdo pikë të pavizituar
        for (int city : unvisitedCities) {
            double pheromone = pheromones[currentCity][city];
            double heuristic = 1.0 / distances[currentCity][city];
            probability = Math.pow(pheromone, alpha) * Math.pow(heuristic, beta);
        }
        // Zgjedh me rrotë ruleti
        return selectedCity;
    }
}
```

### 3. Klasa AntColonyOptimization

Algoritmi kryesor që koordinon të gjitha komponentet:

```java
public class AntColonyOptimization {
    // Parametrat
    private double alpha = 1.0;      // Ndikimi i feromonit
    private double beta = 5.0;       // Ndikimi i distancës
    private double evaporationRate = 0.5;
    
    // Strukturat e të dhënave
    private double[][] pheromones;   // Matrica e feromoneve
    private double[][] distances;    // Matrica e distancave
    
    public void solve() {
        for (int iter = 1; iter <= maxIterations; iter++) {
            initializeAnts();        // Hapi 1
            constructSolutions();    // Hapi 2
            evaluateSolutions();     // Hapi 3 (me 2-opt)
            evaporatePheromones();   // Hapi 4
            updatePheromones();      // Hapi 5
        }
    }
}
```

---

## Optimizimet e Avancuara

### 1. MAX-MIN Ant System (MMAS)

Problemi me ACO bazë është se mund të ndodhë **konvergjencë e parakohshme** - algoritmi ngec në një zgjidhje jo-optimale.

**Zgjidhja:** Vendos kufizime në vlerat e feromonit:

```java
private double minPheromone = 0.0001;  // Parandalon stagnacionin
private double maxPheromone = 10.0;    // Parandalon dominimin

private void evaporatePheromones() {
    for (int i = 0; i < n; i++) {
        for (int j = 0; j < n; j++) {
            pheromones[i][j] *= (1 - evaporationRate);
            
            // Apliko kufizimet
            if (pheromones[i][j] < minPheromone) {
                pheromones[i][j] = minPheromone;
            } else if (pheromones[i][j] > maxPheromone) {
                pheromones[i][j] = maxPheromone;
            }
        }
    }
}
```

### 2. Strategjia Elitiste

Milingona më e mirë globale depoziton feromon shtesë për të përforcuar zgjidhjen e mirë:

```java
private double elitistWeight = 2.0;

private void updatePheromones() {
    // Depozitimi normal nga të gjitha milingonat
    for (Ant ant : ants) {
        double contribution = Q / ant.getTourLength();
        // Depoziton në rrugën e saj
    }
    
    // Përforcimi elitist
    if (bestTour != null) {
        double elitistContribution = elitistWeight * (Q / bestTourLength);
        for (skajet në rrugën më të mirë) {
            pheromones[from][to] += elitistContribution;
        }
    }
}
```

### 3. Optimizimi 2-opt

**2-opt** është një teknikë e kërkimit lokal që përmirëson rrugën duke eliminuar skajet që kryqëzohen:

```
Para 2-opt:          Pas 2-opt:
    A───B                A   B
     \ /                 │   │
      ╳                  │   │
     / \                 │   │
    C───D                C───D
    
(Skajet kryqëzohen)   (Skajet nuk kryqëzohen)
```

**Algoritmi:**
1. Për çdo çift skajesh (i, i+1) dhe (j, j+1)
2. Llogarit kostën aktuale dhe kostën nëse i shkëmbejmë
3. Nëse shkëmbimi përmirëson rrugën, bëje
4. Përsërit derisa nuk ka më përmirësime

```java
private void apply2OptToAnt(Ant ant) {
    boolean improved = true;
    while (improved) {
        improved = false;
        for (int i = 0; i < n - 2; i++) {
            for (int j = i + 2; j < n; j++) {
                double currentDist = d[i][i+1] + d[j][j+1];
                double newDist = d[i][j] + d[i+1][j+1];
                
                if (newDist < currentDist) {
                    reverseSegment(tour, i+1, j);
                    improved = true;
                }
            }
        }
    }
}
```

---

## Analiza e Kompleksitetit

### Kompleksiteti Kohor

| Komponenti | Kompleksiteti | Shpjegimi |
|------------|---------------|-----------|
| Inicializimi | O(n²) | Llogaritja e matricës së distancave |
| Ndërtimi i rrugës | O(n²) | Për çdo milingonë, çdo hap kërkon O(n) |
| Vlerësimi | O(n) | Llogaritja e gjatësisë së rrugës |
| 2-opt | O(n²) | Kontroll i të gjitha çifteve të skajeve |
| Avullimi | O(n²) | Përditësimi i matricës së feromoneve |
| Depozitimi | O(m·n) | m milingona, n skaje për çdo rrugë |

**Kompleksiteti total për një iteracion:** O(m·n²)

**Kompleksiteti total:** O(I·m·n²)

Ku:
- n = numri i pikave
- m = numri i milingonave
- I = numri i iteracioneve

### Kompleksiteti Hapësinor

| Struktura | Hapësira |
|-----------|----------|
| Matrica e distancave | O(n²) |
| Matrica e feromoneve | O(n²) |
| Milingonat | O(m·n) |

**Kompleksiteti total hapësinor:** O(n² + m·n)

---

## Eksperimentet dhe Rezultatet

### Eksperimenti 1: Ndikimi i Parametrave

Me 15 pika dhe 500 iteracione:

| α | β | ρ | Gjatësia e Rrugës | Interpretimi |
|---|---|---|------------------|--------------|
| 0.5 | 2.0 | 0.3 | ~320 | Më shumë eksplorim |
| 1.0 | 5.0 | 0.5 | ~300 | Balancë e mirë (default) |
| 2.0 | 3.0 | 0.7 | ~310 | Ndjek feromonin shumë |
| 1.0 | 10.0 | 0.5 | ~305 | Preferon distancat e shkurtra |

**Përfundimi:** Vlerat default (α=1.0, β=5.0, ρ=0.5) japin rezultate të mira për shumicën e rasteve.

### Eksperimenti 2: Efekti i 2-opt

Me 25 pika:

| Konfigurimi | Gjatësia | Koha | Përmirësimi |
|-------------|----------|------|-------------|
| Pa 2-opt | ~450 | 120ms | - |
| Me 2-opt | ~380 | 350ms | ~15% më e shkurtër |

**Përfundimi:** 2-opt përmirëson ndjeshëm cilësinë e zgjidhjes, por kërkon më shumë kohë.

### Eksperimenti 3: Skalueshmëria

| Numri i Pikave | Koha e Ekzekutimit |
|----------------|-------------------|
| 10 | ~100ms |
| 20 | ~400ms |
| 50 | ~3s |
| 100 | ~15s |

---

## Udhëzime për Ekzekutim

### Kërkesat

- Java 11 ose më e re
- Maven 3.x

### Kompilimi

```bash
cd ant-colony
mvn compile
```

### Ekzekutimi

```bash
mvn exec:java -Dexec.mainClass="aco.Main"
```

### Struktura e Projektit

```
ant-colony/
├── src/
│   └── aco/
│       ├── City.java                  # Përfaqëson një pikë
│       ├── Ant.java                   # Përfaqëson një milingonë
│       ├── AntColonyOptimization.java # Algoritmi kryesor
│       ├── ACOVisualizer.java         # Vizualizimi me Swing
│       └── Main.java                  # Demonstrimet
├── pom.xml                            # Konfigurimi Maven
├── README.md                          # Dokumentacioni bazë
└── DOKUMENTACIONI.md                  # Ky dokument
```

### Shembull i Përdorimit

```java
// Krijo pikat
City[] points = {
    new City(0, 20.0, 50.0, "A"),
    new City(1, 35.0, 80.0, "B"),
    new City(2, 55.0, 90.0, "C"),
    // ...
};

// Konfiguro ACO
AntColonyOptimization aco = new AntColonyOptimization();
aco.setAlpha(1.0);
aco.setBeta(5.0);
aco.setEvaporationRate(0.5);
aco.setNumberOfAnts(50);
aco.setMaxIterations(1000);
aco.setUse2Opt(true);

// Ekzekuto
aco.initialize(points);
aco.solve();

// Merr rezultatet
System.out.println("Gjatësia: " + aco.getBestTourLength());
aco.printBestSolution();
```

---

## Referencat

1. **Dorigo, M., & Stützle, T. (2004).** *Ant Colony Optimization*. MIT Press.
   - Libri themelor për ACO

2. **Dorigo, M., Maniezzo, V., & Colorni, A. (1996).** "Ant System: Optimization by a Colony of Cooperating Agents." *IEEE Transactions on Systems, Man, and Cybernetics*.
   - Punimi origjinal që prezanton Ant System

3. **Stützle, T., & Hoos, H. (2000).** "MAX-MIN Ant System." *Future Generation Computer Systems*.
   - Prezanton kufizimet e feromonit

4. **Lawler, E. L., et al. (1985).** *The Traveling Salesman Problem*. Wiley.
   - Libri klasik për TSP

5. **Talbi, E.-G. (2009).** *Metaheuristics: From Design to Implementation*. Wiley.
   - Përmbledhje e metaheuristikave

---

## Përfundime

Ant Colony Optimization është një algoritëm i fuqishëm për probleme të optimizimit kombinator. Implementimi ynë përfshin:

✅ **Ant System bazë** - Formula origjinale e Dorigo  
✅ **MAX-MIN bounds** - Parandalon stagnacionin  
✅ **Strategjia elitiste** - Përforcon zgjidhjet e mira  
✅ **2-opt local search** - Përmirëson cilësinë e zgjidhjeve  
✅ **Vizualizim grafik** - Ndërfaqe interaktive me Swing  

Projekti demonstron se si biologjia mund të frymëzojë algoritme efektive për probleme komplekse që janë të vështira për metodat tradicionale.

---

*Dokumenti u përgatit për lëndën "Analizë e Algoritmeve" - Universiteti i Prishtinës "Hasan Prishtina"*
