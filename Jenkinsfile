/*
 * Selenium + Java (JUnit, Maven) pipeline. The browsers run on a Selenium Grid in Docker
 * (docker-compose.yml), so the agent only needs a JDK and Docker; no browsers.
 *
 * Agent requirements: Docker with the Compose plugin ("docker compose").
 * Jenkins plugins used: Pipeline, JUnit, Allure Jenkins Plugin, Workspace Cleanup, Timestamper,
 * AnsiColor.
 * Tools (Manage Jenkins > Tools):
 *   - JDK installation named "jdk21" (Java 21 or newer).
 *   - Allure Commandline installation named "allure".
 */
pipeline {
    agent any

    tools {
        jdk 'jdk21'
    }

    parameters {
        choice(name: 'SUITE', choices: ['smoke', 'regression'], description: 'smoke = tests tagged "smoke"; regression = everything')
        choice(name: 'APP', choices: ['all', 'saucedemo', 'todomvc', 'shadymeadows', 'restfulbooker'], description: 'Application to test')
        choice(name: 'BROWSER', choices: ['all', 'chrome', 'firefox', 'edge'], description: 'Browser to run in (API tests run with Chrome)')
        string(name: 'TEST', defaultValue: '', description: 'Only run matching tests (optional), surefire -Dtest syntax, e.g. "LoginTest#userCanLogOut"')
        string(name: 'WORKERS', defaultValue: '4', description: 'Test classes run in parallel (each Grid node runs up to 4 browsers)')
    }

    options {
        timeout(time: 60, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '30', artifactNumToKeepStr: '10'))
        // The Grid listens on fixed ports, so one build at a time per agent.
        disableConcurrentBuilds()
        timestamps()
        ansiColor('xterm')
    }

    environment {
        // Turns on the "ci" Maven profile: Edge by default, retries.
        CI = 'true'
        GRID_URL = 'http://localhost:4444'
    }

    stages {
        stage('Build and lint') {
            steps {
                sh 'java -version'
                sh './mvnw -B spotless:check test-compile'
            }
        }

        stage('Start Selenium Grid') {
            steps {
                sh 'docker compose up -d --wait'
            }
        }

        stage('Test') {
            steps {
                script {
                    def args = [
                        "-Dgrid.url=${env.GRID_URL}",
                        '-Djunit.jupiter.execution.parallel.config.strategy=fixed',
                        "-Djunit.jupiter.execution.parallel.config.fixed.parallelism=${params.WORKERS}",
                    ]

                    // Each app and the smoke suite are JUnit tags; combine them with a tag expression.
                    def tags = []
                    if (params.SUITE == 'smoke') {
                        tags << 'smoke'
                    }
                    if (params.APP != 'all') {
                        tags << params.APP
                    }
                    if (tags) {
                        args << "-Dgroups='${tags.join(' & ')}'"
                    }

                    // One surefire execution per browser (see pom.xml); skip the ones not chosen.
                    if (params.BROWSER != 'all') {
                        ['chrome', 'firefox', 'edge'].each { browser ->
                            args << "-Dskip.${browser}=${browser != params.BROWSER}"
                        }
                    }

                    def test = params.TEST?.trim()
                    if (test) {
                        args << "-Dtest='${test.replace("'", "'\\''")}'"
                    }

                    // Don't fail the stage on test failures: the junit step below marks the build
                    // UNSTABLE instead, and the reports still get published.
                    def status = sh(script: "./mvnw -B test -Dmaven.test.failure.ignore=true ${args.join(' ')}", returnStatus: true)
                    if (status != 0) {
                        error "Maven exited with ${status} before the tests finished (build or configuration error)"
                    }
                }
            }
        }
    }

    post {
        always {
            junit testResults: 'target/surefire-reports/**/*.xml', allowEmptyResults: true
            allure results: [[path: 'target/allure-results']], includeProperties: false, jdk: '', commandline: 'allure'
            // Grid logs help when a browser didn't start.
            sh 'docker compose logs --no-color > selenium-grid.log 2>&1 || true'
            archiveArtifacts artifacts: 'selenium-grid.log', allowEmptyArchive: true
            sh 'docker compose down || true'
        }
        cleanup {
            cleanWs()
        }
    }
}
