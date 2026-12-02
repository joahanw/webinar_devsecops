// ============================================================================
// DevSecOps pipeline: customer-service
//
//  1. Build + automated test (unit, controller, integration) + coverage JaCoCo
//  2. SAST        -> SonarQube + Quality Gate
//  3. SCA         -> Snyk (dependency vulnerability)
//  4. Build image -> tag unik per build
//  5. Image scan  -> Trivy (CVE OS package + library di dalam image)
//  6. DAST        -> OWASP ZAP API scan terhadap container sementara
//  7. Push image  -> Docker Hub (hanya jika semua gate di atas lolos)
//  8. Deploy      -> Kubernetes (minikube) 2 replika, rolling update, auto-rollback
//  9. Smoke test  -> cek 2/2 pod Ready & endpoint health
// ============================================================================
pipeline {
    agent any

    tools {
        jdk 'jdk21'
        maven 'maven 3.9.5'
    }

    parameters {
        booleanParam(
            name: 'ENFORCE_SECURITY_GATES',
            defaultValue: true,
            description: 'true = pipeline GAGAL bila SAST/SCA/Trivy/DAST menemukan masalah. ' +
                         'false = hanya ditandai UNSTABLE (berguna untuk demo aplikasi yang sengaja vulnerable).'
        )
    }

    options {
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '20'))
        timeout(time: 60, unit: 'MINUTES')
    }

    environment {
        IMAGE_NAME   = 'johanwork/customer-service'
        IMAGE_TAG    = "${env.BUILD_NUMBER}"
        IMAGE        = "${IMAGE_NAME}:${IMAGE_TAG}"
        K8S_NS       = 'customer-service'
        TRIVY_IMAGE  = 'aquasec/trivy:latest'
        ZAP_IMAGE    = 'ghcr.io/zaproxy/zaproxy:stable'
        DAST_NET     = "dast-net-${env.BUILD_NUMBER}"
        DAST_APP     = "cs-dast-${env.BUILD_NUMBER}"
        DAST_ZAP     = "zap-${env.BUILD_NUMBER}"
        DAST_VOL     = "zap-wrk-${env.BUILD_NUMBER}"
    }

    stages {

        stage('Tool Versions') {
            steps {
                sh '''
                    java -version
                    mvn -version
                    docker version --format 'Docker {{.Server.Version}}'
                    kubectl version --client
                '''
            }
        }

        // ------------------------------------------------------------------
        // 1. AUTOMATED TESTING
        // ------------------------------------------------------------------
        stage('Build & Automated Test') {
            steps {
                // verify = compile + test + package + laporan JaCoCo
                sh 'mvn -B clean verify'
            }
            post {
                always {
                    junit testResults: 'target/surefire-reports/*.xml', allowEmptyResults: false
                    archiveArtifacts artifacts: 'target/site/jacoco/**', allowEmptyArchive: true
                }
            }
        }

        // ------------------------------------------------------------------
        // 2. SAST - SonarQube
        // ------------------------------------------------------------------
        stage('SAST - SonarQube') {
            steps {
                withSonarQubeEnv('sonar') {
                    script {
                        def scannerHome = tool 'sonar'
                        sh """
                            ${scannerHome}/bin/sonar-scanner \
                              -Dsonar.projectKey=customer-service \
                              -Dsonar.projectName=customer-service \
                              -Dsonar.projectVersion=${IMAGE_TAG} \
                              -Dsonar.sources=src/main/java \
                              -Dsonar.tests=src/test/java \
                              -Dsonar.java.binaries=target/classes \
                              -Dsonar.java.test.binaries=target/test-classes \
                              -Dsonar.java.libraries=\$HOME/.m2/repository/**/*.jar \
                              -Dsonar.junit.reportPaths=target/surefire-reports \
                              -Dsonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml
                        """
                    }
                }
            }
        }

        stage('SAST - Quality Gate') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    script {
                        def qg = waitForQualityGate abortPipeline: false
                        if (qg.status != 'OK') {
                            gateFailed("SonarQube Quality Gate: ${qg.status}")
                        }
                    }
                }
            }
        }

        // ------------------------------------------------------------------
        // 3. SCA - Snyk (dependency)
        // ------------------------------------------------------------------
        // stage('SCA - Snyk') {
        //     steps {
        //         script {
        //             try {
        //                 snykSecurity(
        //                     snykInstallation: 'snyk',
        //                     snykTokenId: 'snyk-token',
        //                     failOnIssues: true,
        //                     monitorProjectOnBuild: true
        //                 )
        //             } catch (err) {
        //                 gateFailed("Snyk menemukan vulnerable dependency: ${err.message}")
        //             }
        //         }
        //     }
        // }

        // ------------------------------------------------------------------
        // 4. BUILD IMAGE
        // ------------------------------------------------------------------
        stage('Build Docker Image') {
            steps {
                sh 'docker build --pull -t ${IMAGE} -t ${IMAGE_NAME}:latest .'
            }
        }

        // ------------------------------------------------------------------
        // 5. IMAGE VULNERABILITY SCAN - Trivy
        // ------------------------------------------------------------------
