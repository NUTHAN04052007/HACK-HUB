// HackHub Application JavaScript

// Global application state
const HackHub = {
    currentUser: null,
    hackathons: [],
    filteredHackathons: [],
    currentPage: 1,
    itemsPerPage: 6,
    
    // Initialize the application
    init() {
        this.loadUserProfile();
        this.setupEventListeners();
        this.loadHackathons();
        this.setupAnimations();
    },
    
    // Load user profile from localStorage
    loadUserProfile() {
        const userProfile = localStorage.getItem('userProfile');
        if (userProfile) {
            this.currentUser = JSON.parse(userProfile);
        }
    },
    
    // Setup global event listeners
    setupEventListeners() {
        // Smooth scrolling for anchor links
        document.querySelectorAll('a[href^="#"]').forEach(anchor => {
            anchor.addEventListener('click', function (e) {
                e.preventDefault();
                const target = document.querySelector(this.getAttribute('href'));
                if (target) {
                    target.scrollIntoView({
                        behavior: 'smooth',
                        block: 'start'
                    });
                }
            });
        });
        
        // Form validation
        document.querySelectorAll('form').forEach(form => {
            form.addEventListener('submit', this.handleFormSubmit.bind(this));
        });
        
        // Search functionality
        const searchInput = document.getElementById('searchInput');
        if (searchInput) {
            searchInput.addEventListener('input', this.debounce(this.handleSearch.bind(this), 300));
        }
        
        // Filter functionality
        const filterSelects = document.querySelectorAll('.filter-select');
        filterSelects.forEach(select => {
            select.addEventListener('change', this.handleFilter.bind(this));
        });
    },
    
    // Setup animations
    setupAnimations() {
        // Intersection Observer for fade-in animations
        const observerOptions = {
            threshold: 0.1,
            rootMargin: '0px 0px -50px 0px'
        };
        
        const observer = new IntersectionObserver((entries) => {
            entries.forEach(entry => {
                if (entry.isIntersecting) {
                    entry.target.classList.add('fade-in');
                }
            });
        }, observerOptions);
        
        // Observe all cards and feature elements
        document.querySelectorAll('.card, .feature-card, .hackathon-card').forEach(el => {
            observer.observe(el);
        });
    },
    
    // Load hackathons data
    async loadHackathons() {
        try {
            // Simulate API call with demo data
            this.hackathons = this.getDemoHackathons();
            this.filteredHackathons = [...this.hackathons];
            this.renderHackathons();
            this.updateStats();
        } catch (error) {
            console.error('Error loading hackathons:', error);
            this.showAlert('Error loading hackathons. Please try again later.', 'error');
        }
    },
    
    // Get demo hackathons data
    getDemoHackathons() {
        return [
            {
                id: 1,
                title: "TechCrunch Disrupt Hackathon 2024",
                description: "Build the next big thing in 48 hours. Join thousands of developers, designers, and entrepreneurs.",
                date: "2024-03-15",
                endDate: "2024-03-17",
                location: "San Francisco, CA",
                type: "In-Person",
                prize: "$100,000",
                difficulty: "Advanced",
                technologies: ["JavaScript", "React", "Node.js", "AI/ML"],
                participants: 2500,
                image: "https://via.placeholder.com/400x200/667eea/ffffff?text=TechCrunch+Disrupt",
                registrationOpen: true,
                featured: true
            },
            {
                id: 2,
                title: "AI Innovation Challenge",
                description: "Develop innovative AI solutions for real-world problems. Focus on machine learning and deep learning.",
                date: "2024-03-22",
                endDate: "2024-03-24",
                location: "Virtual",
                type: "Virtual",
                prize: "$50,000",
                difficulty: "Intermediate",
                technologies: ["Python", "TensorFlow", "PyTorch", "AI/ML"],
                participants: 1800,
                image: "https://via.placeholder.com/400x200/764ba2/ffffff?text=AI+Innovation",
                registrationOpen: true,
                featured: true
            },
            {
                id: 3,
                title: "Green Tech Sustainability Hack",
                description: "Create technology solutions for environmental sustainability and climate change.",
                date: "2024-04-05",
                endDate: "2024-04-07",
                location: "Austin, TX",
                type: "Hybrid",
                prize: "$75,000",
                difficulty: "Beginner",
                technologies: ["IoT", "React", "Python", "Blockchain"],
                participants: 1200,
                image: "https://via.placeholder.com/400x200/43e97b/ffffff?text=Green+Tech",
                registrationOpen: true,
                featured: false
            },
            {
                id: 4,
                title: "Blockchain & Web3 Hackathon",
                description: "Build decentralized applications and explore the future of web3 technology.",
                date: "2024-04-12",
                endDate: "2024-04-14",
                location: "New York, NY",
                type: "In-Person",
                prize: "$80,000",
                difficulty: "Advanced",
                technologies: ["Solidity", "Web3", "React", "Node.js"],
                participants: 900,
                image: "https://via.placeholder.com/400x200/f093fb/ffffff?text=Blockchain+Web3",
                registrationOpen: true,
                featured: false
            },
            {
                id: 5,
                title: "Mobile App Development Sprint",
                description: "Create innovative mobile applications for iOS and Android platforms.",
                date: "2024-04-19",
                endDate: "2024-04-21",
                location: "Virtual",
                type: "Virtual",
                prize: "$40,000",
                difficulty: "Intermediate",
                technologies: ["React Native", "Flutter", "Swift", "Kotlin"],
                participants: 1500,
                image: "https://via.placeholder.com/400x200/4facfe/ffffff?text=Mobile+App",
                registrationOpen: true,
                featured: false
            },
            {
                id: 6,
                title: "Healthcare Innovation Hackathon",
                description: "Develop technology solutions to improve healthcare delivery and patient outcomes.",
                date: "2024-04-26",
                endDate: "2024-04-28",
                location: "Boston, MA",
                type: "In-Person",
                prize: "$60,000",
                difficulty: "Intermediate",
                technologies: ["Python", "React", "AI/ML", "IoT"],
                participants: 800,
                image: "https://via.placeholder.com/400x200/667eea/ffffff?text=Healthcare+Innovation",
                registrationOpen: true,
                featured: false
            }
        ];
    },
    
    // Render hackathons
    renderHackathons() {
        const container = document.getElementById('hackathonsContainer');
        if (!container) return;
        
        const startIndex = (this.currentPage - 1) * this.itemsPerPage;
        const endIndex = startIndex + this.itemsPerPage;
        const hackathonsToShow = this.filteredHackathons.slice(startIndex, endIndex);
        
        if (hackathonsToShow.length === 0) {
            container.innerHTML = `
                <div class="no-results">
                    <i class="fas fa-search fa-3x"></i>
                    <h3>No hackathons found</h3>
                    <p>Try adjusting your search criteria or filters.</p>
                </div>
            `;
            return;
        }
        
        container.innerHTML = hackathonsToShow.map(hackathon => this.createHackathonCard(hackathon)).join('');
        this.renderPagination();
    },
    
    // Create hackathon card HTML
    createHackathonCard(hackathon) {
        const isRegistered = this.isUserRegistered(hackathon.id);
        const daysUntil = this.getDaysUntilEvent(hackathon.date);
        
        return `
            <div class="hackathon-card ${hackathon.featured ? 'featured' : ''}" data-id="${hackathon.id}">
                ${hackathon.featured ? '<div class="featured-badge">Featured</div>' : ''}
                <div class="hackathon-image">
                    <img src="${hackathon.image}" alt="${hackathon.title}" loading="lazy">
                    <div class="hackathon-type">${hackathon.type}</div>
                </div>
                <div class="hackathon-content">
                    <h3 class="hackathon-title">${hackathon.title}</h3>
                    <p class="hackathon-description">${hackathon.description}</p>
                    
                    <div class="hackathon-details">
                        <div class="detail-item">
                            <i class="fas fa-calendar"></i>
                            <span>${this.formatDate(hackathon.date)} - ${this.formatDate(hackathon.endDate)}</span>
                        </div>
                        <div class="detail-item">
                            <i class="fas fa-map-marker-alt"></i>
                            <span>${hackathon.location}</span>
                        </div>
                        <div class="detail-item">
                            <i class="fas fa-trophy"></i>
                            <span>${hackathon.prize} Prize Pool</span>
                        </div>
                        <div class="detail-item">
                            <i class="fas fa-users"></i>
                            <span>${hackathon.participants.toLocaleString()} Participants</span>
                        </div>
                    </div>
                    
                    <div class="hackathon-technologies">
                        ${hackathon.technologies.map(tech => `<span class="tech-tag">${tech}</span>`).join('')}
                    </div>
                    
                    <div class="hackathon-footer">
                        <div class="hackathon-meta">
                            <span class="difficulty difficulty-${hackathon.difficulty.toLowerCase()}">${hackathon.difficulty}</span>
                            ${daysUntil > 0 ? `<span class="days-until">${daysUntil} days until event</span>` : '<span class="days-until">Event started</span>'}
                        </div>
                        <div class="hackathon-actions">
                            ${isRegistered ? 
                                '<button class="btn btn-success" disabled><i class="fas fa-check"></i> Registered</button>' :
                                `<button class="btn btn-primary" onclick="HackHub.registerForHackathon(${hackathon.id})">
                                    <i class="fas fa-plus"></i> Register
                                </button>`
                            }
                            <button class="btn btn-outline" onclick="HackHub.viewHackathonDetails(${hackathon.id})">
                                <i class="fas fa-info-circle"></i> Details
                            </button>
                        </div>
                    </div>
                </div>
            </div>
        `;
    },
    
    // Handle search
    handleSearch(event) {
        const query = event.target.value.toLowerCase().trim();
        
        if (query === '') {
            this.filteredHackathons = [...this.hackathons];
        } else {
            this.filteredHackathons = this.hackathons.filter(hackathon => 
                hackathon.title.toLowerCase().includes(query) ||
                hackathon.description.toLowerCase().includes(query) ||
                hackathon.technologies.some(tech => tech.toLowerCase().includes(query)) ||
                hackathon.location.toLowerCase().includes(query)
            );
        }
        
        this.currentPage = 1;
        this.renderHackathons();
        this.updateResultsCount();
    },
    
    // Handle filter
    handleFilter() {
        const typeFilter = document.getElementById('typeFilter')?.value || '';
        const difficultyFilter = document.getElementById('difficultyFilter')?.value || '';
        const locationFilter = document.getElementById('locationFilter')?.value || '';
        
        this.filteredHackathons = this.hackathons.filter(hackathon => {
            const typeMatch = !typeFilter || hackathon.type === typeFilter;
            const difficultyMatch = !difficultyFilter || hackathon.difficulty === difficultyFilter;
            const locationMatch = !locationFilter || hackathon.location.includes(locationFilter);
            
            return typeMatch && difficultyMatch && locationMatch;
        });
        
        this.currentPage = 1;
        this.renderHackathons();
        this.updateResultsCount();
    },
    
    // Register for hackathon
    registerForHackathon(hackathonId) {
        if (!this.currentUser) {
            this.showAlert('Please log in to register for hackathons.', 'warning');
            window.location.href = '/login';
            return;
        }
        
        const hackathon = this.hackathons.find(h => h.id === hackathonId);
        if (!hackathon) return;
        
        // Get existing registrations
        const registrations = JSON.parse(localStorage.getItem('hackathonRegistrations') || '[]');
        
        // Check if already registered
        if (registrations.includes(hackathonId)) {
            this.showAlert('You are already registered for this hackathon.', 'info');
            return;
        }
        
        // Add registration
        registrations.push(hackathonId);
        localStorage.setItem('hackathonRegistrations', JSON.stringify(registrations));
        
        // Update user stats
        const userStats = JSON.parse(localStorage.getItem('userStats') || '{}');
        userStats.applicationsSubmitted = (userStats.applicationsSubmitted || 0) + 1;
        localStorage.setItem('userStats', JSON.stringify(userStats));
        
        this.showAlert(`Successfully registered for ${hackathon.title}!`, 'success');
        this.renderHackathons(); // Re-render to update button states
    },
    
    // View hackathon details
    viewHackathonDetails(hackathonId) {
        const hackathon = this.hackathons.find(h => h.id === hackathonId);
        if (!hackathon) return;
        
        // Create modal or redirect to details page
        this.showHackathonModal(hackathon);
    },
    
    // Show hackathon details modal
    showHackathonModal(hackathon) {
        const modal = document.createElement('div');
        modal.className = 'modal-overlay';
        modal.innerHTML = `
            <div class="modal-content">
                <div class="modal-header">
                    <h2>${hackathon.title}</h2>
                    <button class="modal-close" onclick="this.closest('.modal-overlay').remove()">
                        <i class="fas fa-times"></i>
                    </button>
                </div>
                <div class="modal-body">
                    <img src="${hackathon.image}" alt="${hackathon.title}" class="modal-image">
                    <p><strong>Description:</strong> ${hackathon.description}</p>
                    <p><strong>Date:</strong> ${this.formatDate(hackathon.date)} - ${this.formatDate(hackathon.endDate)}</p>
                    <p><strong>Location:</strong> ${hackathon.location}</p>
                    <p><strong>Type:</strong> ${hackathon.type}</p>
                    <p><strong>Prize Pool:</strong> ${hackathon.prize}</p>
                    <p><strong>Difficulty:</strong> ${hackathon.difficulty}</p>
                    <p><strong>Expected Participants:</strong> ${hackathon.participants.toLocaleString()}</p>
                    <div class="modal-technologies">
                        <strong>Technologies:</strong>
                        <div class="tech-tags">
                            ${hackathon.technologies.map(tech => `<span class="tech-tag">${tech}</span>`).join('')}
                        </div>
                    </div>
                </div>
                <div class="modal-footer">
                    ${this.isUserRegistered(hackathon.id) ? 
                        '<button class="btn btn-success" disabled><i class="fas fa-check"></i> Already Registered</button>' :
                        `<button class="btn btn-primary" onclick="HackHub.registerForHackathon(${hackathon.id}); this.closest('.modal-overlay').remove();">
                            <i class="fas fa-plus"></i> Register Now
                        </button>`
                    }
                    <button class="btn btn-secondary" onclick="this.closest('.modal-overlay').remove()">Close</button>
                </div>
            </div>
        `;
        
        document.body.appendChild(modal);
        
        // Close modal on overlay click
        modal.addEventListener('click', (e) => {
            if (e.target === modal) {
                modal.remove();
            }
        });
    },
    
    // Check if user is registered for hackathon
    isUserRegistered(hackathonId) {
        const registrations = JSON.parse(localStorage.getItem('hackathonRegistrations') || '[]');
        return registrations.includes(hackathonId);
    },
    
    // Get days until event
    getDaysUntilEvent(dateString) {
        const eventDate = new Date(dateString);
        const today = new Date();
        const diffTime = eventDate - today;
        return Math.ceil(diffTime / (1000 * 60 * 60 * 24));
    },
    
    // Format date
    formatDate(dateString) {
        const date = new Date(dateString);
        return date.toLocaleDateString('en-US', {
            year: 'numeric',
            month: 'short',
            day: 'numeric'
        });
    },
    
    // Update results count
    updateResultsCount() {
        const countElement = document.getElementById('resultsCount');
        if (countElement) {
            countElement.textContent = `${this.filteredHackathons.length} hackathons found`;
        }
    },
    
    // Update stats
    updateStats() {
        const statsElements = {
            totalHackathons: document.getElementById('totalHackathons'),
            featuredHackathons: document.getElementById('featuredHackathons'),
            virtualHackathons: document.getElementById('virtualHackathons')
        };
        
        if (statsElements.totalHackathons) {
            statsElements.totalHackathons.textContent = this.hackathons.length;
        }
        if (statsElements.featuredHackathons) {
            statsElements.featuredHackathons.textContent = this.hackathons.filter(h => h.featured).length;
        }
        if (statsElements.virtualHackathons) {
            statsElements.virtualHackathons.textContent = this.hackathons.filter(h => h.type === 'Virtual').length;
        }
    },
    
    // Render pagination
    renderPagination() {
        const paginationContainer = document.getElementById('pagination');
        if (!paginationContainer) return;
        
        const totalPages = Math.ceil(this.filteredHackathons.length / this.itemsPerPage);
        
        if (totalPages <= 1) {
            paginationContainer.innerHTML = '';
            return;
        }
        
        let paginationHTML = '';
        
        // Previous button
        if (this.currentPage > 1) {
            paginationHTML += `<button class="btn btn-outline" onclick="HackHub.goToPage(${this.currentPage - 1})">Previous</button>`;
        }
        
        // Page numbers
        for (let i = 1; i <= totalPages; i++) {
            if (i === this.currentPage) {
                paginationHTML += `<button class="btn btn-primary">${i}</button>`;
            } else {
                paginationHTML += `<button class="btn btn-outline" onclick="HackHub.goToPage(${i})">${i}</button>`;
            }
        }
        
        // Next button
        if (this.currentPage < totalPages) {
            paginationHTML += `<button class="btn btn-outline" onclick="HackHub.goToPage(${this.currentPage + 1})">Next</button>`;
        }
        
        paginationContainer.innerHTML = paginationHTML;
    },
    
    // Go to page
    goToPage(page) {
        this.currentPage = page;
        this.renderHackathons();
        
        // Scroll to top of results
        const container = document.getElementById('hackathonsContainer');
        if (container) {
            container.scrollIntoView({ behavior: 'smooth' });
        }
    },
    
    // Handle form submit
    handleFormSubmit(event) {
        const form = event.target;
        const formData = new FormData(form);
        
        // Basic form validation
        const requiredFields = form.querySelectorAll('[required]');
        let isValid = true;
        
        requiredFields.forEach(field => {
            if (!field.value.trim()) {
                this.showFieldError(field, 'This field is required');
                isValid = false;
            } else {
                this.clearFieldError(field);
            }
        });
        
        if (!isValid) {
            event.preventDefault();
            return false;
        }
        
        return true;
    },
    
    // Show field error
    showFieldError(field, message) {
        this.clearFieldError(field);
        
        const errorElement = document.createElement('div');
        errorElement.className = 'field-error';
        errorElement.textContent = message;
        
        field.parentNode.appendChild(errorElement);
        field.classList.add('error');
    },
    
    // Clear field error
    clearFieldError(field) {
        const existingError = field.parentNode.querySelector('.field-error');
        if (existingError) {
            existingError.remove();
        }
        field.classList.remove('error');
    },
    
    // Show alert
    showAlert(message, type = 'info') {
        const alertContainer = document.getElementById('alertContainer') || this.createAlertContainer();
        
        const alert = document.createElement('div');
        alert.className = `alert alert-${type}`;
        alert.innerHTML = `
            ${message}
            <button class="alert-close" onclick="this.parentElement.remove()">
                <i class="fas fa-times"></i>
            </button>
        `;
        
        alertContainer.appendChild(alert);
        
        // Auto-remove after 5 seconds
        setTimeout(() => {
            if (alert.parentNode) {
                alert.remove();
            }
        }, 5000);
    },
    
    // Create alert container
    createAlertContainer() {
        const container = document.createElement('div');
        container.id = 'alertContainer';
        container.className = 'alert-container';
        document.body.appendChild(container);
        return container;
    },
    
    // Debounce function
    debounce(func, wait) {
        let timeout;
        return function executedFunction(...args) {
            const later = () => {
                clearTimeout(timeout);
                func(...args);
            };
            clearTimeout(timeout);
            timeout = setTimeout(later, wait);
        };
    }
};

// Initialize the application when DOM is loaded
document.addEventListener('DOMContentLoaded', () => {
    HackHub.init();
});

// Export for global access
window.HackHub = HackHub;