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