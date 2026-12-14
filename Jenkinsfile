pipeline {
    agent any

    tools {
        jdk 'JDK21'
        maven 'Maven39'
    }

    stages {
        stage('Checkout') {
            steps {
                echo 'Source checked out from GitHub by Pipeline SCM.'
                bat 'git --version'
            }
        }

        stage('Validate') {
            steps {
                bat 'mvn -B validate'
            }
        }

        stage('Build and Unit Tests') {
            steps {
                bat 'mvn -B clean verify'
            }
            post {
                always {
                    junit allowEmptyResults: true,
                          testResults: '**/target/surefire-reports/*.xml'
                }
            }
        }

        stage('Verify Coverage Report') {
            steps {
                bat 'if not exist target\\site\\jacoco\\jacoco.xml exit /b 1'
            }
        }

        stage('SonarQube Analysis') {
            steps {
                withSonarQubeEnv('SonarQube-Local') {
                    bat 'mvn -B sonar:sonar'
                }
            }
        }

        stage('Quality Gate') {
            steps {
                timeout(time: 10, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true, webhookSecretId: ''
                }
            }
        }
    }

    post {
        success {
            echo 'Build, tests, scan and Quality Gate passed.'
        }
        failure {
            echo 'Pipeline failed. Inspect the stage log and SonarQube.'
        }
        always {
            echo 'CI execution finished.'
        }
    }
}
