pipeline {
    agent any

    parameters {
        choice(name: 'ENVIRONMENT', choices: ['dev', 'test'], description: 'Configuration to use')
    }

    environment {
        DEPLOY_DIR = 'R:\\Apps\\jenkinsDeploy\\MyApplication'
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
        stage('Deploy') {
            steps {
                bat """
if not exist "target\\library-project-1.0-SNAPSHOT.jar" exit /b 1
if not exist "config\\dev.properties" exit /b 1
if not exist "config\\test.properties" exit /b 1
if not exist "%DEPLOY_DIR%" mkdir "%DEPLOY_DIR%"
if not exist "%DEPLOY_DIR%\\config" mkdir "%DEPLOY_DIR%\\config"
if not exist "%DEPLOY_DIR%\\backup" mkdir "%DEPLOY_DIR%\\backup"
if exist "%DEPLOY_DIR%\\application.jar" copy /Y "%DEPLOY_DIR%\\application.jar" "%DEPLOY_DIR%\\backup\\previous-application.jar" || exit /b 1
copy /Y "target\\library-project-1.0-SNAPSHOT.jar" "%DEPLOY_DIR%\\application.jar" || exit /b 1
copy /Y "config\\dev.properties" "%DEPLOY_DIR%\\config\\dev.properties" || exit /b 1
copy /Y "config\\test.properties" "%DEPLOY_DIR%\\config\\test.properties" || exit /b 1
echo Deployment completed to %DEPLOY_DIR%
"""
            }
        }
        stage('Run and Verify') {
            steps {
                script {
                    def targetEnv = params.ENVIRONMENT ?: 'dev'
                    try {
                        bat """
java -Dapp.config="%DEPLOY_DIR%\\config\\${targetEnv}.properties" -Dapp.demo=true -jar "%DEPLOY_DIR%\\application.jar" > "target\\smoke.log" || exit /b 1
type "target\\smoke.log"
findstr /C:"environment=${targetEnv}" "target\\smoke.log" || exit /b 1
findstr /C:"SMOKE TEST PASSED" "target\\smoke.log" || exit /b 1
"""
                    } catch (Exception e) {
                        echo "Run and Verify failed: ${e.message}"
                        try {
                            bat """
if exist "%DEPLOY_DIR%\\backup\\previous-application.jar" (
    copy /Y "%DEPLOY_DIR%\\backup\\previous-application.jar" "%DEPLOY_DIR%\\application.jar"
    echo Rollback completed: previous version restored
) else (
    echo Rollback skipped: no previous version
    exit /b 1
)
"""
                        } catch (Exception rollbackError) {
                            echo "Rollback failed: ${rollbackError.message}"
                        }
                        error "Run and Verify failed"
                    }
                }
            }
        }
    }
}
