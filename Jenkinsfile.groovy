pipeline {
    agent any

    stages {
        // Stage 1: Build
        stage('Build') {
            steps {
                script {
                    echo 'Building the code...'
                    sh 'mvn clean package' 
                }
            }
        }

        // Stage 2: Unit and Integration Tests
        stage('Unit and Integration Tests') {
            steps {
                script {
                    echo 'Running unit and integration tests...'
                    sh 'mvn test' // Run unit tests
                    sh 'mvn verify' // Run integration tests
                }
            }
            post {
                success {
                    emailext (
                        subject: 'Unit and Integration Tests - SUCCESS',
                        body: 'Unit and Integration Tests completed successfully. Logs are attached.',
                        to: 'rajpoot00113@gmail.com.com',
                        attachmentsPattern: '**/target/surefire-reports/*.txt'
                    )
                }
                failure {
                    emailext (
                        subject: 'Unit and Integration Tests - FAILURE',
                        body: 'Unit and Integration Tests failed. Logs are attached.',
                        to: 'rajpoot00113@gmail.com',
                        attachmentsPattern: '**/target/surefire-reports/*.txt'
                    )
                }
            }
        }

        // Stage 3: Code Analysis
        stage('Code Analysis') {
            steps {
                script {
                    echo 'Running code analysis...'
                    sh 'mvn sonar:sonar' // Using SonarQube for code analysis
                }
            }
        }

        // Stage 4: Security Scan
        stage('Security Scan') {
            steps {
                script {
                    echo 'Running security scan...'
                    sh 'mvn org.owasp:dependency-check-maven:check' // Using OWASP Dependency-Check
                }
            }
            post {
                success {
                    emailext (
                        subject: 'Security Scan - SUCCESS',
                        body: 'Security Scan completed successfully. Logs are attached.',
                        to: 'rajpoot00113@gmail.com.com',
                        attachmentsPattern: '**/target/dependency-check-report.html'
                    )
                }
                failure {
                    emailext (
                        subject: 'Security Scan - FAILURE',
                        body: 'Security Scan failed. Logs are attached.',
                        to: 'rajpoot00113@gmail.com.com',
                        attachmentsPattern: '**/target/dependency-check-report.html'
                    )
                }
            }
        }

        // Stage 5: Deploy to Staging
        stage('Deploy to Staging') {
            steps {
                script {
                    echo 'Deploying to staging...'
                    sh 'scp target/your-app.war user@staging-server:/path/to/deploy' // Deploy to staging server
                }
            }
        }

        // Stage 6: Integration Tests on Staging
        stage('Integration Tests on Staging') {
            steps {
                script {
                    echo 'Running integration tests on staging...'
                    sh 'mvn verify -Pstaging' // Run integration tests on staging
                }
            }
        }

        // Stage 7: Deploy to Production
        stage('Deploy to Production') {
            steps {
                script {
                    echo 'Deploying to production...'
                    sh 'scp target/your-app.war user@production-server:/path/to/deploy' // Deploy to production server
                }
            }
        }
    }
}