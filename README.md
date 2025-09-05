# Jenkins ⇄ Docker ⇄ Flask (All Local) — Quickstart

This project demonstrates a **local CI/CD pipeline** using Jenkins, Docker, and Flask.  
You’ll edit code in VS Code, commit to a local Git repo, and Jenkins (running in Docker) will automatically build and deploy your Flask app as a Docker container.

---

## 📁 Folder Structure

```
jenkins-flask-local/
├─ app/                # Flask app + Dockerfile + Jenkinsfile (the repo Jenkins builds)
│  ├─ app.py
│  ├─ requirements.txt
│  ├─ Dockerfile
│  └─ Jenkinsfile
├─ jenkins/            # Custom Jenkins image (adds Docker CLI + plugins)
│  └─ Dockerfile
└─ docker-compose.yml  # Starts Jenkins container
```

---

## 0️⃣ Prerequisites

- **Docker Desktop** (Windows) installed and running
- **Git** installed (for local repo)
- **VS Code** (recommended, but optional)

---

## 1️⃣ Start Jenkins (in Docker)

Open a terminal, `cd` into the project root, and run:

```bash
docker compose up -d
```

- This builds a custom Jenkins image (with Docker CLI and plugins preinstalled).
- Jenkins will be available at: [http://localhost:8080](http://localhost:8080)

**Get the initial admin password:**

```bash
docker logs jenkins | grep -A2 "Please use the following password" -n || docker logs jenkins
```
Or open Docker Desktop → Containers → jenkins → **Logs** (look for the password).

---

## 2️⃣ Finish Jenkins Setup

1. Open [http://localhost:8080](http://localhost:8080) in your browser.
2. Paste the initial admin password.
3. Install **Suggested plugins**.
4. Create your first admin user.
5. Confirm that **Docker Pipeline** and **Git** plugins are installed  
   (*Manage Jenkins → Plugins*; these are preinstalled in this image).

---

## 3️⃣ Initialize the Local Git Repo for the App

In a terminal:

```bash
cd app
git init
git add .
git commit -m "Initial commit: Flask app + Dockerfile + Jenkinsfile"
```

---

## 4️⃣ Create a Pipeline Job in Jenkins

1. In Jenkins, click **New Item** → name: `demo-flask-pipeline` → type: **Pipeline**
2. Under *Build Triggers*, check **Poll SCM** and set schedule:  
   ```
   H/2 * * * *
   ```
   (checks for changes every ~2 minutes)
3. In *Pipeline* section:
   - **Definition**: Pipeline script from SCM
   - **SCM**: Git
   - **Repository URL**:  
     ```
     file:///repos/app
     ```
     *(This is the local path mounted into Jenkins by docker-compose)*
   - **Branch**: `*/master` or `*/main` (match your git branch)
   - **Script Path**: `Jenkinsfile`
4. Save, then click **Build Now** to run the first pipeline.

---

## 5️⃣ Verify Deployment

- When the pipeline completes, open: [http://localhost:5000](http://localhost:5000)
- You should see:  
  “Hello from Flask + Jenkins CI/CD!”  
  *(or “Deployed by Jenkins!” depending on your app code)*

---

## 6️⃣ Make a Change and Watch Auto-Update

1. Edit `app/app.py` (change the homepage message).
2. Commit the change:
   ```bash
   git add app.py
   git commit -m "Change homepage message"
   ```
3. Jenkins will pick up the change (via Poll SCM) and redeploy a fresh container.  
   *(Or click **Build Now** to trigger manually.)*

---

## 📝 Notes & Troubleshooting

- Jenkins runs **as root** inside the container so it can access `/var/run/docker.sock` (needed for Docker commands on Windows).
- If port 5000 is busy, edit the `docker run` line in `Jenkinsfile` to use another host port (e.g., `-p 5001:5000`).
- If your repo’s default branch is `main`, set the Jenkins job branch to `*/main`.
- To reset Jenkins, run:
  ```bash
  docker compose down -v
  ```
  *(removes the `jenkins_home` volume; you’ll need to set up Jenkins again)*

---

## 🛑 Stop & Clean Up

```bash
docker compose down
docker rm -f demo-flask || true
```

---

## ℹ️ About Jenkins in This Project

- **Jenkins** is running in a Docker container, using a custom image that includes:
  - Docker CLI (so Jenkins can build and run containers)
  - Preinstalled plugins: Docker Pipeline, Git, Blue Ocean, etc.
- The `docker-compose.yml` mounts your app repo into the Jenkins container at `/repos/app`.
- The `Jenkinsfile` in `app/` defines the CI/CD pipeline:
  - Build the Flask app Docker image
  - Stop/remove any previous container
  - Run the new container, exposing port 5000

---

## 💡 Useful Links

- [Jenkins Documentation](https://www.jenkins.io/doc/)
-