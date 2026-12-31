# Day 40 – Bootstrap 5

## 1. Learning Objective

To understand Bootstrap 5 and learn how to develop responsive and mobile-friendly webpages using its predefined CSS classes and components.

The main objectives are:

- Understand Bootstrap containers, rows and columns.
- Learn the Bootstrap grid system and breakpoints.
- Apply typography and utility classes.
- Use Bootstrap components such as Navbar, Cards, Forms, Buttons and Modals.
- Understand responsive utilities.
- Customize Bootstrap themes using Sass variables and CSS variables.

---

## 2. Introduction to Bootstrap 5

Bootstrap is a popular front-end CSS framework used to develop responsive and mobile-first websites.

It provides predefined CSS classes and reusable components that reduce the amount of custom CSS required.

### Why Bootstrap?

- Makes responsive webpage development easier.
- Provides a predefined grid system.
- Offers reusable UI components.
- Reduces repetitive CSS code.
- Supports mobile-first design.
- Provides consistent styling across webpages.

### Adding Bootstrap 5

Bootstrap can be included using a CDN link.

```html
<link
    href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/css/bootstrap.min.css"
    rel="stylesheet"
>
```

The Bootstrap JavaScript bundle is required for interactive components such as modals and dropdowns.

```html
<script
    src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/js/bootstrap.bundle.min.js">
</script>
```

---

## 3. Bootstrap Grid System

Bootstrap uses a responsive 12-column grid system to arrange webpage content.

The grid system consists of:

1. Container
2. Row
3. Columns

### 3.1 Containers

Containers provide a wrapper for webpage content and control its width.

Types:

| Class | Purpose |
|---|---|
| `.container` | Responsive fixed-width container. |
| `.container-fluid` | Full-width container. |
| `.container-{breakpoint}` | Full width until the specified breakpoint, then a maximum width. |

Example:

```html
<div class="container">
    <h2>Welcome to Bootstrap</h2>
</div>
```

### 3.2 Rows

Rows are used to group columns horizontally.

```html
<div class="container">
    <div class="row">
        <div class="col">Column 1</div>
        <div class="col">Column 2</div>
    </div>
</div>
```

### 3.3 Columns

Columns divide the available row space into sections.

Bootstrap provides 12 grid columns.

Example:

```html
<div class="container">
    <div class="row">
        <div class="col-6">Left Section</div>
        <div class="col-6">Right Section</div>
    </div>
</div>
```

Each column occupies 6 out of 12 grid units.

### 3.4 Responsive Grid

Different column sizes can be specified for different screen sizes.

```html
<div class="row">
    <div class="col-12 col-md-6 col-lg-4">
        Card 1
    </div>

    <div class="col-12 col-md-6 col-lg-4">
        Card 2
    </div>

    <div class="col-12 col-md-6 col-lg-4">
        Card 3
    </div>
</div>
```

Explanation:

- Mobile: Each card occupies the full width.
- Tablet: Each card occupies half the row.
- Desktop: Each card occupies one-third of the row.

---

## 4. Bootstrap Breakpoints

Breakpoints determine when responsive layouts change according to screen width.

Bootstrap 5 default breakpoints:

| Breakpoint | Screen Width | Device |
|---|---:|---|
| xs | Below 576px | Extra small |
| sm | 576px and above | Small |
| md | 768px and above | Medium |
| lg | 992px and above | Large |
| xl | 1200px and above | Extra large |
| xxl | 1400px and above | Extra extra large |

Example:

```html
<div class="col-12 col-md-6 col-lg-4">
    Responsive Content
</div>
```

**Why use breakpoints?**

They allow the webpage layout to adjust automatically for mobile, tablet and desktop screens.

---

## 5. Bootstrap Typography

Bootstrap provides predefined typography classes to style text.

Common classes:

