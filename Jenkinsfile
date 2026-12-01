pipeline {
    agent any

    parameters {
        choice(name: 'ENVIRONMENT', choices: ['dev', 'test'], description: 'Configuration to use')
    }

    stages {
        stage('Clean') {
            steps {
                bat 'mvn clean'
            }
        }
        stage('Build') {
            steps {
                bat 'mvn compile'
            }
        }
        stage('Static Analysis') {
            steps {
                bat 'mvn checkstyle:check'
            }
        }
        stage('Test') {
            steps {
                bat 'mvn test'
            }
        }
        stage('Package') {
            steps {
                bat 'mvn package -DskipTests'
            }
        }
        stage('Validate Configuration') {
            steps {
                script {
                    def targetEnv = params.ENVIRONMENT ?: 'dev'
                    if (!(targetEnv in ['dev', 'test'])) {
                        error "Unsupported environment: ${targetEnv}"
                    }
                    withCredentials([string(credentialsId: 'library-extension-secret',
                            variable: 'LIBRARY_EXTENSION_SECRET')]) {
                        bat "java -Dapp.config=config/${targetEnv}.properties " +
                                "-cp target/library-project-1.0-SNAPSHOT.jar " +
                                "org.library.config.ApplicationConfig"
                    }
                }
            }
        }
    }
}
