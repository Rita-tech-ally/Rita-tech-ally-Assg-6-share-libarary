def call(Map config = [:]) {

    pipeline {

        agent any

        stages {

            stage('Clone Repo') {
                steps {
                    git url: config.REPO_URL, branch: 'main'
                }
            }

            stage('User Approval') {
                when {
                    expression { config.KEEP_APPROVAL_STAGE == "true" }
                }
                steps {
                    input message: "Deploy to ${config.ENVIRONMENT}?"
                }
            }

            stage('Playbook Execution') {
                steps {
                    sh """
                    ansible-playbook playbook.yml -i aws_ec2.yml
                    """
                }
            }

            stage('Notification') {
                steps {
                    echo "Sending Slack Notification..."

                    slackSend(
                        channel: "#${config.SLACK_CHANNEL_NAME}",
                        message: "${config.ACTION_MESSAGE}"
                    )
                }
            }
        }
    }
}
