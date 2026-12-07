<!-- PROJECT LOGO -->

<p align="center">   
  <a href="https://github.com/GluePopper/Team_19829_Repository">     
    <img src="img/R2045_logo.png" alt="R2045 Team Logo" width="80" height="80">   
  </a> 
</p>

<h3 align="center">R2045 #19829</h3>

<!-- REPOSITORY STATISTICS -->

<p align="center">
  <a href="https://github.com/GluePopper/Team_19829_Repository/forks">
    <img src="https://img.shields.io/github/forks/GluePopper/Team_19829_Repository?style=flat&colorA=222222&colorB=CB3837" alt="GitHub Forks"></a>
  
  <a href="https://github.com/GluePopper/Team_19829_Repository/graphs/contributors">
  <img src="https://img.shields.io/github/contributors/GluePopper/Team_19829_Repository?style=flat&colorA=222222&colorB=CB3837" alt="Contributors"></a>
  
  <a href="https://github.com/GluePopper/Team_19829_Repository/issues">
    <img src="https://img.shields.io/github/issues/GluePopper/Team_19829_Repository?style=flat&colorA=222222&colorB=CB3837" alt="Open Issues"></a>
  
  <a href="https://github.com/GluePopper/Team_19829_Repository/pulls">
    <img src="https://img.shields.io/github/issues-pr/GluePopper/Team_19829_Repository?style=flat&colorA=222222&colorB=CB3837" alt="Pull Requests"></a>
</p>

<!-- SOCIAL MEDIA -->
<p align="center">

  <a href="mailto:r2045.team19829@gmail.com">
  <img src="https://img.shields.io/badge/CONTACT%20US-%23D14836.svg?style=for-the-badge&logo=gmail&logoColor=white" alt="Contact Us"></a>

  <a href="https://www.instagram.com/teamr2045">
  <img src="https://img.shields.io/badge/FOLLOW US%20-%23E4405F.svg?style=for-the-badge&logo=Instagram&logoColor=white" alt="Follow Us"></a>
</p>

---

**Welcome to the official codebase of FTC Team 1829**

>  A centralized repository containing the software projects developed by FIRST Tech Challenge Team 19829 across competition seasons.

> This repository serves as both a development workspace and a technical reference for current and future programmers.

> Our objective is to maintain an organized, understandable, and reproducible codebase that allows team members to study previous implementations, develop new robot functionalities, and build upon existing engineering knowledge.

---

## Technology Stack

<p align="center">

  <a href="https://ftc-docs.firstinspires.org/en/latest/programming_resources/android_studio_java/Android-Studio-Tutorial.html">
    <img src="https://img.shields.io/badge/-Java-gray?style=flat-square&logo=openjdk&logoColor=white&labelColor=ED8B00" alt="Java"></a>

  <a href="https://developer.android.com/studio">
    <img src="https://img.shields.io/badge/-Android%20Studio-gray?style=flat-square&logo=android&logoColor=white&labelColor=34A853" alt="Android Studio"></a>

  <a href="https://github.com/FIRST-Tech-Challenge/FtcRobotController">
    <img src="https://img.shields.io/badge/-FTC%20SDK-gray?style=flat-square&logo=first&logoColor=white&labelColor=0066CC" alt="FTC SDK"></a>

  <a href="https://rr.brott.dev/docs/v1-0/installation/">
    <img src="https://img.shields.io/badge/-Road%20Runner-gray?style=flat-square&logo=googlegemini&logoColor=white&labelColor=512DA8" alt="Road Runner"></a>
</p>

| Technology | Purpose |
|---|---|
| **Java** | Primary programming language for robot control. [Learn more](https://ftc-docs.firstinspires.org/en/latest/programming_resources/android_studio_java/Android-Studio-Tutorial.html) |
| **Android Studio** | Integrated Development Environment (IDE). [Install here](https://developer.android.com/studio) |
| **FTC SDK** | Framework for robot hardware and software integration. [Clone here](https://github.com/FIRST-Tech-Challenge/FtcRobotController) |
| **Road Runner** | Motion profiling, trajectory generation, and autonomous path following. [Learn more](https://rr.brott.dev/) |

---

## Getting Started

> **Important**: Android Studio, JDK, Gradle, and FTC SDK compatibility can vary between project versions. Always follow the requirements documented for the season you intend to work on.

<h3>
  Option 1 — Official FTC SDK + Manual Road Runner Setup
</h3>

> Best for programmers who want to understand and configure their development environment from the ground up.

> This approach starts with the official FTC SDK repository. Road Runner is then integrated manually by adding its dependencies and configuring the required project files.

---

**1. Downloading the Project**

If you are a git user, you can clone the most current version of the repository:
```shell
git clone https://github.com/FIRST-Tech-Challenge/FtcRobotController.git
```
Or, if you prefer, you can use the "Download Zip" button available through the main repository [page](https://github.com/FIRST-Tech-Challenge/FtcRobotController).

---

**2. Installing into an Existing Project**

Open the ```TeamCode``` ```build.gradle``` file and add
```shell
repositories {
   maven {
      url = 'https://maven.brott.dev/'
   }
}
```
between the ```android``` and ```dependencies``` blocks. Also put
```shell
implementation "com.acmerobotics.roadrunner:ftc:0.1.25"
implementation "com.acmerobotics.roadrunner:core:1.0.1"
implementation "com.acmerobotics.roadrunner:actions:1.0.1"
implementation "com.acmerobotics.dashboard:dashboard:0.5.1"
```
---

**3. Run a Gradle sync.**

**4. Download the source code**

Download the quickstart [here](https://github.com/acmerobotics/road-runner-quickstart), by either cloning it with git or downloading it from GitHub.

**5. Transfer the source code**

Navigate to the ```teamcode``` folder (in the project it’s at ```TeamCode/src/main/java/org/firstinspires/ftc/teamcode)``` and copy all of the files there (including the ```messages``` and ```tuning``` folders) to the ```teamcode``` folder of your existing project.

---

<h3>
  Option 2 — Road Runner Quickstart
</h3>

> The easiest way to get started with an FTC project that already has Road Runner integrated.

> Instead of configuring the FTC SDK and Road Runner separately, you can use the official [Acme Robotics Road Runner Quickstart](https://github.com/acmerobotics/road-runner-quickstart).

---

**Clone the Quickstart Repository**

Clone it with :
```shell
git clone https://github.com/acmerobotics/road-runner-quickstart.git
```
As simple as that.








