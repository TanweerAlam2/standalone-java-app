
pipeline {
    agent any

    tools {
        jdk 'JDK21'
        maven 'Maven3'
    }

    environment {
        DOCKER_IMAGE = 'tanweerkhan/standalone-java-app'
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Java Verification') {
            steps {
                sh '''
                    echo "Checking Java version"
                    java -version

                    echo "Checking Java compiler"
                    javac -version

                    echo "Checking Maven"
                    mvn -version
                '''
            }
        }

        stage('Build and Test') {
            steps {
                sh '''
                    set -e
                    echo "Building Standalone Java Application"
                    mvn clean verify
                '''
            }
        }

        stage('SonarQube Code Quality') {
            steps {
                withSonarQubeEnv('SonarQube') {
                    sh '''
                        echo "Starting SonarQube Code Analysis"

                        mvn org.sonarsource.scanner.maven:sonar-maven-plugin:5.5.0.6356:sonar \
                            -Dsonar.projectKey=standalone-java-app \
                            -Dsonar.projectName=standalone-java-app

                        echo "SonarQube Analysis Completed"
                    '''
                }
            }
        }

        stage('Package Application') {
            steps {
                sh '''
                    set -e
                    echo "Checking generated JAR"
                    ls -lh target/*.jar
                '''
            }
        }

        stage('Docker Build') {
            steps {
                sh '''
                    set -e

                    echo "Building Docker Image"

                    docker build \
                        -t ${DOCKER_IMAGE}:${BUILD_NUMBER} \
                        -t ${DOCKER_IMAGE}:latest .

                    echo "Checking Docker Images"
                    docker images
                '''
            }
        }

        stage('Trivy Security Scan') {
            steps {
                sh '''
                    set -e

                    echo "Starting Trivy Security Scan"

                    trivy image \
                        --severity HIGH,CRITICAL \
                        --format table \
                        --output trivy-report.txt \
                        ${DOCKER_IMAGE}:${BUILD_NUMBER}

                    echo "Trivy Scan Report"
                    cat trivy-report.txt

                    echo "Trivy Security Scan Completed"
                '''

                archiveArtifacts artifacts: 'trivy-report.txt',
                                 fingerprint: true
            }
        }

        stage('Run Application Test') {
            steps {
                sh '''
                    set -e

                    echo "Testing standalone Java JAR"

                    printf '3\\n' | java -jar target/standalone-java-app-1.0.0.jar
                '''
            }
        }

        stage('Docker Hub Push') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-credentials',
                        usernameVariable: 'DOCKER_USER',
                        passwordVariable: 'DOCKER_PASS'
                    )
                ]) {
                    sh '''
                        set -e
                        set +x

                        trap 'docker logout >/dev/null 2>&1 || true' EXIT

                        echo "Logging into Docker Hub"

                        echo "$DOCKER_PASS" | docker login \
                            -u "$DOCKER_USER" \
                            --password-stdin

                        echo "Pushing Docker Image"

                        docker push ${DOCKER_IMAGE}:${BUILD_NUMBER}

                        docker push ${DOCKER_IMAGE}:latest

                        echo "Docker Hub Push Completed"
                    '''
                }
            }
        }

        stage('Deploy to Kubernetes') {
            steps {
                sh '''
                    set -e

                    echo "Checking Kubernetes connection"
                    kubectl get nodes

                    echo "Deleting previous Kubernetes Job"
                    kubectl delete job employee-app-job \
                        --ignore-not-found=true \
                        --wait=true

                    echo "Creating Kubernetes Job"

                    kubectl create job employee-app-job \
                        --image=${DOCKER_IMAGE}:${BUILD_NUMBER} \
                        -- /bin/sh -c 'printf "3\\n" | java -jar /app/app.jar'

                    echo "Waiting for Kubernetes Job completion"

                    if ! kubectl wait \
                        --for=condition=complete \
                        job/employee-app-job \
                        --timeout=120s; then

                        echo "Job failed or timed out"
                        kubectl describe job employee-app-job
                        kubectl get pods -l job-name=employee-app-job
                        kubectl logs job/employee-app-job || true
                        exit 1
                    fi

                    echo "Kubernetes Job Status"
                    kubectl get jobs

                    echo "Kubernetes Pod Status"
                    kubectl get pods -l job-name=employee-app-job

                    echo "Application Logs"
                    kubectl logs job/employee-app-job

                    echo "Kubernetes Job Completed Successfully"
                '''
            }
        }
    }

    post {
        success {
            echo 'Standalone Java CI/CD Pipeline Successful!'
        }

        failure {
            echo 'Standalone Java CI/CD Pipeline Failed!'
        }

        always {
            echo 'Pipeline execution completed.'
        }
    }
}

