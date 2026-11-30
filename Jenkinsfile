pipeline {
    agent any

    environment {
        DOCKERHUB = credentials('dockerhub')
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                dir('backend') {
                    sh 'mvn -B clean package -DskipTests'
                }
            }
        }

        stage('Tests') {
            steps {
                sh '''
                    docker rm -f mysql-test || true
                    docker run -d --name mysql-test -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=test_db -p 127.0.0.1:3307:3306 mysql:8.0
                    for i in $(seq 1 40); do
                        docker exec mysql-test mysqladmin ping -h 127.0.0.1 -uroot -proot && break
                        sleep 3
                    done
                '''
                dir('backend') {
                    sh 'SPRING_DATASOURCE_URL=jdbc:mysql://127.0.0.1:3307/test_db mvn -B test'
                }
            }
            post {
                always {
                    sh 'docker rm -f mysql-test || true'
                }
            }
        }

        stage('Docker Build') {
            steps {
                sh 'docker compose build'
            }
        }

        stage('Docker Push') {
            steps {
                sh '''
                    echo "$DOCKERHUB_PSW" | docker login -u "$DOCKERHUB_USR" --password-stdin
                    for app in backend frontend; do
                        docker tag gestion-$app:1.0 $DOCKERHUB_USR/gestion-$app:1.0
                        docker push $DOCKERHUB_USR/gestion-$app:1.0
                    done
                '''
            }
        }
    }

    post {
        always {
            sh 'docker logout || true'
        }
    }
}
