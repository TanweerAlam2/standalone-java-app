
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
                        --timeout 30m \
                        --db-repository mirror.gcr.io/aquasec/trivy-db:2 \
                        --db-repository ghcr.io/aquasecurity/trivy-db:2 \
                        --java-db-repository mirror.gcr.io/aquasec/trivy-java-db:1 \
                        --java-db-repository ghcr.io/aquasecurity/trivy-java-db:1 \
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

