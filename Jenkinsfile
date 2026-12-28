
pipeline {
    agent any

    tools {
        jdk 'JDK21'
        maven 'Maven3'
    }

    environment {
        DOCKER_IMAGE = 'tanweerkhan/standalone-java-app'
        SONAR_PROJECT = 'standalone-java-app'
        K8S_DEPLOYMENT = 'employee-management'
        K8S_CONTAINER = 'employee-management'
        K8S_SERVICE = 'employee-management-service'
        K8S_NAMESPACE = 'default'
    }

    stages {

        stage('01 - Git Checkout') {
            steps {
                echo 'Checking out source code from GitHub'
                checkout scm
                sh 'git log -1 --oneline'
            }
        }

        stage('02 - Java and Maven Verification') {
            steps {
                sh '''
                    echo "Java Version"
                    java -version

                    echo "Maven Version"
                    mvn -version
                '''
            }
        }

        stage('03 - Maven Build and Test') {
            steps {
                sh 'mvn -B clean verify'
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

        stage('04 - SonarQube Analysis') {
            steps {
                withSonarQubeEnv('SonarQube') {
                    sh '''
                        mvn -B \
                          org.sonarsource.scanner.maven:sonar-maven-plugin:5.2.0.4988:sonar \
                          -Dsonar.projectKey=${SONAR_PROJECT} \
                          -Dsonar.projectName=${SONAR_PROJECT}
                    '''
                }
            }
        }

        stage('05 - Quality Gate') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    script {
                        def qualityGate = waitForQualityGate(
                            abortPipeline: true
                        )

                        echo "Quality Gate: ${qualityGate.status}"
                    }
                }
            }
        }

        stage('06 - Verify Application JAR') {
            steps {
                sh '''
                    echo "Checking generated JAR"
                    ls -lh target/*.jar

                    test -n "$(find target -maxdepth 1 \
                        -name '*.jar' -type f)"
                '''
            }
        }

        stage('07 - Docker Build') {
            steps {
                sh '''
                    docker build \
                      -t ${DOCKER_IMAGE}:${BUILD_NUMBER} \
                      -t ${DOCKER_IMAGE}:latest .
                '''
            }
        }

        stage('08 - Docker Image Verification') {
            steps {
                sh '''
                    docker image inspect ${DOCKER_IMAGE}:${BUILD_NUMBER}
                    docker images ${DOCKER_IMAGE}
                '''
            }
        }

        stage('09 - Trivy Security Scan') {
            steps {
                sh '''
                    echo "Scanning Docker image"

                    trivy image \
                      --severity HIGH,CRITICAL \
                      --format table \
                      --output trivy-report.txt \
                      ${DOCKER_IMAGE}:${BUILD_NUMBER}

                    cat trivy-report.txt

                    echo "Blocking deployment for CRITICAL vulnerabilities"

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

        stage('11 - Kubernetes Deployment') {
            steps {
                withCredentials([
                    file(
                        credentialsId: 'kubeconfig',
                        variable: 'KUBECONFIG'
                    )
                ]) {
                    sh '''
                        echo "Checking Kubernetes connection"

                        kubectl get nodes

                        echo "Applying Kubernetes manifests"

                        kubectl apply -f k8s/deployment.yaml
                        kubectl apply -f k8s/service.yaml

                        echo "Updating application image"

                        kubectl set image \
                          deployment/${K8S_DEPLOYMENT} \
                          ${K8S_CONTAINER}=${DOCKER_IMAGE}:${BUILD_NUMBER} \
                          -n ${K8S_NAMESPACE}

                        echo "Waiting for rollout"

                        kubectl rollout status \
                          deployment/${K8S_DEPLOYMENT} \
                          -n ${K8S_NAMESPACE} \
                          --timeout=180s

                        echo "Checking Kubernetes resources"

                        kubectl get deployments -n ${K8S_NAMESPACE}
                        kubectl get pods -o wide -n ${K8S_NAMESPACE}
                        kubectl get svc -n ${K8S_NAMESPACE}
                        kubectl get endpoints ${K8S_SERVICE} \
                          -n ${K8S_NAMESPACE}
                    '''
                }
            }
        }
    }

    post {
        success {
            echo """
            =====================================
                 PIPELINE SUCCESS
            =====================================
              Application: standalone-java-app
              Image:       ${DOCKER_IMAGE}:${BUILD_NUMBER}
              Namespace:   ${K8S_NAMESPACE}
              Deployment:  ${K8S_DEPLOYMENT}
              NodePort:    30080
            =====================================
            """
        }

        failure {
            echo """
            =====================================
                 PIPELINE FAILED
            =====================================
              Check Jenkins Console Output.
              Identify the failed stage.
            =====================================
            """
        }

        always {
            echo 'CI/CD Pipeline Execution Completed'
        }
    }
}

