
pipeline {
    agent any

    tools {
        jdk 'JDK21'
        maven 'Maven3'
    }

    environment {
        DOCKER_IMAGE = 'tanweerkhan/standalone-java-app'
        IMAGE_TAG = "${BUILD_NUMBER}"
        KUBECONFIG = '/var/lib/jenkins/.kube/config'
    }

    stages {

        // 1. Checkout
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        // 2. Java Verification
        stage('Java Verification') {
            steps {
                sh '''
                    java -version
                    javac -version
                    mvn -version
                '''
            }
        }

        // 3. Build and Test
        stage('Build and Test') {
            steps {
                sh '''
                    set -e
                    mvn clean verify
                '''
            }
        }

        // 4. SonarQube Analysis
        stage('SonarQube Code Quality') {
            steps {
                withSonarQubeEnv('SonarQube') {
                    sh '''
                        mvn org.sonarsource.scanner.maven:sonar-maven-plugin:5.5.0.6356:sonar \
                            -Dsonar.projectKey=standalone-java-app \
                            -Dsonar.projectName=standalone-java-app
                    '''
                }
            }
        }

        // 5. SonarQube Quality Gate
        stage('SonarQube Quality Gate') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    script {
                        def qualityGate = waitForQualityGate(
                            abortPipeline: true
                        )

                        echo "Quality Gate Status: ${qualityGate.status}"
                    }
                }
            }
        }

        // 6. Docker Build
        stage('Docker Build') {
            steps {
                sh '''
                    docker build \
                        -t ${DOCKER_IMAGE}:${IMAGE_TAG} \
                        -t ${DOCKER_IMAGE}:latest .

                    docker images
                '''
            }
        }

        // 7. Trivy Security Scan
        stage('Trivy Security Scan') {
            steps {
                sh '''
                    echo "Starting Trivy Security Scan"

                    trivy image \
                        --severity HIGH,CRITICAL \
                        --exit-code 1 \
                        ${DOCKER_IMAGE}:${IMAGE_TAG}

                    echo "Trivy Security Scan Successful"
                '''
            }
        }

        // 8. Docker Hub Push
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
                        echo "$DOCKER_PASS" | docker login \
                            -u "$DOCKER_USER" --password-stdin

                        docker push ${DOCKER_IMAGE}:${IMAGE_TAG}
                        docker push ${DOCKER_IMAGE}:latest

                        docker logout
                    '''
                }
            }
        }

        // 9. Kubernetes Deployment
        stage('Kubernetes Deployment') {
            steps {
                sh '''
                    set -e

                    echo "Checking Kubernetes connection"
                    kubectl get nodes

                    echo "Creating Kubernetes Job"

                    JOB_NAME="employee-system-${BUILD_NUMBER}"

                    kubectl delete job "$JOB_NAME" \
                        --ignore-not-found=true

                    kubectl create job "$JOB_NAME" \
                        --image="${DOCKER_IMAGE}:${IMAGE_TAG}" \
                        -- /bin/sh -c \
                        "printf '3\\\\n' | java -jar /app/app.jar"

                    echo "Waiting for Kubernetes Job"

                    kubectl wait \
                        --for=condition=complete \
                        --timeout=120s \
                        job/"$JOB_NAME"

                    echo "Kubernetes Job Logs"
                    kubectl logs job/"$JOB_NAME"

                    echo "Kubernetes Deployment Completed"

                    kubectl get jobs
                    kubectl get pods
                '''
            }
        }
    }

    post {
        success {
            echo '''
            =====================================
            JAVA CI/CD PIPELINE SUCCESSFUL
            =====================================
            Build
            SonarQube
            Quality Gate
            Docker
            Trivy
            Docker Hub
            Kubernetes
            =====================================
            '''
        }

        failure {
            echo 'JAVA CI/CD PIPELINE FAILED!'
        }

        always {
            echo 'Pipeline execution completed.'
        }
    }
}

