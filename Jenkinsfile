
pipeline {
    agent any

    tools {
        jdk 'JDK21'
        maven 'Maven3'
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
                    echo "Checking generated JAR"
                    ls -lh target/*.jar
                '''
            }
        }

        stage('Run Application Test') {
            steps {
                sh '''
                    echo "Testing standalone Java JAR"
                    printf '3\\n' | java -jar target/standalone-java-app-1.0.0.jar
                '''
            }
        }
    }

    post {
        success {
            echo 'Standalone Java CI Pipeline Successful!'
        }

        failure {
            echo 'Standalone Java CI Pipeline Failed!'
        }

        always {
            echo 'Pipeline execution completed.'
        }
    }
}

