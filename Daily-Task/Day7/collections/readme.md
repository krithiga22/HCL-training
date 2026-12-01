# Day 07 – Collections Framework (Part 1)

## 1. Concepts Learned

### Java Collections Framework

The Collections Framework provides ready-made interfaces and classes to store, manage, and manipulate groups of objects.

### Collection Interfaces

| Interface | Description |
|---|---|
| `List` | Ordered collection that allows duplicate elements. |
| `Set` | Collection that stores unique elements. |
| `Queue` | Collection used to process elements, generally in FIFO order. |

### Collection Implementations

| Class | Description |
|---|---|
| `ArrayList` | Dynamic array; fast indexed access and slower middle insertions/removals. |
| `LinkedList` | Doubly linked list; efficient insertion/removal at known positions, slower indexed access. |
| `HashSet` | Stores unique elements without guaranteed iteration order. |
| `LinkedHashSet` | Maintains insertion order and prevents duplicates. |
| `TreeSet` | Stores unique elements in sorted order. |
| `ArrayDeque` | Double-ended queue supporting insertion and removal at both ends. |
| `PriorityQueue` | Processes elements based on priority rather than insertion order. |

### Iteration Patterns

- **Enhanced for loop:** Simple way to traverse collections.
- **Iterator:** Traverses elements and supports safe removal using `Iterator.remove()`.
- **ListIterator:** Supports forward and backward traversal, addition, replacement, and removal in a List.
- **ConcurrentModificationException:** May occur when a collection is structurally modified during iteration outside the iterator's supported operations.

### ArrayList vs LinkedList

| Feature | ArrayList | LinkedList |
|---|---|---|
| Internal Structure | Dynamic Array | Doubly Linked List |
| Access by Index | Fast – O(1) | Slow – O(n) |
| Insert at Middle | O(n) | O(n) to locate; O(1) once position is reached |
| Memory | Generally lower overhead | Higher overhead due to node links |
| Best Use | Frequent searching and indexed access | Frequent operations at list ends |

## 2. Hands-on Implementation – Library Waitlist

Developed a Library Waitlist application to practice different collection types and their use cases.

### Collections Used

- **ArrayList – Book Catalogue**
  - Stored the library book catalogue.
  - Practiced adding, retrieving, and displaying books.

- **LinkedHashSet – Duplicate Prevention**
  - Stored unique registered student IDs.
  - Maintained insertion order while preventing duplicate registrations.

- **ArrayDeque – Library Waitlist**
  - Managed students waiting for books.
  - Practiced adding and removing students from both ends.

- **PriorityQueue – Faculty-First Requests**
  - Prioritized faculty requests over regular student requests.
  - Used a custom comparator to define request priority.

- **Iterator – Overdue Items**
  - Traversed overdue book records.
  - Used `Iterator.remove()` to safely remove overdue entries.

### Performance Comparison

Compared `ArrayList` and `LinkedList` by measuring:

- Insertion performance.
- Indexed retrieval using `get(i)`.
- Execution time for different collection operations.

Recorded the results in a timing table.

## 3. Key Takeaways

- Understood the purpose of the Java Collections Framework.
- Learned when to choose List, Set, and Queue.
- Understood the differences between common collection implementations.
- Practiced duplicate prevention using Set.
- Learned FIFO and priority-based processing.
- Understood safe collection modification using Iterator.
- Learned how `ConcurrentModificationException` occurs.
- Compared ArrayList and LinkedList performance.

## 4. Deliverables

- Library Waitlist Java application.
- ArrayList-based book catalogue.
- LinkedHashSet-based duplicate prevention.
- ArrayDeque-based waitlist.
- PriorityQueue-based faculty prioritization.
- Iterator-based overdue item removal.
- ArrayList vs LinkedList performance timing table.


