pipeline {
    agent any

    tools {
        jdk 'JDK 21'
        maven 'Maven'
    }

    stages {

        stage('Checkout') {
            steps {
                echo 'Source code checked out'
            }
        }

        stage('Build and Test') {
            steps {
                bat 'mvn clean verify'
            }
        }

        stage('SonarQube Analysis') {
            steps {
                withCredentials([
                    string(
                        credentialsId: 'sonar-token',
                        variable: 'SONAR_TOKEN'
                    )
                ]) {
                    bat '''
                    mvn sonar:sonar ^
                    -Dsonar.projectKey=library-management-system ^
                    -Dsonar.host.url=http://localhost:9000 ^
                    -Dsonar.token=%SONAR_TOKEN%
                    '''
                }
            }
        }

        stage('Quality Gate') {
            steps {
                script {
                    def report = readFile(
                        'target/sonar/report-task.txt'
                    )

                    def taskUrl = report
                        .readLines()
                        .find { it.startsWith('ceTaskUrl=') }
                        .substring('ceTaskUrl='.length())

                    timeout(time: 5, unit: 'MINUTES') {
                        waitUntil {
                            def response = bat(
                                script: """
                                curl -s -u %SONAR_TOKEN%: "${taskUrl}"
                                """,
                                returnStdout: true
                            ).trim()

                            return response.contains('"status":"SUCCESS"')
                        }
                    }

                    def qualityGate = bat(
                        script: """
                        curl -s -u %SONAR_TOKEN%: "http://localhost:9000/api/qualitygates/project_status?projectKey=library-management-system"
                        """,
                        returnStdout: true
                    ).trim()

                    if (qualityGate.contains('"status":"ERROR"')) {
                        error 'SonarQube Quality Gate FAILED'
                    }

                    echo 'SonarQube Quality Gate PASSED'
                }
            }
        }
    }
}
