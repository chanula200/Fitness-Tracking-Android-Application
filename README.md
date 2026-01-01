# Wellness Tracker Android App

A comprehensive Android wellness app that helps users manage their daily health routines and track their wellness journey.

## Features

### 🎯 Daily Habit Tracker
- Add, edit, and delete daily wellness habits (e.g., drink water, meditate, steps)
- Track completion progress for each day
- Visual progress indicators and completion percentages
- Habit management with emoji selection

### 😊 Mood Journal
- Log mood entries with date/time and chosen emoji
- Simple list view of past moods
- Quick mood selection interface
- Optional notes for each mood entry

### 💧 Hydration Reminder
- Push notifications to remind users to drink water
- Customizable reminder intervals
- Configurable start and end times
- Background notification scheduling

### 📱 Home Screen Widget
- Shows today's habit completion percentage
- Displays daily step count
- Quick access to open the app
- Beautiful gradient design

### 🔄 Sensor Integration
- Accelerometer-based step counting
- Shake detection for quick mood entry
- Automatic step tracking throughout the day
- Background service for continuous monitoring

### ⚙️ Settings & Customization
- Notification preferences
- Sensor enable/disable options
- Theme selection (Light/Dark/System)
- Widget configuration
- Data export and management

## Technical Architecture

### Architecture Components
- **MVVM Pattern**: Clean separation of concerns with ViewModels
- **Fragments**: Modular UI components for different screens
- **Navigation Component**: Seamless navigation between screens
- **LiveData**: Reactive data binding and UI updates

### Data Persistence
- **SharedPreferences**: Local data storage without database
- **JSON Serialization**: Using Gson for complex object storage
- **Data Models**: Structured data classes for habits, moods, and settings

### UI/UX Features
- **Material Design 3**: Modern, beautiful interface
- **Responsive Design**: Optimized for phones and tablets
- **Portrait & Landscape**: Adaptive layouts for different orientations
- **Accessibility**: Screen reader support and proper contrast

### Permissions Required
- `POST_NOTIFICATIONS`: For hydration reminders
- `ACTIVITY_RECOGNITION`: For step counting
- `SCHEDULE_EXACT_ALARM`: For precise reminder scheduling
- `VIBRATE`: For haptic feedback
- `WAKE_LOCK`: For background processing

## Project Structure

```
app/src/main/java/com/example/testapp/
├── adapters/           # RecyclerView adapters
├── data/              # Data management and persistence
├── fragments/         # UI fragments
├── model/             # Data models
├── notification/      # Notification system
├── sensor/            # Sensor integration
├── viewmodel/         # ViewModels for MVVM
├── widget/            # Home screen widget
└── MainActivity.kt    # Main activity with navigation
```

## Key Dependencies

- **AndroidX Libraries**: Core Android support
- **Material Design**: UI components
- **Navigation Component**: Fragment navigation
- **Lifecycle Components**: MVVM architecture
- **Work Manager**: Background tasks
- **Gson**: JSON serialization

## Getting Started

1. **Clone the repository**
2. **Open in Android Studio**
3. **Sync Gradle files**
4. **Build and run on device/emulator**

## Usage

### Adding Habits
1. Navigate to the Habits tab
2. Tap the + button
3. Fill in habit details (name, description, target count)
4. Select an emoji
5. Save the habit

### Logging Moods
1. Go to the Mood tab
2. Select your current mood emoji
3. Add an optional note
4. Tap "Add Mood"

### Setting Up Reminders
1. Open Settings
2. Enable notifications
3. Configure hydration reminder interval
4. Set start and end times

### Using the Widget
1. Long-press on home screen
2. Select "Widgets"
3. Find "Wellness Tracker"
4. Add to home screen

## Customization

The app supports extensive customization through the Settings screen:
- Theme selection (Light/Dark/System)
- Notification preferences
- Sensor enable/disable
- Widget configuration
- Data management options

## Future Enhancements

- Data export/import functionality
- Cloud synchronization
- Advanced analytics and insights
- Social features and sharing
- Integration with fitness trackers
- Custom habit categories
- Achievement system

## License

This project is created for educational purposes and demonstrates modern Android development practices.

## Contributing

This is a demonstration project. Feel free to use it as a reference for your own wellness app development.

---

**Built with ❤️ using Android Studio and Kotlin**
