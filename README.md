
# PDF RAG System

A Retrieval-Augmented Generation (RAG) based application built using Java and Spring Boot. It allows users to upload PDF documents and ask questions based on their content.

The application extracts text from PDFs, divides the content into smaller chunks, generates vector embeddings using Ollama, and stores them in MySQL. When a user asks a question, the system retrieves the most relevant chunks using cosine similarity and passes the retrieved context to an LLM to generate an answer.

## Features

- Upload PDF documents.
- Extract text from PDF files.
- Split extracted text into smaller chunks.
- Generate embeddings using Ollama.
- Store document chunks and embeddings in MySQL.
- Perform semantic similarity search using cosine similarity.
- Retrieve the top 3 relevant document chunks.
- Generate context-based answers using Llama 3.2.
- Ask questions about uploaded PDF documents.
- REST APIs for document upload and question answering.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot 4.2.1 | Backend framework |
| Spring AI 2.1.1 | AI model integration |
| Spring Data JPA | Database operations |
| MySQL | Store document chunks and embeddings |
| Apache PDFBox | PDF text extraction |
| Ollama | Run local AI models |
| Llama 3.2 | Generate answers |
| nomic-embed-text | Generate text embeddings |
| Maven | Dependency management |
| Postman | API testing |

## Project Architecture

```text
                  PDF RAG SYSTEM
                         |
              +----------+----------+
              |                     |
         PDF Upload              Ask Question
              |                     |
       Extract PDF Text       Generate Question
              |                Embedding
         Text Chunking               |
              |                     |
       Generate Embeddings    Vector Similarity Search
              |                     |
         Store in MySQL       Retrieve Top 3 Chunks
                                    |
                             Build Context Prompt
                                    |
                               Llama 3.2
                                    |
                              Final Answer
```

## Project Structure

```text
pdf-rag-system/
|
├── src/
│   ├── main/
│   │   ├── java/com/example/pdfrag/
│   │   │   |
│   │   │   ├── PdfRagSystemApplication.java
│   │   │   |
│   │   │   ├── controller/
│   │   │   │   ├── DocumentController.java
│   │   │   │   └── ChatController.java
│   │   │   |
│   │   │   ├── service/
│   │   │   │   ├── DocumentService.java
│   │   │   │   ├── PdfExtractionService.java
│   │   │   │   ├── ChunkingService.java
│   │   │   │   ├── EmbeddingService.java
│   │   │   │   ├── VectorSearchService.java
│   │   │   │   └── RagService.java
│   │   │   |
│   │   │   ├── repository/
│   │   │   │   └── DocumentChunkRepository.java
│   │   │   |
│   │   │   ├── entity/
│   │   │   │   └── DocumentChunk.java
│   │   │   |
│   │   │   ├── dto/
│   │   │   │   ├── ChatRequest.java
│   │   │   │   ├── ChatResponse.java
│   │   │   │   └── DocumentUploadResponse.java
│   │   │   |
│   │   │   └── exception/
│   │   │       ├── GlobalExceptionHandler.java
│   │   │       └── DocumentProcessingException.java
│   │   |
│   │   └── resources/
│   │       └── application.properties
│   |
│   └── test/
│
├── uploads/
├── pom.xml
└── README.md
```

## Prerequisites

Before running the application, install:

1. Java 21
2. Maven
3. MySQL
4. Ollama
5. Postman

## Installation and Setup

### 1. Clone the Repository

```bash
git clone <your-github-repository-url>

cd pdf-rag-system
```

### 2. Configure MySQL

Create the database:

```sql
CREATE DATABASE pdf_rag_db;
```

Update `application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/pdf_rag_db
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

### 3. Install Ollama Models

Download and install Ollama from:

https://ollama.com/

Pull the required models:

```bash
ollama pull llama3.2

ollama pull nomic-embed-text
```

Verify installed models:

```bash
ollama list
```

### 4. Configure Ollama

Add the following properties:

```properties
spring.ai.ollama.base-url=http://localhost:11434

spring.ai.ollama.chat.options.model=llama3.2

spring.ai.ollama.embedding.options.model=nomic-embed-text
```

### 5. Run the Application

Build the project:

```bash
mvn clean install
```

Start Spring Boot:

```bash
mvn spring-boot:run
```

Application runs at:

```text
http://localhost:8080
```

## API Documentation

### 1. Upload PDF Document

**Endpoint:**

```http
POST /api/documents/upload
```

**URL:**

```text
http://localhost:8080/api/documents/upload
```

**Request Body:**

Select `form-data` in Postman.

| Key | Type | Value |
|---|---|---|
| file | File | Select PDF document |

**Example Response:**

```json
{
  "message": "Document processed successfully",
  "documentName": "java-notes.pdf",
  "totalChunks": 10
}
```

### 2. Ask Question

**Endpoint:**

```http
POST /api/chat/ask
```

**URL:**

```text
http://localhost:8080/api/chat/ask
```

**Request Body:**

```json
{
  "question": "What is the main topic discussed in this PDF?"
}
```

**Example Response:**

```json
{
  "question": "What is the main topic discussed in this PDF?",
  "answer": "The document discusses ...",
  "sources": [
    "java-notes.pdf"
  ]
}
```

## How RAG Works

The application follows these steps:

### 1. Document Ingestion

- User uploads a PDF.
- Apache PDFBox extracts text.
- Extracted text is divided into smaller chunks.
- Each chunk is converted into a numerical embedding using `nomic-embed-text`.
- Chunks and their embeddings are stored in MySQL.

### 2. Question Processing

- User submits a question.
- The question is converted into an embedding using the same embedding model.
- The system retrieves stored embeddings from MySQL.
- Cosine similarity is calculated between the question embedding and document chunk embeddings.
- The three most relevant chunks are selected.

### 3. Answer Generation

- Retrieved chunks are combined into a context.
- The question and context are passed to Llama 3.2.
- The LLM generates an answer based on the retrieved document content.
- The answer and source document names are returned through the REST API.

## Cosine Similarity

Cosine similarity measures how similar two vectors are by calculating the cosine of the angle between them.

Formula:

```text
                 A . B
Similarity = ---------------
              ||A|| x ||B||
```

Where:

- A = Question embedding.
- B = Document chunk embedding.
- A . B = Dot product.
- ||A|| and ||B|| = Vector magnitudes.

A higher score indicates greater similarity.

## Database

The application uses MySQL to store document chunks and embeddings.

Main table:

```text
document_chunks
```

Important fields:

| Column | Description |
|---|---|
| id | Unique chunk identifier |
| document_name | Original PDF filename |
| chunk_text | Extracted document content |
| embedding | JSON serialized embedding vector |
| chunk_number | Position of chunk in document |
| created_at | Record creation timestamp |

## Future Improvements

- Implement document deletion.
- Support multiple document collections.
- Add document-level filtering during retrieval.
- Implement persistent vector indexing.
- Improve chunking using sentence-aware strategies.
- Add similarity score thresholds.
- Implement streaming AI responses.
- Build a React frontend.
- Add user authentication and document access control.
- Improve protection against prompt injection in retrieved documents.

## Learning Objectives

This project demonstrates practical implementation of:

- Retrieval-Augmented Generation.
- Text embeddings.
- Semantic search.
- Vector similarity.
- Cosine similarity.
- PDF processing.
- LLM integration.
- Prompt engineering.
- REST API development.
- Database persistence.
- Java-based AI application development.

## Author

**Amit Kumar Jha**

GitHub: https://github.com/amitjha95704

LinkedIn: https://www.linkedin.com/in/amit-jha-0a9a71284/
