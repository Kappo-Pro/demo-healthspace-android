# VitalFlow: AI-Powered Mobility & Posture Analysis

VitalFlow is a production-grade Android application designed to democratize physical therapy and mobility assessments through Computer Vision. Built with modern Android architecture and AI integration, it provides users with real-time feedback on their range of motion (ROM) and posture alignment.

![VitalFlow Hero Image](https://via.placeholder.com/800x400?text=VitalFlow+AI+Assessment)

## 🌟 Key Features

### 🤖 AI-Driven Mobility Assessment (OmniROM)
- **Real-time ROM Tracking**: Leverages MediaPipe and custom Computer Vision algorithms to measure joint angles in real-time.
- **Posture Analysis**: Automated alignment detection to identify imbalances and movement inefficiencies.
- **Visual Feedback**: Real-time overlays and annotations to guide users during exercises.

### 📋 Intelligent Patient Intake
- **Dynamic Questionnaires**: Tailored onboarding flows to capture patient history and symptoms.
- **Health Signs Monitoring**: Tracking subjective well-being and pain levels over time.

### 📊 Data Visualization & Reporting
- **Interactive Dashboards**: Comprehensive view of mobility progress using MPAndroidChart.
- **Automated Reports**: Generates PDF summaries of assessments for clinical review.

## 🛠 Tech Stack

- **Language**: Kotlin
- **Architecture**: Clean Architecture (Data, Domain, UI)
- **DI**: Dagger Hilt
- **UI Framework**: Material Design 3, ViewBinding, Jetpack Navigation
- **Networking**: Retrofit 2, OkHttp, GSON
- **AI/ML**: MediaPipe (Vision Tasks), Custom Geometry Modules
- **Concurrency**: Kotlin Coroutines & Flow
- **Persistence**: Jetpack Room, DataStore
- **Media**: ExoPlayer / Media3 for exercise tutorials

## 🏛 Architecture Overview

VitalFlow follows Clean Architecture principles to ensure scalability, testability, and maintainability:

- **UI Layer**: ViewModels and Fragments using StateFlow for reactive UI updates.
- **Domain Layer**: Business logic, use cases (where applicable), and repository interfaces.
- **Data Layer**: Implementation of repositories, local Room database, and remote API services (Retrofit).

## 🚀 Setup & Build Instructions

1. **Clone the repository**:
   ```bash
   git clone https://github.com/your-username/vitalflow-android.git
   ```

2. **Open in Android Studio**:
   - Use Android Studio Hedgehog or newer.
   - Recommended Gradle version: 8.x.

3. **Build Configuration**:
   - The project uses multiple flavors (`dev`, `qa`, `prod`).
   - Select the `prodDebug` or `devDebug` build variant in Android Studio.

4. **API Keys**:
   - Instructions on how to add API keys (e.g., in `local.properties`) are provided in the documentation folder.

## 📱 Screenshots

| Dashboard | AI Assessment | Reports |
| :---: | :---: | :---: |
| ![Dashboard](https://via.placeholder.com/200x400) | ![Assessment](https://via.placeholder.com/200x400) | ![Reports](https://via.placeholder.com/200x400) |

## 🔮 Future Improvements

- [ ] Migration to Jetpack Compose for the UI layer.
- [ ] Integration with WearOS for real-time heart rate monitoring during assessments.
- [ ] Advanced ML models for gait analysis.

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
