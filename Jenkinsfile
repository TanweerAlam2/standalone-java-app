pipeline {

    agent any

    tools {
        jdk 'JDK21'
        maven 'Maven3'
    }

    environment {

        APP_NAME = 'employee-management'

        DOCKER_IMAGE = 'tanweerkhan/standalone-java-app'

        SONAR_PROJECT = 'standalone-java-app'

        KUBECONFIG = '/var/lib/jenkins/.kube/config'

    }

    stages {

        // 1. GitHub Checkout
        stage('01 - Git Checkout') {

            steps {

                echo 'Checking out source code from GitHub'

                checkout scm

                sh '''
                    git log -1 --oneline
                '''

            }
        }

        // 2. Java and Maven Verification
        stage('02 - Java Verification') {

            steps {

                sh '''
                    echo "Java Version"
                    java -version

                    echo "Maven Version"
                    mvn -version
                '''

            }
        }

        // 3. Maven Build
        stage('03 - Maven Build and Test') {

            steps {

                sh '''
                    mvn -B clean verify
                '''

            }

            post {

                always {

                    junit(
                        testResults: '**/target/surefire-reports/*.xml',
                        allowEmptyResults: true
                    )

                }

            }
        }

        // 4. SonarQube Code Analysis
        stage('04 - SonarQube Analysis') {

            steps {

                withSonarQubeEnv('SonarQube') {

                    sh '''
                        mvn -B sonar:sonar \
                        -Dsonar.projectKey=${SONAR_PROJECT} \
                        -Dsonar.projectName=${SONAR_PROJECT}
                    '''

                }

            }
        }

        // 5. SonarQube Quality Gate
        stage('05 - Quality Gate') {

            steps {

                timeout(time: 5, unit: 'MINUTES') {

                    script {

                        def qg = waitForQualityGate(
                            abortPipeline: true
                        )

                        echo "Quality Gate Status: ${qg.status}"

                    }

                }

            }
        }

        // 6. Verify JAR
        stage('06 - Verify JAR') {

            steps {

                sh '''
                    echo "Checking Spring Boot JAR"

                    ls -lh target/*.jar

                    test -n "$(find target -maxdepth 1 -name '*.jar' -type f)"
                '''

            }
        }

        // 7. Docker Build
        stage('07 - Docker Build') {

            steps {

                sh '''
                    docker build \
                    -t ${DOCKER_IMAGE}:${BUILD_NUMBER} \
                    -t ${DOCKER_IMAGE}:latest .
                '''

            }
        }

        // 8. Docker Image Verification
        stage('08 - Docker Image Verification') {

            steps {

                sh '''
                    docker image inspect \
                    ${DOCKER_IMAGE}:${BUILD_NUMBER}

                    docker images ${DOCKER_IMAGE}
                '''

            }
        }

        // 9. Trivy Security Scan
        stage('09 - Trivy Security Scan') {

            steps {

                sh '''
                    echo "Scanning image for HIGH and CRITICAL vulnerabilities"

                    trivy image \
                    --severity HIGH,CRITICAL \
                    --format table \
                    --output trivy-report.txt \
                    ${DOCKER_IMAGE}:${BUILD_NUMBER}

                    cat trivy-report.txt

                    echo "Blocking deployment if CRITICAL vulnerabilities exist"

                    trivy image \
                    --exit-code 1 \
                    --severity CRITICAL \
                    ${DOCKER_IMAGE}:${BUILD_NUMBER}
                '''

            }

            post {

                always {

                    archiveArtifacts(
                        artifacts: 'trivy-report.txt',
                        allowEmptyArchive: true
                    )

                }

            }
        }

        // 10. Docker Hub Push
        stage('10 - Docker Hub Push') {

            steps {

                withCredentials([

                    usernamePassword(
                        credentialsId: 'dockerhub-credentials',
                        usernameVariable: 'DOCKER_USERNAME',
                        passwordVariable: 'DOCKER_PASSWORD'
                    )

                ]) {

                    sh '''
                        set +x

                        echo "$DOCKER_PASSWORD" | docker login \
                        --username "$DOCKER_USERNAME" \
                        --password-stdin

                        docker push ${DOCKER_IMAGE}:${BUILD_NUMBER}

                        docker push ${DOCKER_IMAGE}:latest

                        docker logout
                    '''

                }

            }
        }

        // 11. Kubernetes Deployment
        stage('11 - Kubernetes Deployment') {

            steps {

                sh '''
                    echo "Checking Kubernetes configuration"

                    test -f "$KUBECONFIG"

                    kubectl get nodes

                    echo "Applying Deployment manifest"

                    kubectl apply -f k8s/deployment.yaml

                    echo "Applying Service manifest"

                    kubectl apply -f k8s/service.yaml

                    echo "Updating Kubernetes image"

                    kubectl set image \
                    deployment/employee-management \
                    employee-management=${DOCKER_IMAGE}:${BUILD_NUMBER}

                    echo "Waiting for rollout"

                    kubectl rollout status \
                    deployment/employee-management \
                    --timeout=180s

                    echo "Checking deployment"

                    kubectl get deployments

                    echo "Checking pods"

                    kubectl get pods -o wide

                    echo "Checking services"

                    kubectl get svc

                    echo "Checking service endpoints"

                    kubectl get endpoints employee-management-service
                '''

            }
        }

    }

    post {

        success {

            echo '''
            =====================================
                 PIPELINE SUCCESS
            =====================================
              Application: Employee Management
              Build:       ${BUILD_NUMBER}
              Replicas:    2
              App Port:    8080
              NodePort:    30080
            =====================================
            '''

        }

        failure {

            echo '''
            =====================================
                 PIPELINE FAILED
            =====================================
              Check Jenkins Console Output.
              Identify the failed stage.
            =====================================
            '''

        }

        always {

            echo 'CI/CD Pipeline Execution Completed'

        }

    }

}
