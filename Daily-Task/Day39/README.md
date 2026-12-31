# Day 39 – HTML5 & CSS3 Learning

## 1. Learning Objective

To understand HTML5 and CSS3 fundamentals by developing a responsive Event Registration webpage.

The objective is to:
- Structure webpages using semantic HTML elements.
- Create accessible forms with built-in HTML5 validation.
- Understand the difference between semantic and non-semantic elements.
- Style webpages using CSS3.
- Understand Flexbox and CSS Grid layouts.
- Implement responsive designs for mobile, tablet and desktop screens.
- Check webpage quality using Google Lighthouse.

---

## 2. Topics Learned – HTML5

### 2.1 Semantic Elements

Semantic HTML elements clearly describe the purpose of the content.

| Element | Purpose |
|---|---|
| `<header>` | Defines the introductory section of a page. |
| `<nav>` | Contains navigation links. |
| `<main>` | Contains the main page content. |
| `<section>` | Groups related content. |
| `<article>` | Represents independent content. |
| `<footer>` | Defines footer information. |

**Why use semantic elements?**
- Improves code readability.
- Helps search engines understand page structure.
- Improves accessibility for screen readers.

### 2.2 Non-Semantic Elements

Non-semantic elements do not describe the meaning of their content.

| Element | Purpose |
|---|---|
| `<div>` | Groups block-level content. |
| `<span>` | Groups inline content. |

**When to use them?**

Use `<div>` and `<span>` when no suitable semantic element describes the content, or when grouping is needed for styling.

### 2.3 HTML Forms

Forms collect information from users.

Common form elements:

| Element | Purpose |
|---|---|
| `<form>` | Creates a form. |
| `<label>` | Provides a label for an input. |
| `<input>` | Accepts user input. |
| `<select>` | Creates a dropdown list. |
| `<option>` | Defines dropdown options. |
| `<textarea>` | Accepts multi-line text. |
| `<button>` | Creates an interactive button. |

### 2.4 HTML5 Form Validation

HTML5 provides built-in validation without requiring JavaScript.

Important attributes:

| Attribute | Purpose |
|---|---|
| `required` | Makes a field mandatory. |
| `type="email"` | Validates email format. |
| `type="tel"` | Accepts telephone input; does not independently validate its format. |
| `pattern` | Defines an input validation pattern. |
| `min` | Defines the minimum permitted value or date. |
| `max` | Defines the maximum permitted value or date. |
| `maxlength` | Limits the maximum number of characters. |
| `placeholder` | Displays a hint inside an input. |

Example:

```html
<label for="email">Email Address</label>
<input
    type="email"
    id="email"
    name="email"
    required
>
```

Phone number validation:

```html
<label for="phone">Phone Number</label>
<input
    type="tel"
    id="phone"
    name="phone"
    pattern="[6-9][0-9]{9}"
    maxlength="10"
    required
>
```

This pattern accepts a 10-digit Indian mobile number beginning with 6, 7, 8 or 9.

### 2.5 Accessible Labels

Labels help users and screen readers understand form fields.

Example:

```html
<label for="name">Full Name</label>
<input type="text" id="name" name="name" required>
```

The `for` attribute of the label must match the input's `id`.

Benefits:
- Improves accessibility.
- Makes forms easier to understand.
- Allows users to click the label to focus the input.

### 2.6 Radio Buttons and Checkboxes

**Radio buttons:** Allow users to select one option from a group.

```html
<input type="radio" name="mode" value="online">
<label>Online</label>

<input type="radio" name="mode" value="offline">
