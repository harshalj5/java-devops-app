
pipeline {
    agent any

    tools {
        maven 'Maven-3.9'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
                echo 'Source code checked out successfully'
            }
        }

        stage('Build') {
            steps {
                sh 'mvn -B clean package'
            }
        }

        stage('Verify Build') {
            steps {
                sh 'ls -lh target/*.jar'
            }
        }

        stage('Archive Artifacts') {
            steps {
                archiveArtifacts artifacts: 'target/*.jar',
                                 fingerprint: true
            }
        }

        stage('Docker Build') {
            steps {
                sh "sudo docker build -t haryj05/java-devops-app:${BUILD_NUMBER} ."
            }
        }

        stage('Verify Docker Image') {
            steps {
                sh "sudo docker image inspect haryj05/java-devops-app:${BUILD_NUMBER}"
            }
        }
    }

    post {
        success {
            echo 'Java build and Docker image creation completed successfully!'
        }

        failure {
            echo 'Pipeline failed. Check the console output.'
        }
    }
}
