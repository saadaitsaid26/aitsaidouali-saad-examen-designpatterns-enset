# Shipment Management — Design Patterns

An academic Java application for modeling parcel shipments, chained routes, pricing policies, shipment states, access control, and customer notifications. The project applies five required design patterns, compile-time AspectJ weaving, and a JavaFX interface without FXML.

The repository also contains a gallery of the real project captures in [`docs/captures/`](docs/captures/). The LaTeX report source and its build outputs remain local under `report/`.

## Features

- Build a shipment from an ordered, non-empty route whose segments connect end to end.
- Estimate costs using Standard or Express policies, a legacy calculator adapter, and stackable fixed-price options.
- Control the shipment lifecycle through `Preparation`, `EnTransit`, and `Livree` states.
- Notify registered observers after successful state transitions.
- Log model calls and enforce agent-only shipment and delivery transitions with AspectJ aspects.
- Demonstrate the model in a console program and manage a shipment through a JavaFX desktop interface.

## Design patterns and cross-cutting behavior

| Pattern | Implementation | Responsibility |
| --- | --- | --- |
| Strategy | `PolitiqueTarifaire`, `TarifStandard`, `TarifExpress` | Select the cost policy for each route segment. |
| Adapter | `AncienCalculateurAdapter` | Convert kilograms to rounded grams and legacy centimes to dirhams. |
| Decorator | `OptionTarifaire` | Add cumulative fixed-price options without changing the base policy. |
| State | `EtatExpedition`, `Preparation`, `EnTransit`, `Livree` | Permit or reject operations according to the shipment lifecycle. |
| Observer | `ObservateurExpedition`, `TableauDeBord`, `ServiceInfoClient` | React to successful shipment state transitions. |

`JournalisationAspect` logs application-model calls and their outcomes. `SecuriteAspect` restricts dispatch and delivery confirmation to the `AGENT` role. Q5 also proposes Factory, Builder, and Facade improvements; those proposals are documented but not implemented in Java.

## Business rules

- Parcel weight and route-segment distance must be greater than zero.
- Every segment after the first must start where the previous segment ended.
- An empty or disconnected route is rejected.
- Standard price: `5 + 0.08 × distanceKm + 1.50 × weightKg`.
- Express price: `10 + 0.12 × distanceKm + 2.00 × weightKg`.
- Options: reinforced tracking `+3 DH`; special handling `+7 DH`.
- Costs are displayed to two decimal places. The legacy calculator is a documented demonstration stub, not a production tariff.

## Technology

| Component | Version/configuration |
| --- | --- |
| Java | JDK 17; Maven compiler release 17 |
| Maven | 3.9.15 used for the project build |
| AspectJ | 1.9.27; `aspectj-maven-plugin` 1.17.1 |
| JavaFX | 21.0.13; `javafx-maven-plugin` 0.0.8 |
| Build | Maven with compile-time AspectJ weaving |

Use JDK 17 for repeatable builds and UI runs. IntelliJ IDEA’s Project SDK and Maven Runner JRE should both point to that JDK when building from the IDE.

## Build and run

From the repository root, compile the project:

```powershell
mvn clean compile
```

Run the console demonstration of scenarios T1–T10:

```powershell
mvn -q exec:java "-Dexec.mainClass=com.project.expedition.Demo.Demo"
```

The demonstration reports the expected totals `62,60 DH` for Standard plus Express, `72,60 DH` with both options on the first segment, and `103,40 DH` when the first segment uses the legacy adapter.

Launch the JavaFX interface:

```powershell
mvn javafx:run
```

The interface is implemented in Java under `com.project.expedition.ui.App`; it does not use FXML.

## Project layout

```text
src/main/java/com/project/expedition/
├── Demo/       Console demonstration, scenarios T1–T10
├── aspect/     AspectJ logging and access-control aspects
├── etat/       Shipment state implementations
├── legacy/     Legacy calculator stub and adapter
├── model/      Shipment, parcel, site, and route segment model
├── observer/   Observer contract and console observers
├── security/   Current security role context
├── tarif/      Pricing strategies and option decorator
└── ui/         JavaFX application

docs/
├── captures/   Captures embedded in this README
└── uml/        Published Q2 UML diagrams

report/         Local LaTeX report, PDF, and source captures (Git-ignored)
```

