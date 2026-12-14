
pipeline {
    agent any

    tools {
        maven 'Maven-3.9'
    }

    environment {
        DOCKER_IMAGE = 'haryj05/java-devops-app'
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

        stage('Automated Tests') {
            steps {
                junit 'target/surefire-reports/*.xml'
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
                sh 'sudo docker build -t ${DOCKER_IMAGE}:${BUILD_NUMBER} .'
            }
        }

        stage('Verify Docker Image') {
            steps {
                sh 'sudo docker image inspect ${DOCKER_IMAGE}:${BUILD_NUMBER}'
            }
        }



        stage('Docker Hub Push') {
            steps {
                withCredentials([usernamePassword(
                    credentialsId: 'dockerhub-credentials',
                    usernameVariable: 'DOCKER_USER',
                    passwordVariable: 'DOCKER_TOKEN'
                )]) {
                    sh '''
                        set -eu
                        set +x

                        DOCKER_CONFIG_DIR=$(mktemp -d)
                        chmod 700 "$DOCKER_CONFIG_DIR"

                        trap 'rm -rf "$DOCKER_CONFIG_DIR"' EXIT

                        echo "$DOCKER_TOKEN" | sudo env DOCKER_CONFIG="$DOCKER_CONFIG_DIR" docker login \
                            --username "$DOCKER_USER" \
                            --password-stdin

                        sudo env DOCKER_CONFIG="$DOCKER_CONFIG_DIR" docker push ${DOCKER_IMAGE}:${BUILD_NUMBER}

                        sudo env DOCKER_CONFIG="$DOCKER_CONFIG_DIR" docker logout
                    '''
                }
            }
        }


        stage('Deploy to Ubuntu WSL') {
            steps {
                withCredentials([
                    string(
                        credentialsId: 'wsl-ssh-key-base64',
                        variable: 'SSH_KEY_BASE64'
                    )
                ]) {
                    sh '''
                        set -eu
                        umask 077

                        SSH_KEY_FILE=$(mktemp)
                        trap 'rm -f "$SSH_KEY_FILE"' EXIT

                        printf '%s' "$SSH_KEY_BASE64" | base64 -d > "$SSH_KEY_FILE"
                        chmod 600 "$SSH_KEY_FILE"

                        ssh -i "$SSH_KEY_FILE" \
                            -o BatchMode=yes \
                            -o StrictHostKeyChecking=no \
                            devopsuser@172.31.57.81 \
                            "bash ~/deployments/java-devops-app/deploy.sh ${BUILD_NUMBER}"
                    '''
                }
            }
        }
    }

    post {
        success {
            echo 'Build, Docker Hub push and Ubuntu deployment completed successfully!'
        }

        failure {
            echo 'Pipeline failed. Check the console output.'
        }
    }
}
