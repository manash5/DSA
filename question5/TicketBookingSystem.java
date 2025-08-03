package question5; 
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.*;
import javax.swing.*; 
import javax.swing.Timer;
/**
 * ONLINE TICKET BOOKING SYSTEM WITH CONCURRENCY CONTROL
 * 
 * This system demonstrates concurrency control techniques for handling
 * simultaneous seat booking requests. It features:
 * - Optimistic locking with versioning and retry mechanism
 * - Pessimistic locking with timeout and deadlock prevention
 * - Real-time seat status visualization
 * - Booking queue management
 * - Comprehensive performance statistics
 * - Seat cancellation functionality
 * 
 * @author DSA Coursework
 */
public class TicketBookingSystem extends JFrame {

    // Constants for theater configuration
    private static final int ROWS = 10;
    private static final int COLS = 12;
    private static final int MAX_RETRIES = 3;

    // Seat status constants
    private static final int AVAILABLE = 0;
    private static final int BOOKED = 1;
    private static final int PROCESSING = 2;
    private static final int SELECTED = 3;

    // Color scheme for visual feedback
    private static final Color AVAILABLE_COLOR = new Color(240, 248, 255); // AliceBlue
    private static final Color BOOKED_COLOR = new Color(220, 20, 60);     // Crimson
    private static final Color PROCESSING_COLOR = new Color(255, 215, 0);  // Gold
    private static final Color SELECTED_COLOR = new Color(50, 205, 50);    // LimeGreen

    // Core system components
    private final Map<String, Seat> seatDatabase = new ConcurrentHashMap<>();
    private final BlockingQueue<BookingRequest> bookingQueue = new LinkedBlockingQueue<>();
    private final ExecutorService threadPool = Executors.newCachedThreadPool();
    
    // GUI Components
    private JButton[][] seatButtons;
    private JTextArea queueArea, logArea, historyArea;
    private JLabel statsLabel;
    private JComboBox<String> lockingModeCombo;
    private JProgressBar processingBar;
    private JButton pauseBtn, resumeBtn;
    
    // User selections
    private final Set<String> selectedSeats = ConcurrentHashMap.newKeySet();
    
    // Performance metrics
    private final AtomicInteger successfulBookings = new AtomicInteger(0);
    private final AtomicInteger failedBookings = new AtomicInteger(0);
    private final AtomicInteger conflictCount = new AtomicInteger(0);
    private final AtomicInteger retryCount = new AtomicInteger(0);
    
    // System state
    private volatile boolean isProcessing = false;
    private volatile boolean useOptimisticLocking = true;
    private volatile boolean paused = false;
    private final Object pauseLock = new Object();

    public TicketBookingSystem() {
        initializeSeatDatabase();
        initializeGUI();
        setSystemDefaults();
    }

