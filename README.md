# Fintech Payments Integration Platform

This platform facilitates seamless payment processing and integration with various financial services, offering both a robust backend for transaction management and a user-friendly frontend for monitoring and administration.

## Project Structure

The project is organized into three main directories: `backend`, `frontend`, and `k8s`.

*   **`backend/`**:
    This directory contains a Spring Boot application responsible for core payment processing logic. It handles transaction orchestration, integrates with various financial services, and manages data persistence.

*   **`frontend/`**:
    This directory houses a React.js application that provides the user interface for the platform. It allows users to manage payment transactions, view real-time statistics, and monitor system health.

*   **`k8s/`**:
    This directory contains Kubernetes configuration files (YAMLs) for deploying both the backend and frontend services to a Kubernetes cluster. It includes deployments, services, ingress, and other necessary resources.

## Setup

You can choose to set up the project using Docker for containerized development or a local development environment.

### Docker Setup

To set up the project using Docker, ensure you have Docker Desktop installed and running.

1.  **Clone the repository:**
    ```bash
    git clone <repository-url>
    cd fintech-payments-integration-platform
    ```
2.  **Environment Variables:**
    Create a `.env.local` file in the root directory, similar to `.env.example` (if provided), and fill in the necessary environment variables for your local Docker environment.

### Local Development Setup

To set up the project for local development:

1.  **Backend (Java/Spring Boot):**
    *   Ensure you have Java Development Kit (JDK) 17 or higher installed.
    *   Apache Maven is required for building the project.
    *   A PostgreSQL database instance accessible locally. You will need to create a database and user for the application (e.g., `phonepe_staging_db`, `staging_user`, `staging_password`). Update `application.yml` or `application-staging.yml` in `backend/src/main/resources/` with your database credentials.

2.  **Frontend (React.js):**
    *   Ensure you have Node.js (LTS version recommended) and npm/yarn installed.

## Running the Application

You can run the application using Docker Compose or by running the backend and frontend services locally.

### Running with Docker Compose (Recommended for Local Development)

This method uses Docker Compose to build and run both the backend and frontend services in containers.

1.  **Prerequisites:**
    *   Docker Desktop installed and running.
    *   A local PostgreSQL database server running and accessible. The database `phonepe_staging_db` should exist and be accessible with the `staging_user` and `staging_password` credentials.

2.  **Start the Services:**
    Navigate to the root directory of the project and execute the following command:

    ```bash
    docker-compose --env-file .env.local -f docker-compose.local.yml up --build
    ```
    *   `--env-file .env.local`: Loads environment variables from `.env.local`.
    *   `-f docker-compose.local.yml`: Specifies the Docker Compose configuration file for local development.
    *   `up`: Builds and starts all services defined in the YAML file.
    *   `--build`: Forces Docker Compose to rebuild images, ensuring changes are picked up.

3.  **Access the Application:**
    *   **Frontend:** `http://localhost:3000`
    *   **Backend API:** `http://localhost:8080`

4.  **Stop the Services:**
    Press `Ctrl+C` in the terminal where Docker Compose is running. Then, to remove containers and networks:

    ```bash
    docker-compose -f docker-compose.local.yml down
    ```

### Running Locally (Backend and Frontend Separately)

#### Backend

1.  **Navigate to the backend directory:**
    ```bash
    cd backend
    ```
2.  **Build the project:**
    ```bash
    mvn clean install
    ```
3.  **Run the application:**
    ```bash
    mvn spring-boot:run
    ```
    The backend API will be available at `http://localhost:8080`.

#### Frontend

1.  **Navigate to the frontend directory:**
    ```bash
    cd front-end
    ```
2.  **Install dependencies:**
    ```bash
    npm install
    # or yarn install
    ```
3.  **Start the development server:**
    ```bash
    npm run dev
    # or yarn dev
    ```
    The frontend application will be available at `http://localhost:3000`.

## Deployment to Kubernetes

This section outlines how to deploy the application to a Kubernetes cluster. Ensure you have `kubectl` configured to interact with your cluster.

1.  **Apply Backend Deployments:**
    ```bash
    kubectl apply -f k8s/backend/deployment.yaml
    kubectl apply -f k8s/backend/service.yaml
    kubectl apply -f k8s/backend/configmap.yaml
    # If using, apply HPA
    # kubectl apply -f k8s/backend/hpa.yaml
    # Remember to create Kubernetes secrets for database credentials and other sensitive information.
    # kubectl apply -f k8s/backend/secrets.yaml
    ```

2.  **Apply Frontend Deployments:**
    ```bash
    kubectl apply -f k8s/frontend/deployment.yaml
    kubectl apply -f k8s/frontend/service.yaml
    kubectl apply -f k8s/frontend/configmap.yaml
    # If using, apply HPA
    # kubectl apply -f k8s/frontend/hpa.yaml
    ```

3.  **Apply Base Configurations (Ingress, Namespace):**
    ```bash
    kubectl apply -f k8s/base/namespace.yaml
    kubectl apply -f k8s/base/ingress.yaml
    ```

    *Ensure your ingress controller is installed and configured in your cluster.*

After applying the configurations, you can check the status of your deployments and services using `kubectl get deployments`, `kubectl get services`, and `kubectl get pods`.
