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
                        set +x
                        curl -fsS \
                          -u "$NEXUS_USER:$NEXUS_PASS" \
                          --upload-file target/employees.war \
                          http://nexus:8081/repository/maven-releases/com/lab/employees/1.0.${BUILD_NUMBER}/employees-1.0.${BUILD_NUMBER}.war
                    '''
                }
            }
        }

        stage('Deploy to WebSphere') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'websphere-credentials',
                        usernameVariable: 'WAS_USER',
                        passwordVariable: 'WAS_PASS'
                    )
                ]) {
                    sh '''
                        set +x

                        docker cp target/employees.war websphere:/tmp/employees.war
                        docker cp deploy.py websphere:/tmp/deploy.py

                        docker exec websphere \
                          /opt/IBM/WebSphere/AppServer/bin/wsadmin.sh \
                          -lang jython \
                          -user "$WAS_USER" \
                          -password "$WAS_PASS" \
                          -f /tmp/deploy.py
                    '''
                }
            }
        }

        stage('Smoke Test') {
            steps {
                retry(5) {
                    sleep 10
                    sh 'curl -fsS http://websphere:9080/employees/list'
                }
            }
        }
    }
}
