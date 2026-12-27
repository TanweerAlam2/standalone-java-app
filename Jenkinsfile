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

                    for svc in auth-service product-service inventory-service order-service
                    do
                        echo "Building $svc"
                        mvn -f "$svc/pom.xml" clean verify
                    done
                '''
            }
        }
    }
}
