pipeline {
    agent any

    tools {
        jdk 'jdk21'
        maven 'maven 3.9.5'
    }

    stages {

        stage('check java'){
            steps{
                sh '''
                    java -version
                    which java
                '''
            }
        }

         stage('check maven'){
            steps{
                sh '''
                    mvn -version
                    which mvn
                '''
            }
        }

        stage('Build the package') {
            steps {
                sh 'mvn clean package'
            }
        }

        stage('Sonar Quality Check') {
            steps {
                withSonarQubeEnv('sonar') {
                    script {
                        def scannerHome = tool 'sonar'
                        sh """
                            ${scannerHome}/bin/sonar-scanner \
                            -Dsonar.projectName=customer-service \
                            -Dsonar.projectKey=customer-service \
                            -Dsonar.java.binaries=.
                        """
                    }
                }
            }
        }

        stage('Quality Gate') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {  // ← Maksimal tunggu 5 menit
                    waitForQualityGate abortPipeline: true  // ← Batalkan pipeline jika FAILED
                }
            }
        }

        stage('SCA Analysis using Snyk') {
         steps {
               snykSecurity(
                   snykInstallation: 'snyk',
                   snykTokenId: 'snyk-token',
                   failOnIssues: true,
                   monitorProjectOnBuild: true
               )
           }
        }

        stage('Build Docker') {
            steps {
                sh "docker build -t johanwork/customer-service:latest ."
            }
        }

        stage('Push Docker to Repository') {
            steps {
                withCredentials([usernamePassword(
                    credentialsId: 'dockerhub-credential',
                    usernameVariable: 'DOCKER_USER',
                    passwordVariable: 'DOCKER_PASS'
                )]) {
                    sh """
                        echo "\$DOCKER_PASS" | docker login -u "\$DOCKER_USER" --password-stdin
                        docker push johanwork/customer-service:latest
                        docker logout
                    """
                }
            }
        }

        stage('Run Application') {
            steps {
                sh """
                    docker rm -f customer-service || true

                    docker run -d \
                        --name customer-service \
                        -p 8085:8085 \
                        johanwork/customer-service:latest

                    sleep 10
                """
            }
        }

//         stage('DAST - OWASP ZAP Scan') {
//             steps {
//                 sh """
//                     docker exec owasp-zap zap-baseline.py \
//                         -t http://localhost:8082 \
//                         -r /zap/wrk/zap-report.html \
//                         -I
//                 """
//             }
//         }

    }
}