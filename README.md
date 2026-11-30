# Multi-Model AI Study Assistant

A Java desktop application developed for the Fall 2026 CS151 team project.

## Overview

The Multi-Model AI Study Assistant lets users submit a study question and compare answers from three AI models running locally through Ollama:

- **Llama 3.2 1B** — `llama3.2:1b`
- **Gemma 3 1B** — `gemma3:1b`
- **Qwen3 1.7B** — `qwen3:1.7b`

The application sends the same question to all three models concurrently. Each answer appears in its own response panel as soon as it is available, without waiting for the other models to finish.

The project focuses on object-oriented design and integrating existing AI models rather than training models.

## Features

- A graphical interface for entering study questions.
- Side-by-side answers from all three models.
- Independent response updates as each request completes.
- Response status for each model and elapsed time for successful answers.
- Separate error details for failed requests, timeouts, and invalid responses.

## Architecture

The application follows three required design patterns:

- **Model–View–Controller (MVC):** Separates application state, response displays, and user-input handling.
- **Observer:** The shared Model notifies response Views when its state changes.
- **Strategy:** Each AI model has a Strategy implementing a common interface, with shared HTTP communication handled by the provided `OllamaClient`.

`ResponseProcessor` handles each asynchronous result and delivers it to the controller on Swing's event-dispatch thread. Each model has a 60-second response limit. Submitting a new question starts a new session and the controller ignores late results from earlier questions.

## Technologies

- Java 17+ and Swing
- Ollama
- Maven, JUnit 5, and Gson
- Git and GitHub

## Run the app

Install a JDK (17 or newer), Maven (3.8 or newer), and Ollama. Start the Ollama app or run `ollama serve` in a separate terminal, then download the three models:

```sh
ollama pull llama3.2:1b
ollama pull gemma3:1b
ollama pull qwen3:1.7b
```

From the project root, compile the app and copy its runtime dependencies:

```sh
mvn compile dependency:copy-dependencies "-DincludeScope=runtime"
```

Launch on Windows:

```powershell
java -cp "target/classes;target/dependency/*" studyassistant.StudyAssistantApp
```

Launch on macOS or Linux:

```sh
java -cp "target/classes:target/dependency/*" studyassistant.StudyAssistantApp
```

Enter a question and click **Ask Models**. Ollama must be running at `http://localhost:11434`.

## Testing

Run the JUnit 5 suite from the project root:

```sh
mvn test
```

A passing run reports 12 tests with 0 failures, 0 errors, and 0 skipped. Seven tests cover the model, observer notifications, strategy substitution, and response processing. Five tests cover the Ollama chat request and response format using a temporary local HTTP server. The suite runs without Ollama or downloaded models. The first Maven run needs internet access to download its dependencies.

The Git checkout stores application sources in `src/`. The submission ZIP uses `main/` for the same sources. Both layouts keep tests in `test/` and include a `pom.xml` that configures Maven for that layout.
