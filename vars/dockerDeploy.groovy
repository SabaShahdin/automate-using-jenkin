// vars/dockerDeploy.groovy
def call(String imageName, String containerName, String port='5000') {
    echo "Building Docker image: ${imageName}"
    sh "docker build --pull --no-cache -t ${imageName} ."

    echo "Stopping existing container: ${containerName}"
    sh "docker stop ${containerName} || true"
    sh "docker rm ${containerName} || true"

    echo "Running container: ${containerName} on port ${port}"
    sh "docker run -d --name ${containerName} -p ${port}:5000 ${imageName}"
}
