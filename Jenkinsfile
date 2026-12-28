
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
                withCredentials([
                    file(
                        credentialsId: 'minikube-kubeconfig',
                        variable: 'KUBECONFIG'
                    )
                ]) {
                    sh '''
                        set -e

                        echo "Checking Kubernetes Cluster"
                        kubectl get nodes

                        echo "Applying Kubernetes Deployment"

                        sed "s|IMAGE_PLACEHOLDER|${DOCKER_IMAGE}:${BUILD_NUMBER}|g" \
                            k8s/deployment.yaml | kubectl apply -f -

                        echo "Applying Kubernetes Service"

                        kubectl apply -f k8s/service.yaml

                        echo "Waiting for Deployment Rollout"

                        kubectl rollout status \
                            deployment/employee-app \
                            --timeout=180s

                        echo "Checking Kubernetes Deployment"
                        kubectl get deployments

                        echo "Checking Application Pods"
                        kubectl get pods -l app=employee-app

                        echo "Checking Kubernetes Service"
                        kubectl get services employee-app-service

                        echo "Checking Service Endpoints"
                        kubectl get endpoints employee-app-service

                        echo "Kubernetes Deployment Completed"
                    '''
                }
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

