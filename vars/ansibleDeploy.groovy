def call(Map config = [:]) {

    node {

        stage('Clone Repo') {
            git url: config.REPO_URL, branch: 'main'
        }

        if (config.KEEP_APPROVAL_STAGE == "true") {
            stage('User Approval') {
                input message: "Deploy to ${config.ENVIRONMENT}?"
            }
        }

        stage('Playbook Execution') {
            // Wrap Ansible execution with AWS credentials
            withAWS(credentials: 'aws-creds', region: 'ap-south-1') {
                sh """
                ansible-playbook playbook.yml -i aws_ec2.yml
                """
            }
        }

        stage('Notification') {
            echo "Sending Slack Notification..."

            slackSend(
                channel: "#${config.SLACK_CHANNEL_NAME}",
                message: "${config.ACTION_MESSAGE}"
            )
        }
    }
}