| Class | Purpose |
|---|---|
| `.h1` to `.h6` | Applies heading styles. |
| `.display-1` to `.display-6` | Creates large display headings. |
| `.lead` | Highlights introductory paragraphs. |
| `.text-center` | Centers text. |
| `.text-start` | Aligns text to the start. |
| `.text-end` | Aligns text to the end. |
| `.fw-bold` | Makes text bold. |
| `.fst-italic` | Makes text italic. |
| `.text-muted` | Applies muted text styling. |

Example:

```html
<h1 class="display-4 text-center">
    Event Registration
</h1>

<p class="lead text-center">
    Register for our upcoming events.
</p>
```

---

## 6. Bootstrap Utility Classes

Utility classes provide predefined styles for spacing, colours, sizing, alignment and display.

### 6.1 Spacing Utilities

Bootstrap uses margin and padding utility classes.

Examples:

| Class | Purpose |
|---|---|
| `m-3` | Applies margin on all sides. |
| `mt-3` | Applies top margin. |
| `mb-3` | Applies bottom margin. |
| `p-3` | Applies padding on all sides. |
| `px-3` | Applies horizontal padding. |
| `py-3` | Applies vertical padding. |

### 6.2 Colour Utilities

| Class | Purpose |
|---|---|
| `text-primary` | Primary text colour. |
| `text-success` | Success text colour. |
| `text-danger` | Danger text colour. |
| `bg-primary` | Primary background colour. |
| `bg-light` | Light background. |
| `bg-dark` | Dark background. |

### 6.3 Display Utilities

| Class | Purpose |
|---|---|
| `d-none` | Hides an element. |
| `d-block` | Displays an element as block. |
| `d-flex` | Enables Flexbox. |
| `d-grid` | Enables CSS Grid. |
| `d-inline` | Displays an inline element. |

Example:

```html
<div class="d-flex justify-content-between align-items-center p-3">
    <h3>Events</h3>
    <button class="btn btn-primary">Register</button>
</div>
```

---

## 7. Bootstrap Components

Bootstrap provides ready-made components that can be reused in webpages.

### 7.1 Navbar

A Navbar is used to create website navigation menus.

```html
<nav class="navbar navbar-expand-lg navbar-dark bg-dark">
    <div class="container">
        <a class="navbar-brand" href="#">EventHub</a>

        <button class="navbar-toggler"
                type="button"
                data-bs-toggle="collapse"
                data-bs-target="#navbarMenu"
                aria-controls="navbarMenu"
                aria-expanded="false"
                aria-label="Toggle navigation">

            <span class="navbar-toggler-icon"></span>
        </button>

        <div class="collapse navbar-collapse" id="navbarMenu">
            <ul class="navbar-nav ms-auto">
                <li class="nav-item">
                    <a class="nav-link" href="#">Home</a>
                </li>
                <li class="nav-item">
                    <a class="nav-link" href="#">Events</a>
                </li>
            </ul>
        </div>
    </div>
</nav>
```

Important classes:
- `navbar`
- `navbar-expand-lg`
- `navbar-brand`
- `navbar-nav`
- `nav-link`
- `ms-auto`

### 7.2 Cards

Cards are used to display related information inside a structured container.

```html
<div class="card" style="width: 18rem;">
    <div class="card-body">
        <h5 class="card-title">Web Development Workshop</h5>

        <p class="card-text">
            Learn modern web development technologies.
        </p>

        <a href="#" class="btn btn-primary">
            Register
        </a>
    </div>
</div>
```

Important classes:
- `card`
- `card-body`
- `card-title`
- `card-text`
- `card-img-top`

### 7.3 Forms

Bootstrap provides predefined classes for styling form controls.

```html
<form>
    <div class="mb-3">
        <label for="email" class="form-label">
            Email Address
        </label>

        <input type="email"
               class="form-control"
               id="email"
               placeholder="Enter your email"
               required>
    </div>

    <button type="submit" class="btn btn-primary">
        Submit
    </button>
</form>
```

Important classes:
- `form-label`
- `form-control`
- `form-select`
- `form-check`
- `form-check-input`
- `form-check-label`

### 7.4 Buttons

Bootstrap provides predefined button styles.