//         stage('Image Scan - Trivy') {
//             steps {
//                 script {
//                     def trivy = """docker run --rm \
//                         -v /var/run/docker.sock:/var/run/docker.sock \
//                         -v trivy-cache:/root/.cache/ \
//                         ${TRIVY_IMAGE} image --scanners vuln --ignore-unfixed --no-progress"""
//
//                     sh 'mkdir -p reports'
//                     // Laporan lengkap (semua severity) untuk diarsipkan
//                     sh "${trivy} --format table --exit-code 0 ${IMAGE} > reports/trivy-report.txt"
//                     sh "${trivy} --format json  --exit-code 0 ${IMAGE} > reports/trivy-report.json"
//
//                     // Gate: gagal bila ada CVE HIGH/CRITICAL yang sudah ada fix-nya
//                     def rc = sh(returnStatus: true,
//                                 script: "${trivy} --severity HIGH,CRITICAL --exit-code 1 ${IMAGE}")
//                     if (rc != 0) {
//                         gateFailed('Trivy menemukan vulnerability HIGH/CRITICAL pada image')
//                     }
//                 }
//             }
//             post {
//                 always {
//                     archiveArtifacts artifacts: 'reports/trivy-report.*', allowEmptyArchive: true
//                 }
//             }
//         }

        // ------------------------------------------------------------------
        // 6. DAST - OWASP ZAP (API scan berdasarkan OpenAPI /v3/api-docs)
        // ------------------------------------------------------------------
        stage('DAST - OWASP ZAP') {
            steps {
                script {
                    // Jalankan aplikasi sementara di network docker terisolasi
                    sh '''
                        docker network create ${DAST_NET}
                        docker run -d --name ${DAST_APP} --network ${DAST_NET} ${IMAGE}

                        echo "Menunggu aplikasi siap..."
                        for i in $(seq 1 30); do
                          if docker run --rm --network ${DAST_NET} curlimages/curl:latest \
                               -sf http://${DAST_APP}:8085/actuator/health/readiness >/dev/null 2>&1; then
                            echo "Aplikasi siap"; exit 0
                          fi
                          sleep 5
                        done
                        echo "Aplikasi tidak siap dalam 150 detik"; docker logs ${DAST_APP}; exit 1
                    '''

                    // Rules (.zap/rules.tsv) dikirim via stdin karena Jenkins berjalan di dalam
                    // container, sehingga bind-mount path workspace tidak bisa dipakai.
                    // Named volume dipakai untuk /zap/wrk; laporan diambil dengan docker cp.
                    // -u root: volume baru dimiliki root, ZAP perlu menulis laporan ke sana.
                    def rc = sh(returnStatus: true, script: '''
                        docker run -i --name ${DAST_ZAP} --network ${DAST_NET} -u root \
                          -v ${DAST_VOL}:/zap/wrk ${ZAP_IMAGE} \
                          sh -c 'cat > /zap/wrk/rules.tsv && zap-api-scan.py \
                              -t http://'"${DAST_APP}"':8085/v3/api-docs -f openapi \
                              -c rules.tsv \
                              -r zap-report.html -J zap-report.json -w zap-report.md' \
                          < .zap/rules.tsv
                    ''')

                    sh '''
                        mkdir -p reports/zap
                        docker cp ${DAST_ZAP}:/zap/wrk/. reports/zap/ || true
                    '''

                    // Exit code ZAP: 0=PASS, 1=ada FAIL, 2=hanya WARN, 3=error
                    if (rc == 1) {
                        gateFailed('OWASP ZAP menemukan vulnerability (rule FAIL)')
                    } else if (rc == 2) {
                        unstable('OWASP ZAP menemukan warning, cek reports/zap/zap-report.html')
                    } else if (rc != 0) {
                        error("OWASP ZAP error (exit code ${rc})")
                    }
                }
            }
            post {
                always {
                    archiveArtifacts artifacts: 'reports/zap/zap-report.*', allowEmptyArchive: true
                    sh '''
                        docker rm -f ${DAST_ZAP} ${DAST_APP} >/dev/null 2>&1 || true
                        docker volume rm ${DAST_VOL} >/dev/null 2>&1 || true
                        docker network rm ${DAST_NET} >/dev/null 2>&1 || true
                    '''
                }
            }
        }

        // ------------------------------------------------------------------
        // 7. PUSH IMAGE (hanya image yang sudah lolos semua scan)
        // ------------------------------------------------------------------
        stage('Push Image') {
            steps {
                withCredentials([usernamePassword(
                    credentialsId: 'dockerhub-credential',
                    usernameVariable: 'DOCKER_USER',
                    passwordVariable: 'DOCKER_PASS'
                )]) {
                    sh '''
                        echo "$DOCKER_PASS" | docker login -u "$DOCKER_USER" --password-stdin
                        docker push ${IMAGE}
                        docker push ${IMAGE_NAME}:latest
                        docker logout
                    '''
                }
            }
        }

        // ------------------------------------------------------------------
        // 8. DEPLOY KE KUBERNETES (2 replika)
        // ------------------------------------------------------------------
        stage('Deploy to Kubernetes') {
            steps {
                withCredentials([file(credentialsId: 'kubeconfig-minikube', variable: 'KUBECONFIG')]) {
                    sh '''
                        kubectl apply -f k8s/namespace.yaml
                        sed "s|IMAGE_PLACEHOLDER|${IMAGE}|g" k8s/deployment.yaml > deployment.rendered.yaml
                        kubectl apply -f deployment.rendered.yaml -f k8s/service.yaml -f k8s/pdb.yaml
                        kubectl annotate deployment/customer-service -n ${K8S_NS} --overwrite \
                          kubernetes.io/change-cause="Jenkins build #${BUILD_NUMBER} (${IMAGE})"

                        if ! kubectl rollout status deployment/customer-service -n ${K8S_NS} --timeout=300s; then
                          echo "Rollout gagal -> rollback ke versi sebelumnya"
                          kubectl describe pods -n ${K8S_NS} -l app=customer-service | tail -50
                          kubectl rollout undo deployment/customer-service -n ${K8S_NS} || true
                          exit 1
                        fi
                    '''
                }
            }
        }

        // ------------------------------------------------------------------
        // 9. SMOKE TEST DI KUBERNETES
        // ------------------------------------------------------------------
        stage('Smoke Test') {
            steps {
                withCredentials([file(credentialsId: 'kubeconfig-minikube', variable: 'KUBECONFIG')]) {
                    sh '''
                        READY=$(kubectl get deployment customer-service -n ${K8S_NS} -o jsonpath='{.status.readyReplicas}')
                        echo "Ready replicas: ${READY}/2"
                        [ "${READY}" = "2" ] || { echo "Jumlah replika Ready bukan 2"; exit 1; }

                        kubectl run smoke-${BUILD_NUMBER} -n ${K8S_NS} --rm -i --restart=Never \
                          --image=curlimages/curl:latest -- \
                          curl -sf http://customer-service:8085/actuator/health/readiness

                        kubectl get pods,svc -n ${K8S_NS} -o wide
                    '''
                }
            }
        }
    }

    post {
        always {
            sh 'docker image prune -f >/dev/null 2>&1 || true'
        }
        success {
            echo "Deploy ${IMAGE} ke namespace ${K8S_NS} berhasil."
        }
        failure {
            echo 'Pipeline gagal. Cek stage yang merah dan laporan di Build Artifacts.'
        }
    }
}

// Gagal keras bila gate di-enforce, selain itu tandai UNSTABLE dan lanjut.
def gateFailed(String message) {
    if (params.ENFORCE_SECURITY_GATES) {
        error(message)
    } else {
        unstable(message)
    }
}
