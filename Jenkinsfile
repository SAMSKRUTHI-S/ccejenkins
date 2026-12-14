pipeline {
    agent any

    tools {
        jdk 'JDK 25'
        maven 'Maven-3.10'
    }

    environment {
        SONAR_HOST_URL = 'http://localhost:9000'
    }

    stages {

        stage('Checkout') {
            steps {
                echo 'Source code checked out from GitHub'
            }
        }

        stage('Build and Test') {
            steps {
                bat 'mvn clean verify'
            }
            post {
                always {
                    junit allowEmptyResults: true,
                          testResults: 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('SonarQube Analysis') {
            steps {
                withCredentials([
                    string(credentialsId: 'sonar-token',
                           variable: 'SONAR_TOKEN')
                ]) {
                    bat '''
                    mvn org.sonarsource.scanner.maven:sonar-maven-plugin:5.0.0.4389:sonar ^
                    -Dsonar.projectKey=library-management-system ^
                    -Dsonar.host.url=%SONAR_HOST_URL% ^
                    -Dsonar.token=%SONAR_TOKEN%
                    '''
                }
            }
        }

        stage('Quality Gate - Poll SonarQube') {
            steps {
                script {
                    withCredentials([
                        string(credentialsId: 'sonar-token',
                               variable: 'SONAR_TOKEN')
                    ]) {
                        def report = readFile(
                            '.scannerwork/report-task.txt'
                        )

                        def taskUrl = report.readLines()
                            .find { it.startsWith('ceTaskUrl=') }
                            ?.substring('ceTaskUrl='.length())

                        if (!taskUrl) {
                            error 'SonarQube CE task URL not found'
                        }

                        def taskId = taskUrl.split('id=')[-1]
                        def task

                        for (int i = 0; i < 60; i++) {
                            bat """
                            curl.exe -sS --fail -u "%SONAR_TOKEN%:" "${taskUrl}" -o ce-task.json
                            """

                            task = new groovy.json.JsonSlurperClassic()
                                .parseText(readFile('ce-task.json'))

                            def status = task.task.status

                            echo "SonarQube analysis status: ${status}"

                            if (status == 'SUCCESS') {
                                break
                            }

                            if (status in ['FAILED', 'CANCELED']) {
                                error "SonarQube analysis ${status}"
                            }

                            if (i == 59) {
                                error 'Timed out waiting for SonarQube analysis'
                            }

                            sleep time: 10, unit: 'SECONDS'
                        }

                        def analysisId = task.task.analysisId

                        if (!analysisId) {
                            error 'SonarQube analysis ID not found'
                        }

                        bat """
                        curl.exe -sS --fail -u "%SONAR_TOKEN%:" "${SONAR_HOST_URL}/api/qualitygates/project_status?analysisId=${analysisId}" -o quality-gate.json
                        """

                        def gate = new groovy.json.JsonSlurperClassic()
                            .parseText(readFile('quality-gate.json'))

                        def gateStatus = gate.projectStatus.status

                        echo "Quality Gate result: ${gateStatus}"

                        if (gateStatus != 'OK') {
                            error "Quality Gate failed: ${gateStatus}"
                        }

                        echo 'Quality Gate PASSED!'
                    }
                }
            }
        }
    }

    post {
        success {
            echo 'PIPELINE SUCCESSFUL - All checks passed!'
        }

        failure {
            echo 'PIPELINE FAILED - Check the stage logs.'
        }

        always {
            echo 'Pipeline execution completed.'
        }
    }
}
