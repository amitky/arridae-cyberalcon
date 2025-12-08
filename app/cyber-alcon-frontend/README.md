# CyberAlconFrontend

This project was generated using [Angular CLI](https://github.com/angular/angular-cli) version 20.3.8. 
Node.js version: 24.11.1 
npm version: 11.6.2 
nvm version: 1.2.2

## Development server

To start a local development server, run:

```bash
ng serve
```

Once the server is running, open your browser and navigate to `http://localhost:4200/`. The application will automatically reload whenever you modify any of the source files.

## Code scaffolding

Angular CLI includes powerful code scaffolding tools. To generate a new component, run:

```bash
ng generate component component-name
```

For a complete list of available schematics (such as `components`, `directives`, or `pipes`), run:

```bash
ng generate --help
```

## Building

To build the project run:

```bash
ng build
```

This will compile your project and store the build artifacts in the `dist/` directory. By default, the production build optimizes your application for performance and speed.

## Running unit tests

To execute unit tests with the [Karma](https://karma-runner.github.io) test runner, use the following command:

```bash
ng test
```

## Running end-to-end tests

For end-to-end (e2e) testing, run:

```bash
ng e2e
```

Angular CLI does not come with an end-to-end testing framework by default. You can choose one that suits your needs.

## Additional Resources

For more information on using the Angular CLI, including detailed command references, visit the [Angular CLI Overview and Command Reference](https://angular.dev/tools/cli) page.





**Project Setup Steps**
Provides clear steps on installing required tools, dependencies, and configuring the environment:
1.Install Node.js (LTS)
2.Install Angular CLI (globally)
3.Install nvm for Node version management
4.Run npm install after cloning the project
5.Start the development server using ng serve




**Project Structure Overview**
project/
│
├── src/
│   ├── app/
│   │   ├── core/                      → global & singleton services
│   │   │   ├── services/
│   │   │   ├── guards/
│   │   │   └── interceptors/
│   │   │
│   │   ├── shared/                    → reusable UI & utilities
│   │   │   ├── components/
│   │   │   ├── pipes/
│   │   │   └── directives/
│   │   │
│   │   ├── modules/                   → logical grouping of features
│   │   │   ├── module-1/
│   │   │   │   ├── components/
│   │   │   │   ├── services/
│   │   │   │
│   │   │   ├── module-2/
│   │   │   │   ├── components/
│   │   │   │   ├── services/
│   │   │   │
│   │   │   └── ...
│   │   │
│   │   └── app.routes.ts              → all application routes
│   │
│   ├── index.html
│   └── main.ts
│
├── angular.json
├── package.json
└── README.md




**Coding Standards**
To maintain high-quality and consistent code:
# General
Follow official Angular Style Guide
Use meaningful folder and file names
Keep components small and focused

# Naming Conventions
Components, Services, Modules → PascalCase
Variables, Functions → camelCase
Shared components & utilities go inside /shared/
Singleton services go inside /core/services/

# Best Practices
Avoid large components
Use reusable components
Use interfaces instead of any
Use Angular reactive forms where possible
Keep logic separate from templates




**Commands Reference**
Commonly used Angular commands:

Generate component	`ng g c component-name`
Generate service	`ng g s service-name`
Generate module	`ng g m module-name`
Build project	`ng build`
Run development `ng serve`
Run unit tests	`ng test`