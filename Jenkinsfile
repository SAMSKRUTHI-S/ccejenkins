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

                        // Read SonarScanner task information
                        def report = readFile(
                            'target/sonar/report-task.txt'
                        )

                        def taskUrl = report.readLines()
                            .find { it.startsWith('ceTaskUrl=') }
                            ?.substring('ceTaskUrl='.length())

                        if (!taskUrl) {
                            error 'SonarQube CE task URL not found'
                        }

                        // PowerShell script to parse Compute Engine JSON
                        writeFile file: 'parse-ce-task.ps1', text: '''
$task = (Get-Content -Raw -Path 'ce-task.json' | ConvertFrom-Json).task

if ($null -eq $task) {
    throw "Compute Engine task information not found"
}

$task.status | Set-Content -NoNewline -Path 'ce-status.txt'

if ($task.analysisId) {
    $task.analysisId | Set-Content -NoNewline -Path 'analysis-id.txt'
}
'''

                        // PowerShell script to parse Quality Gate JSON
                        writeFile file: 'parse-quality-gate.ps1', text: '''
$gateStatus = (Get-Content -Raw -Path 'quality-gate.json' | ConvertFrom-Json).projectStatus.status

if (-not $gateStatus) {
    throw "Quality Gate status not found"
}

$gateStatus | Set-Content -NoNewline -Path 'gate-status.txt'
'''

                        def analysisId = null

                        // Poll SonarQube until analysis is complete
                        for (int i = 0; i < 60; i++) {

                            bat """
                            curl.exe -sS --fail -u "%SONAR_TOKEN%:" "${taskUrl}" -o ce-task.json
                            powershell.exe -NoProfile -ExecutionPolicy Bypass -File parse-ce-task.ps1
                            """

                            def status = readFile('ce-status.txt').trim()

                            echo "SonarQube analysis status: ${status}"

                            if (status == 'SUCCESS') {
                                analysisId = readFile('analysis-id.txt').trim()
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

                        if (!analysisId) {
                            error 'SonarQube analysis ID not found'
                        }

                        // Fetch Quality Gate result
                        bat """
                        curl.exe -sS --fail -u "%SONAR_TOKEN%:" "${SONAR_HOST_URL}/api/qualitygates/project_status?analysisId=${analysisId}" -o quality-gate.json

                        powershell.exe -NoProfile -ExecutionPolicy Bypass -File parse-quality-gate.ps1
                        """

                        def gateStatus = readFile('gate-status.txt').trim()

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