    /**
     * INITIALIZATION: Create seat database with initial state
     */
    private void initializeSeatDatabase() {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                String seatId = String.format("%c%d", 'A' + row, col + 1);
                seatDatabase.put(seatId, new Seat());
            }
        }
    }

    /**
     * GUI SETUP: Create and arrange all interface components
     */
    private void initializeGUI() {
        setTitle("Online Ticket Booking System - Concurrency Control Demo");
        setLayout(new BorderLayout(10, 10));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setExtendedState(MAXIMIZED_BOTH);
        
        // Main content panels
        add(createControlPanel(), BorderLayout.NORTH);
        add(createSeatPanel(), BorderLayout.CENTER);
        add(createInfoPanel(), BorderLayout.EAST);
        add(createStatsPanel(), BorderLayout.SOUTH);
        
        // Regular UI updates
        new Timer(300, e -> updateUI()).start();
    }

    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("System Controls"));

        // Concurrency mode selection
        lockingModeCombo = new JComboBox<>(new String[]{"Optimistic Locking", "Pessimistic Locking"});
        lockingModeCombo.addActionListener(e -> {
            useOptimisticLocking = (lockingModeCombo.getSelectedIndex() == 0);
            logEvent("Concurrency mode changed to: " + lockingModeCombo.getSelectedItem());
        });
        panel.add(new JLabel("Locking Strategy:"));
        panel.add(lockingModeCombo);

        // Processing controls
        JButton processBtn = new JButton("Process Bookings");
        processBtn.addActionListener(e -> processBookings());
        panel.add(processBtn);

        JButton simulateBtn = new JButton("Simulate Users");
        simulateBtn.addActionListener(e -> simulateUserActivity());
        panel.add(simulateBtn);

        pauseBtn = new JButton("Pause");
        pauseBtn.addActionListener(e -> pauseProcessing());
        panel.add(pauseBtn);

        resumeBtn = new JButton("Resume");
        resumeBtn.addActionListener(e -> resumeProcessing());
        resumeBtn.setEnabled(false);
        panel.add(resumeBtn);

        JButton cancelBtn = new JButton("Cancel Random Booking");
        cancelBtn.addActionListener(e -> cancelRandomBooking());
        panel.add(cancelBtn);

        JButton resetBtn = new JButton("Reset System");
        resetBtn.addActionListener(e -> resetSystem());
        panel.add(resetBtn);

        // Progress indicator
        processingBar = new JProgressBar(0, 100);
        processingBar.setStringPainted(true);
        panel.add(processingBar);

        return panel;
    }

    private JPanel createSeatPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Seating Chart"));

        JPanel grid = new JPanel(new GridLayout(ROWS, COLS, 3, 3));
        seatButtons = new JButton[ROWS][COLS];

        // Create seat buttons with visual feedback
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                String seatId = String.format("%c%d", 'A' + row, col + 1);
                JButton btn = new JButton(seatId);
                btn.setOpaque(true);
                btn.setFont(new Font("SansSerif", Font.BOLD, 12));
                
                // Seat selection handler
                btn.addActionListener(e -> toggleSeatSelection(seatId));
                
                seatButtons[row][col] = btn;
                grid.add(btn);
            }
        }
        panel.add(grid, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createInfoPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 10, 0));

        // Booking queue display
        JPanel queuePanel = new JPanel(new BorderLayout());
        queuePanel.setBorder(BorderFactory.createTitledBorder("Booking Queue"));
        queueArea = new JTextArea(10, 25);
        queueArea.setEditable(false);
        queuePanel.add(new JScrollPane(queueArea), BorderLayout.CENTER);

        // System logs
        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setBorder(BorderFactory.createTitledBorder("Transaction Log"));
        logArea = new JTextArea(15, 40);
        logArea.setEditable(false);
        logPanel.add(new JScrollPane(logArea), BorderLayout.CENTER);

        // Booking history
        JPanel historyPanel = new JPanel(new BorderLayout());
        historyPanel.setBorder(BorderFactory.createTitledBorder("Booking History"));
        historyArea = new JTextArea(10, 25);
        historyArea.setEditable(false);
        historyPanel.add(new JScrollPane(historyArea), BorderLayout.CENTER);

        panel.add(queuePanel);
        panel.add(logPanel);
        panel.add(historyPanel);

        return panel;
    }

    private JPanel createStatsPanel() {
        JPanel panel = new JPanel();
        panel.setBorder(BorderFactory.createTitledBorder("Performance Metrics"));
        
        statsLabel = new JLabel("System ready - No bookings processed yet");
        statsLabel.setFont(new Font("Dialog", Font.BOLD, 14));
        panel.add(statsLabel);
        
        return panel;
    }

    /**
     * SYSTEM CONTROLS
     */

    /**
     * Toggles seat selection state (Available ↔ Selected)
     */
    private void toggleSeatSelection(String seatId) {
        Seat seat = seatDatabase.get(seatId);
        if (seat == null) return;

        synchronized (seat) {
            if (seat.status == AVAILABLE) {
                seat.status = SELECTED;
                selectedSeats.add(seatId);
            } else if (seat.status == SELECTED) {
                seat.status = AVAILABLE;
                selectedSeats.remove(seatId);
            }
            updateSeatVisual(seatId, seat.status);
        }
    }

    /**
     * Processes all selected seats through booking queue
     */
    private void processBookings() {
        if (isProcessing) {
            logEvent("Processing already in progress!");
            return;
        }
        if (selectedSeats.isEmpty()) {
            logEvent("No seats selected for booking!");
            return;
        }

        isProcessing = true;
        processingBar.setString("Processing...");
        
        // Move selected seats to processing queue
        List<String> toProcess = new ArrayList<>(selectedSeats);
        selectedSeats.clear();
        
        for (String seatId : toProcess) {
            Seat seat = seatDatabase.get(seatId);
            synchronized (seat) {
                if (seat.status == SELECTED) {
                    String user = "User" + ThreadLocalRandom.current().nextInt(1000, 9999);
                    bookingQueue.add(new BookingRequest(user, seatId));
                    seat.status = PROCESSING;
                    updateSeatVisual(seatId, PROCESSING);
                }
            }
        }

        // Start async processing
        threadPool.submit(() -> {
            try {
                processQueueConcurrently();
            } finally {
                isProcessing = false;
                SwingUtilities.invokeLater(() -> {
                    processingBar.setValue(100);
                    processingBar.setString("Completed");
                });
            }
        });
    }

    /**
     * Simulates multiple users making random booking requests
     */
    private void simulateUserActivity() {
        int requests = 15 + ThreadLocalRandom.current().nextInt(10);
        for (int i = 0; i < requests; i++) {
            int row = ThreadLocalRandom.current().nextInt(ROWS);
            int col = ThreadLocalRandom.current().nextInt(COLS);
            String seatId = String.format("%c%d", 'A' + row, col + 1);
            
            // Only add available seats to queue
            if (seatDatabase.get(seatId).status == AVAILABLE) {
                String user = "User" + ThreadLocalRandom.current().nextInt(1000, 9999);
                bookingQueue.add(new BookingRequest(user, seatId));
            }
        }
        logEvent("Generated " + requests + " random booking requests");
    }

    /**
     * CONCURRENCY CONTROL IMPLEMENTATIONS
     */

    /**
     * Processes all queued bookings using selected locking strategy
     */
    private void processQueueConcurrently() {
        int total = bookingQueue.size();
        AtomicInteger processed = new AtomicInteger(0);
        
        logEvent("Processing " + total + " bookings using " + 
                 (useOptimisticLocking ? "Optimistic" : "Pessimistic") + " locking");

        // Process each request in separate thread
        while (!bookingQueue.isEmpty()) {
            checkPausedState();
            
            BookingRequest request = bookingQueue.poll();
            if (request == null) continue;

            threadPool.submit(() -> {
                boolean success = false;
                
                if (useOptimisticLocking) {
                    success = processWithOptimisticLocking(request);
                } else {
                    success = processWithPessimisticLocking(request);
                }
                
                // Update UI progress
                int done = processed.incrementAndGet();
                SwingUtilities.invokeLater(() -> 
                    processingBar.setValue((int)(done * 100.0 / total))
                );
                
                if (success) {
                    successfulBookings.incrementAndGet();
                    historyArea.append("SUCCESS: " + request + "\n");
                } else {
                    failedBookings.incrementAndGet();
                }
            });
        }
    }

    /**
     * Optimistic Locking Implementation (with version checking)
     * 1. Take snapshot of current seat state
     * 2. Verify availability
     * 3. Check version before committing
     * 4. Retry on conflict
     */
    private boolean processWithOptimisticLocking(BookingRequest request) {
        Seat seat = seatDatabase.get(request.seatId);
        if (seat == null) return false;

        for (int attempt = 0; attempt < MAX_RETRIES; attempt++) {
            checkPausedState();
            
            // Capture current state
            long currentVersion = seat.version;
            int currentStatus = seat.status;
            
            // Check seat availability
            if (currentStatus == BOOKED) {
                logEvent("FAILED: " + request + " (already booked)");
                return false;
            }
            
            try {
                // Simulate processing delay
                Thread.sleep(100 + ThreadLocalRandom.current().nextInt(100));
                
                synchronized (seat) {
                    // Verify nothing changed during processing
                    if (seat.version == currentVersion && seat.status != BOOKED) {
                        seat.status = BOOKED;
                        seat.bookedBy = request.userId;
                        seat.version++;
                        logEvent("SUCCESS: " + request);
                        return true;
                    }
                }
                
                // Handle conflict
                conflictCount.incrementAndGet();
                retryCount.incrementAndGet();
                request.retryCount++;
                logEvent("CONFLICT: " + request + " (retry " + request.retryCount + ")");
                
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        
        // Max retries exceeded
        seatDatabase.computeIfPresent(request.seatId, (k, v) -> {
            v.status = AVAILABLE;
            return v;
        });
        logEvent("FAILED: Max retries exceeded for " + request);
        return false;
    }

    /**
     * Pessimistic Locking Implementation (with lock timeout)
     * 1. Attempt to acquire seat lock
     * 2. Check availability
     * 3. Update seat status
     * 4. Release lock
     */
    private boolean processWithPessimisticLocking(BookingRequest request) {
        Seat seat = seatDatabase.get(request.seatId);
        if (seat == null) return false;

        try {
            // Attempt to acquire lock with timeout
            if (!seat.lock.tryLock(1, TimeUnit.SECONDS)) {
                logEvent("TIMEOUT: " + request + " (lock acquisition failed)");
                return false;
            }
            
            try {
                // Verify availability
                if (seat.status == BOOKED) {
                    logEvent("FAILED: " + request + " (already booked)");
                    return false;
                }
                
                // Update seat status
                seat.status = BOOKED;
                seat.bookedBy = request.userId;
                logEvent("SUCCESS: " + request + " (pessimistic lock)");
                return true;
                
            } finally {
                seat.lock.unlock();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    /**
     * SYSTEM MANAGEMENT
     */

    private void pauseProcessing() {
        paused = true;
        pauseBtn.setEnabled(false);
        resumeBtn.setEnabled(true);
        logEvent("Processing PAUSED");
    }

    private void resumeProcessing() {
        synchronized (pauseLock) {
            paused = false;
            pauseLock.notifyAll();
        }
        pauseBtn.setEnabled(true);
        resumeBtn.setEnabled(false);
        logEvent("Processing RESUMED");
    }

    private void checkPausedState() {
        synchronized (pauseLock) {
            while (paused) {
                try {
                    pauseLock.wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    private void cancelRandomBooking() {
        // Find all booked seats
        List<String> bookedSeats = seatDatabase.entrySet().stream()
                .filter(e -> e.getValue().status == BOOKED)
                .map(Map.Entry::getKey)
                .toList();
        
        if (bookedSeats.isEmpty()) {
            logEvent("No bookings to cancel");
            return;
        }
        
        // Select random booking
        String seatId = bookedSeats.get(ThreadLocalRandom.current().nextInt(bookedSeats.size()));
        Seat seat = seatDatabase.get(seatId);
        
        synchronized (seat) {
            String user = seat.bookedBy;
            seat.status = AVAILABLE;
            seat.bookedBy = null;
            logEvent("CANCELLED: Seat " + seatId + " (was booked by " + user + ")");
            historyArea.append("CANCELLED: " + seatId + "\n");
            updateSeatVisual(seatId, AVAILABLE);
        }
    }

    private void resetSystem() {
        // Reset database
        seatDatabase.replaceAll((k, v) -> new Seat());
        
        // Clear queues and selections
        bookingQueue.clear();
        selectedSeats.clear();
        
        // Reset metrics
        successfulBookings.set(0);
        failedBookings.set(0);
        conflictCount.set(0);
        retryCount.set(0);
        
        // Reset UI
        processingBar.setValue(0);
        processingBar.setString("Ready");
        logArea.setText("");
        historyArea.setText("");
        logEvent("System RESET completed");
    }

    /**
     * UI UPDATES
     */

    private void updateUI() {
        // Update seat colors and status indicators
        seatDatabase.forEach((seatId, seat) -> {
            updateSeatVisual(seatId, seat.status);
        });
        
        // Update queue display
        StringBuilder queueText = new StringBuilder("Pending Requests: " + bookingQueue.size() + "\n");
        bookingQueue.forEach(req -> queueText.append("• ").append(req).append("\n"));
        queueArea.setText(queueText.toString());
        
        // Update statistics
        int total = successfulBookings.get() + failedBookings.get();
        double successRate = total > 0 ? (100.0 * successfulBookings.get() / total) : 0;
        statsLabel.setText(String.format(
            "Bookings: %d ✔ | %d ✘ | Conflicts: %d | Retries: %d | Success Rate: %.1f%%",
            successfulBookings.get(), failedBookings.get(), 
            conflictCount.get(), retryCount.get(), successRate
        ));
    }

    /**
     * Updates visual representation of a seat
     * - Always shows seat ID (e.g., "A1")
     * - Uses color coding for status
     * - Adds tooltips for additional information
     */
    private void updateSeatVisual(String seatId, int status) {
        SwingUtilities.invokeLater(() -> {
            char rowChar = seatId.charAt(0);
            int colNum = Integer.parseInt(seatId.substring(1));
            int row = rowChar - 'A';
            int col = colNum - 1;

            if (row >= 0 && row < ROWS && col >= 0 && col < COLS) {
                JButton btn = seatButtons[row][col];
                
                // Always show seat number
                btn.setText(seatId);
                
                // Set status-specific styling
                switch (status) {
                    case AVAILABLE:
                        btn.setBackground(AVAILABLE_COLOR);
                        btn.setForeground(Color.BLACK);
                        btn.setToolTipText("Available: " + seatId);
                        break;
                    case SELECTED:
                        btn.setBackground(SELECTED_COLOR);
                        btn.setForeground(Color.BLACK);
                        btn.setToolTipText("Selected: " + seatId);
                        break;
                    case BOOKED:
                        btn.setBackground(BOOKED_COLOR);
                        btn.setForeground(Color.WHITE);
                        // Show who booked the seat in tooltip
                        Seat seat = seatDatabase.get(seatId);
                        String bookedBy = (seat != null && seat.bookedBy != null) ? 
                                         seat.bookedBy : "unknown";
                        btn.setToolTipText("Booked by: " + bookedBy);
                        break;
                    case PROCESSING:
                        btn.setBackground(PROCESSING_COLOR);
                        btn.setForeground(Color.BLACK);
                        btn.setToolTipText("Processing: " + seatId);
                        break;
                }
            }
        });
    }

    private void logEvent(String message) {
        SwingUtilities.invokeLater(() -> {
            String timestamp = String.format("[%tT] ", new Date());
            logArea.append(timestamp + message + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    private void setSystemDefaults() {
        lockingModeCombo.setSelectedIndex(0);
        processingBar.setString("Ready");
    }

    /**
     * DATA MODELS
     */

    // Represents a physical seat in the venue
    private static class Seat {
        volatile int status = AVAILABLE;
        volatile String bookedBy = null;
        volatile long version = 0;
        final ReentrantLock lock = new ReentrantLock();
    }

    // Represents a booking request from a user
    private static class BookingRequest {
        final String userId;
        final String seatId;
        int retryCount = 0;
        
        BookingRequest(String userId, String seatId) {
            this.userId = userId;
            this.seatId = seatId;
        }
        
        @Override
        public String toString() {
            return String.format("%s → %s%s", 
                userId, 
                seatId,
                retryCount > 0 ? " (↺" + retryCount + ")" : "");
        }
    }

    /**
     * ENTRY POINT
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TicketBookingSystem system = new TicketBookingSystem();
            system.setVisible(true);
        });
    }
}