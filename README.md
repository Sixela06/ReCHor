# ReCHor

A Swiss public transport journey planner, built as the class project for CS-108.

Given a departure stop, an arrival stop, a date and a time, ReCHor finds optimal ways to travel between them. It performs the same kind of search as cff.ch, search.ch or bahn.de, with occasional minor differences due to the search algorithm used.

## Features

- **Offline search**: works on timetable data downloaded beforehand, derived from the official Swiss public transport timetable. No Internet connection is needed for searching.
- **Multi-criteria optimization**: considers departure time, arrival time and number of transfers simultaneously.
- **Graphical interface**: lists the journeys found on the left and shows the details of the selected one on the right.
- **Map view**: displays the selected journey on [uMap](https://umap.osm.ch/), using the instance run by the Swiss branch of OpenStreetMap.
- **Calendar export**: exports a journey in iCalendar format, which most calendar applications can import.

## Pareto-optimal results

The journeys proposed are Pareto-optimal: if one is better than another on some criterion, it is necessarily worse on at least one other.

For example, when travelling from *Ecublens VD, EPFL* to *Gruyères* on 18 February 2025 around 16:00:

| Departure | Transfers | Trade-off |
|-----------|-----------|-----------|
| 15:55     | 3         | Fewer transfers, but leaves earlier |
| 16:13     | 4         | Leaves later, but has one more transfer |

The choice between them is left to the user.

## Limitations

- The map line only connects the stops where the vehicles actually call, so it gives a general idea of the route rather than its exact path.
- Results may differ slightly from those of official planners, for instance by suggesting a different train on one leg without affecting the rest of the journey.

## Project organization

The project is developed over 12 weekly stages, by groups of at most two people.

| Part | Stages | Guidance |
|------|--------|----------|
| 1    | 1–6    | Closely guided |
| 2    | 7–11   | Less guided |
| 3    | 12 (optional) | Almost entirely free |

## Authors

- Alexis Rodet
- Kenan Hofstetter
## Academic integrity

This is coursework subject to the course's plagiarism rules. If you are taking CS-108, do not copy this code.
