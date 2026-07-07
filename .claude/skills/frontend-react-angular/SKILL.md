---
name: frontend-react-angular
description: Frontend coding standards for React and Angular. Use whenever writing, reviewing, or modifying frontend TypeScript/JavaScript code in this project (components, services, state management, tests).
---

# Frontend Skills — React & Angular

Standards to follow when writing or modifying frontend code in this project. Apply the React section for React code and the Angular section for Angular code; the shared section applies to both.

## Shared

- Use TypeScript, not plain JavaScript, for all new frontend code.
- Prefer `const`/`let` over `var`; never use `var`.
- Use strict typing — avoid `any`; prefer explicit interfaces/types or generics.
- Use arrow functions and array methods (`map`, `filter`, `reduce`) over imperative loops.
- Keep components/services small and single-purpose; extract shared logic into hooks (React) or services (Angular) instead of duplicating it.
- Co-locate a component's styles, tests, and markup with the component file.
- Write unit tests for new components and logic; don't ship untested state-changing code.

## React

- Use functional components with hooks — no class components.
- Manage local state with `useState`/`useReducer`; manage derived state with `useMemo`; manage side effects with `useEffect` (with correct dependency arrays).
- Use `useCallback` for functions passed to memoized child components.
- Prefer composition (children, render props, custom hooks) over inheritance or prop-drilling; lift shared state up or use context when prop-drilling gets deep.
- Use React Query / SWR (or the project's existing data-fetching library) for server state instead of manual `useEffect` fetch calls, when available.
- Name custom hooks with a `use` prefix (`useAuth`, `useDebounce`).
- Test with React Testing Library — query by role/text as a user would, not by implementation detail (avoid testing internal state directly).

## Angular

- Use standalone components (Angular 15+) unless the project's existing modules require `NgModule`-based components for consistency.
- Use the `inject()` function or constructor injection for DI — be consistent with the surrounding file.
- Use `OnPush` change detection for presentational components; keep component classes thin and delegate business logic to injectable services.
- Use RxJS operators (`map`, `switchMap`, `filter`, `debounceTime`) over manual subscription management; always unsubscribe (`takeUntilDestroyed()` or `async` pipe in templates) to avoid leaks.
- Prefer the `async` pipe in templates over manual `.subscribe()` + component field assignment.
- Use reactive forms (`FormGroup`/`FormControl`) over template-driven forms for anything beyond trivial inputs.
- Test with TestBed and Angular Testing Library / Jasmine+Karma (or Jest, if configured), following the project's existing test setup.