```html
<button class="btn btn-primary">Primary</button>
<button class="btn btn-success">Success</button>
<button class="btn btn-danger">Delete</button>
<button class="btn btn-outline-primary">Outline</button>
```

Common button classes:
- `btn`
- `btn-primary`
- `btn-success`
- `btn-danger`
- `btn-warning`
- `btn-outline-primary`
- `btn-lg`
- `btn-sm`

### 7.5 Modals

A modal is a popup dialog displayed over the webpage.

It is useful for displaying additional information, confirmation messages or registration details.

Example:

```html
<button class="btn btn-primary"
        data-bs-toggle="modal"
        data-bs-target="#eventModal">
    View Details
</button>

<div class="modal fade" id="eventModal" tabindex="-1"
     aria-labelledby="eventModalLabel" aria-hidden="true">

    <div class="modal-dialog">
        <div class="modal-content">

            <div class="modal-header">
                <h5 class="modal-title" id="eventModalLabel">
                    Event Details
                </h5>

                <button type="button"
                        class="btn-close"
                        data-bs-dismiss="modal"
                        aria-label="Close">
                </button>
            </div>

            <div class="modal-body">
                Welcome to our event!
            </div>

        </div>
    </div>
</div>
```

**Important:** Bootstrap's JavaScript bundle is required for modal functionality.

---

## 8. Responsive Utilities

Responsive utilities allow elements to appear, disappear or change layout at different screen sizes.

Example:

```html
<div class="d-none d-md-block">
    Visible on medium and larger screens.
</div>

<div class="d-block d-md-none">
    Visible only on small screens.
</div>
```

Explanation:

- `d-none`: Hides the element.
- `d-md-block`: Displays it as a block at medium screens and above.
- `d-md-none`: Hides it at medium screens and above.

These utilities help create different experiences for mobile and desktop users.

---

## 9. Bootstrap Theme Customization

Bootstrap themes can be customized to match a website's design.

Two approaches:

### 9.1 CSS Variables

CSS variables allow certain Bootstrap theme values to be overridden.

Example:

```css
:root {
    --bs-primary: #6f42c1;
    --bs-success: #198754;
    --bs-body-bg: #f8f9fa;
    --bs-body-color: #212529;
}
```

For individual components, Bootstrap also exposes component-specific CSS variables.

### 9.2 Sass Variables

Sass variables allow Bootstrap's theme and design settings to be customized before compiling Bootstrap CSS.

Example:

```scss
$primary: #6f42c1;
$success: #198754;
$border-radius: 12px;

@import "bootstrap/scss/bootstrap";
```

**Difference:**

- CSS variables can be changed at runtime through CSS.
- Sass variables are used during stylesheet compilation to customize Bootstrap's generated styles.

---

## 10. Practical Implementation

### Project: Responsive Event Registration Page

Bootstrap concepts can be applied to create a responsive Event Registration webpage.

Features:

1. Responsive Navbar.
2. Container-based page layout.
3. Grid-based event cards.
4. Bootstrap typography classes.
5. Utility classes for spacing and alignment.
6. Registration form with Bootstrap styling.
7. Buttons for form submission.
8. Modal for displaying event information.
9. Responsive breakpoints for mobile, tablet and desktop.
10. Custom theme colours.

---

## 11. Key Learning Outcomes

After completing Bootstrap 5 learning, I understood:

- What Bootstrap is and why it is used.
- How Bootstrap containers, rows and columns work.
- How the 12-column grid system arranges content.
- How breakpoints control responsive layouts.
- How to style text using typography utilities.
- How utility classes simplify spacing, colours and alignment.
- How to create reusable Navbar, Card, Form, Button and Modal components.
- How responsive display utilities control element visibility.
- How to customize Bootstrap themes using Sass and CSS variables.

---

## 12. Conclusion

Bootstrap 5 provides a collection of responsive layout systems, utility classes and reusable components that simplify frontend development.

Through this learning, I understood how to build responsive webpages using the Bootstrap grid system, apply predefined styles, use common UI components and customize themes. These concepts help in developing consistent and mobile-friendly web applications with less custom CSS.