# Java Virtual World Simulation

This project is a multi-phase, object-oriented Java simulation where animated entities move, interact, transform, and respond to user events inside a tile-based world.

I built this project over the duration of the whole class across several assignments, gradually transforming a messy starter codebase into a clean, extensible system with advanced behaviors.

The final virtual world includes:

- A fully refactored object-oriented architecture  
- Custom entity hierarchy with animations and behaviors  
- A* pathfinding  
- Interactive mouse-triggered world events  
- Dynamic background + entity transformations  

---

## Project Timeline — What I Built

### **Phase 1 – Refactoring & UML Design**
**Goal:** Turn a poorly designed “God class” system into organized object-oriented code.

I:

- Designed UML class hierarchies for `Entity` and `Task`
- Broke a huge `Entity` class into multiple subclasses
- Created abstract classes + interfaces to remove duplication
- Used inheritance + polymorphism to increase cohesion
- Refactored code without breaking any existing functionality
- Ensured all unit tests continued to pass

---

### **Phase 2 – Extending the Entity System**
**Goal:** Add meaningful new features to the refactored engine.

I:

- Created new concrete entity subclasses
- Added new behavior logic (movement, actions, interactions)
- Integrated new image assets and animation frames
- Introduced new instance variables to drive unique behaviors
- Scheduled events so entities performed continuous actions

---

### **Phase 3 – Pathfinding & Strategy Pattern**
**Goal:** Improve entity pathing using real algorithms.

I:

- Implemented the **Strategy design pattern**
- Refactored entity movement to use `PathingStrategy`
- Used Java Streams and lambdas for functional behavior
- Implemented **A\*** pathfinding including:
  - open/closed sets
  - heuristic scoring
  - path reconstruction
- Ensured movement rules differed per entity (fairy vs dude)

---

### **Phase 4 – Interactive World-Changing Event (Done with a Partner)**
**Goal:** Make the world react to player interaction.

I:

- Modified `VirtualWorld.mousePressed()`
- Triggered dynamic “world event” on click
- Created brand-new entities with custom behavior
- Animated transformations and new sprites
- Changed multiple background tiles programmatically
- Made entities transform other entities as part of behavior
- Ensured everything was fully scheduled and animated

---

## Technologies & Concepts

- Java
- Object-Oriented Programming
- UML / software architecture
- Refactoring large codebases
- Strategy Pattern
- Event scheduling
- Data-driven world configuration
- A\* pathfinding
- Functional programming (Streams + lambdas)
- Sprite animation and image systems
