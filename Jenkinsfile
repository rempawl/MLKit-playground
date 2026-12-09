pipeline {
    agent {
        dockerfile {
            filename 'ci/Dockerfile.android'
            args '-v gradle-cache:/tmp/gradle-cache -v bundle-cache:/tmp/bundle-cache --shm-size=2g'
        }
    }
    environment {
        GRADLE_USER_HOME = '/tmp/gradle-cache'
        BUNDLE_PATH = '/tmp/bundle-cache'
        LC_ALL = 'C.UTF-8'
        LANG = 'C.UTF-8'
    }
    options {
        timeout(time: 30, unit: 'MINUTES')
        disableConcurrentBuilds()
    }
    stages {
        stage('Install Fastlane') {
            steps {
                sh 'chmod +x ./gradlew'
                sh 'bundle install --jobs 4 --retry 3'
            }
        }
        stage('Code Style & Lint') {
            steps {
                sh 'bundle exec fastlane android lint'
            }
        }
        stage('Unit Tests') {
            steps {
                sh 'bundle exec fastlane android unit_tests'
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: '**/build/test-results/testDebugUnitTest/*.xml'
                }
            }
        }
        stage('Assemble Debug APK') {
            steps {
                sh 'bundle exec fastlane android build_debug'
            }
            post {
                success {
                    archiveArtifacts artifacts: 'app/build/outputs/apk/debug/*.apk', fingerprint: true
                }
            }
        }
    }
}
