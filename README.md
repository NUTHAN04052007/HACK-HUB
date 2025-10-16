# 🚀 HackHub - Hackathon Finder & Management Platform

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Java](https://img.shields.io/badge/Java-17+-orange.svg)](https://www.oracle.com/java/)
[![JavaFX](https://img.shields.io/badge/JavaFX-17+-blue.svg)](https://openjfx.io/)
[![Maven](https://img.shields.io/badge/Maven-3.6+-red.svg)](https://maven.apache.org/)

HackHub is a comprehensive hackathon discovery and management platform that helps developers find, track, and participate in hackathons worldwide. Built with JavaFX and designed for both desktop and console use.

## ✨ Features

### 🔍 **Hackathon Discovery**
- Browse and search hackathons by name, location, and date
- Filter by online/offline events and student-only competitions
- Advanced search with multiple criteria
- Real-time hackathon database updates

### 📊 **Progress Tracking**
- Visual progress dashboard with charts and statistics
- Track participation history and results
- Win/loss ratio analysis with interactive pie charts
- Timeline visualization of hackathon participation
- Points and achievements system

### 🔖 **Bookmark & Management**
- Save interesting hackathons for later
- Register for hackathons directly through the platform
- Manage your hackathon portfolio
- Track registration status and deadlines

### 🔔 **Smart Notifications**
- Automated reminders (7 days, 3 days, 1 day, 1 hour before events)
- Registration deadline alerts
- New hackathon notifications
- Customizable notification preferences

### 🎯 **Results Management**
- Add and track hackathon results
- Record achievements and points earned
- Performance analytics and insights
- Export progress data

### 🔐 **User Management**
- Secure user authentication
- Google OAuth integration support
- User profile management
- Data privacy and security

## 🏗️ Architecture

HackHub follows a modular architecture with clear separation of concerns:

```
src/
├── main/
│   ├── java/com/hackathonfinder/
│   │   ├── model/           # Data models (User, Hackathon, etc.)
│   │   ├── service/         # Business logic and data services
│   │   ├── gui/            # JavaFX controllers and UI logic
│   │   └── HackathonFinderApplication.java
│   └── resources/
│       ├── fxml/           # JavaFX FXML layouts
│       ├── css/            # Stylesheets
│       └── application.properties
```

### Key Components

- **Models**: Plain Java POJOs for data representation
- **Services**: Business logic, database operations, and external integrations
- **GUI Controllers**: JavaFX-based user interface management
- **Database**: SQLite for local storage with MySQL/PostgreSQL support
- **Notifications**: Background service for automated reminders

## 🚀 Quick Start

### Prerequisites

- **Java 17+** - [Download here](https://adoptium.net/)
- **Maven 3.6+** - [Download here](https://maven.apache.org/download.cgi)
- **Git** - [Download here](https://git-scm.com/)

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/yourusername/hackhub.git
   cd hackhub
   ```

2. **Build the application**
   ```bash
   mvn clean compile
   ```

3. **Run the console version** (no external dependencies)
   ```bash
   javac -cp target/classes -d target/classes src/main/java/com/hackathonfinder/SimpleLauncher.java
   java -cp target/classes com.hackathonfinder.SimpleLauncher
   ```

4. **Run the JavaFX GUI** (requires JavaFX)
   ```bash
   mvn javafx:run
   ```

### Docker Deployment

For containerized deployment:

```bash
# Build and run with Docker Compose
cd deployment/docker
docker-compose up -d

# Or build manually
docker build -t hackhub .
docker run -d --name hackhub-app -p 8080:8080 hackhub
```

## 📖 Usage Guide

### Console Interface

The SimpleLauncher provides a text-based interface perfect for:
- Quick hackathon browsing
- Command-line enthusiasts
- Headless server environments
- Testing core functionality

**Sample Console Session:**
```
=== HackHub - Hackathon Finder ===
Sample data initialized: 2 users, 3 hackathons

=== Login ===
1. Login as Alice (alice@example.com)
2. Login as Bob (bob@example.com)
3. Create new user
4. Exit
Choose an option: 1

Welcome, Alice!
=== Main Menu ===
1. Browse Hackathons
2. My Saved Hackathons
3. Add Hackathon Result
4. View My Progress
5. Logout
Choose an option: 1
```

### JavaFX GUI

The graphical interface offers:
- **Dashboard**: Overview of all hackathons with search and filters
- **My Hackathons**: Manage saved, registered, and attended events
- **Progress Viewer**: Visual analytics with charts and statistics
- **Results Management**: Add and track competition outcomes

### Key Workflows

1. **Finding Hackathons**
   - Use the search bar to find events by name or keyword
   - Apply filters for online events or student-only competitions
   - Browse the results and click "Save" for interesting events

2. **Managing Participation**
   - Register for hackathons directly from the platform
   - Track registration status in "My Hackathons"
   - Receive automated reminders before events

3. **Recording Results**
   - After participating, add results through the "Add Result" feature
   - Record wins, losses, or participation status
   - Track points and achievements

4. **Analyzing Progress**
   - View the Progress tab for comprehensive analytics
   - See win/loss ratios, participation timeline, and points earned
   - Export data for external analysis

## 🔧 Configuration

### Database Configuration

Edit `src/main/resources/application.properties`:

```properties
# Database settings
database.url=jdbc:sqlite:hackhub.db
database.driver=org.sqlite.JDBC

# For MySQL (optional)
# database.url=jdbc:mysql://localhost:3306/hackhub
# database.username=your_username
# database.password=your_password
```

### Google OAuth Setup

1. Create a project in [Google Cloud Console](https://console.cloud.google.com/)
2. Enable Google+ API
3. Create OAuth 2.0 credentials
4. Update `GoogleAuthService.java` with your client ID and secret

### Notification Settings

Customize notification preferences in the user interface or modify `NotificationService.java` for default settings.

## 🐳 Deployment Options

### Standard Deployment

Use the automated deployment script:

```bash
chmod +x deployment/scripts/deploy.sh
./deployment/scripts/deploy.sh deploy
```

This will:
- Build the application
- Set up systemd service
- Configure automatic backups
- Create deployment directories

### Docker Deployment

For containerized environments:

```bash
# Using Docker Compose (recommended)
cd deployment/docker
docker-compose up -d

# With additional services (MySQL, Redis, Nginx)
docker-compose --profile mysql --profile redis --profile nginx up -d
```

### Cloud Deployment

The application can be deployed on:
- **AWS EC2** with the deployment script
- **Google Cloud Platform** using Container Registry
- **Azure Container Instances**
- **DigitalOcean Droplets**

## 🧪 Testing

Run the test suite:

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=DatabaseServiceTest

# Run with coverage
mvn test jacoco:report
```

## 🤝 Contributing

We welcome contributions! Please see our [Contributing Guidelines](CONTRIBUTING.md) for details.

### Development Setup

1. Fork the repository
2. Create a feature branch: `git checkout -b feature/amazing-feature`
3. Make your changes and add tests
4. Commit your changes: `git commit -m 'Add amazing feature'`
5. Push to the branch: `git push origin feature/amazing-feature`
6. Open a Pull Request

### Code Style

- Follow Java naming conventions
- Use meaningful variable and method names
- Add JavaDoc comments for public methods
- Maintain test coverage above 80%

## 📊 Project Statistics

- **Language**: Java 17+
- **Framework**: JavaFX 17+
- **Database**: SQLite (default), MySQL/PostgreSQL support
- **Build Tool**: Maven
- **Testing**: JUnit 5
- **Architecture**: MVC with Service Layer

## 🗺️ Roadmap

### Version 1.1 (Planned)
- [ ] Web interface using Spring Boot
- [ ] REST API for mobile app integration
- [ ] Advanced analytics and reporting
- [ ] Team collaboration features

### Version 1.2 (Future)
- [ ] Mobile app (Android/iOS)
- [ ] Integration with major hackathon platforms
- [ ] AI-powered hackathon recommendations
- [ ] Social features and networking

### Version 2.0 (Vision)
- [ ] Microservices architecture
- [ ] Real-time collaboration tools
- [ ] Blockchain-based achievement system
- [ ] Global hackathon calendar integration

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- **JavaFX Community** for the excellent UI framework
- **SQLite** for the lightweight database solution
- **Maven** for dependency management
- **JUnit** for testing framework
- **All contributors** who help improve HackHub

## 📞 Support

- **Documentation**: [Wiki](https://github.com/yourusername/hackhub/wiki)
- **Issues**: [GitHub Issues](https://github.com/yourusername/hackhub/issues)
- **Discussions**: [GitHub Discussions](https://github.com/yourusername/hackhub/discussions)
- **Email**: support@hackhub.dev

## 🌟 Star History

[![Star History Chart](https://api.star-history.com/svg?repos=yourusername/hackhub&type=Date)](https://star-history.com/#yourusername/hackhub&Date)

---

**Made with ❤️ by the HackHub team**

*Happy Hacking! 🚀*