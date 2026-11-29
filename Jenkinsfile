pipeline {
    agent any

    tools {
        maven 'Maven3'
    }

    stages {
        stage('Build & Test') {
            steps {
                sh 'mvn clean verify'
            }
        }

        stage('Archive Artifact') {
            steps {
                archiveArtifacts artifacts: 'target/*.war',
                                 fingerprint: true
            }
        }

        stage('Publish to Nexus') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'nexus-credentials',
                        usernameVariable: 'NEXUS_USER',
                        passwordVariable: 'NEXUS_PASS'
                    )
                ]) {
                    sh '''
                        curl --fail --show-error \
                          -u "$NEXUS_USER:$NEXUS_PASS" \
                          --upload-file target/employees.war \
                          http://nexus:8081/repository/maven-releases/com/lab/employees/1.0.${BUILD_NUMBER}/employees-1.0.${BUILD_NUMBER}.war
                    '''
                }
            }
        }
    }
}