## Capture gallery

The PNGs below are copies of the captures used by the local report, so they remain viewable from the repository. Captions follow the report’s figure numbering.

### Foundation and UML

<details>
<summary>fig00 — Environment and initial compilation</summary>

![fig00 — Environment and initial compilation](docs/captures/fig00_p0_versions.png)
</details>

<details>
<summary>fig01 — UML overview</summary>

![fig01 — UML overview](docs/captures/fig01_p1_uml.png)
</details>

<details>
<summary>fig01 — Pricing detail: Strategy, Adapter, and Decorator</summary>

![fig01 pricing detail](docs/captures/fig01_p1_uml_tarification.png)
</details>

<details>
<summary>fig01 — State and Observer detail</summary>

![fig01 state and observer detail](docs/captures/fig01_p1_uml_etats_observer.png)
</details>

### Model and AspectJ

<details>
<summary>fig02 — Pricing policies and stackable options</summary>

![fig02 — Pricing policies and stackable options](docs/captures/fig02_p2_tarification.png)
</details>

<details>
<summary>fig03 — Shipment model and lifecycle</summary>

![fig03 — Shipment model and lifecycle](docs/captures/fig03_p3_etats.png)
</details>

<details>
<summary>fig04 — Observer notifications and subscriptions</summary>

![fig04 — Observer notifications and subscriptions](docs/captures/fig04_p4_observer.png)
</details>

<details>
<summary>fig05 — AspectJ logging and access control</summary>

![fig05 — AspectJ logging and access control](docs/captures/fig05_p5_aspectj.png)
</details>

### Console scenarios

<details>
<summary>fig06 — Pricing scenarios T1–T3</summary>

![fig06 — Pricing scenarios T1–T3](docs/captures/fig06_p6_tests_tarifs.png)
</details>

<details>
<summary>fig07 — State scenarios T6–T8</summary>

![fig07 — State scenarios T6–T8](docs/captures/fig07_p6_tests_etats.png)
</details>

<details>
<summary>fig08 — Security scenarios T4–T5</summary>

![fig08 — Security scenarios T4–T5](docs/captures/fig08_p6_tests_securite.png)
</details>

<details>
<summary>fig09 — Observer and route scenarios T9–T10</summary>

![fig09 — Observer and route scenarios T9–T10](docs/captures/fig09_p6_tests_observer.png)
</details>

### Proposed improvements and JavaFX

<details>
<summary>fig10 — Proposed architectural improvements</summary>

![fig10 — Proposed architectural improvements](docs/captures/fig10_p7_patterns.png)
</details>

<details>
<summary>fig11 — Initial JavaFX window</summary>

![fig11 — Initial JavaFX window](docs/captures/fig11_p8_interface_initiale.png)
</details>

<details>
<summary>fig12 — Route construction and pricing</summary>

![fig12 — Route construction and pricing](docs/captures/fig12_p8_interface_itineraire.png)
</details>

<details>
<summary>fig13 — Notifications and state transitions</summary>

![fig13 — Notifications and state transitions](docs/captures/fig13_p8_interface_notifications.png)
</details>

### Final validation

<details>
<summary>fig14 — IntelliJ rebuild output</summary>

![fig14 — IntelliJ rebuild output](docs/captures/fig14_p9_validation_finale.png)

This supplied IntelliJ capture shows a successful IDE rebuild and reports `javac 21.0.11`. The Maven project targets Java 17 through `maven.compiler.release`.
</details>

## UML and report

The published UML diagrams are also available in [`UML.md`](UML.md) and [`docs/uml/`](docs/uml/). The full LaTeX report is maintained locally in `report/`; that directory is ignored by Git. The PNG copies in `docs/captures/` are tracked separately for this repository gallery.
