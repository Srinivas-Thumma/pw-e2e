pipeline {
    agent any

    parameters {
        choice(name: 'BROWSER', choices: ['chromium', 'firefox', 'webkit'], description: 'Browser to run tests on')
        booleanParam(name: 'HEADLESS', defaultValue: true, description: 'Run in headless mode')
    }

    stages {
        stage('Checkout') {
            steps {
                git branch: 'main', url: 'https://github.com/<your-username>/playwright-ecommerce.git'
            }
        }

        stage('Run Playwright Tests') {
            steps {
                bat "mvn clean test \"-DsuiteXmlFile=src/test/resources/testing.xml\" \"-Dbrowser=${params.BROWSER}\" \"-Dheadless=${params.HEADLESS}\""
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true, testResults: '**/target/surefire-reports/junitreports/*.xml'
        }
    }
}