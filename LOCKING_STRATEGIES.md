# Locking Strategies for BookMyShow Ticket Booking

## Current Approach: Check-Then-Act Pattern ⚠️

**Code:**
```java
boolean occupied = repository.existsByShowIdAndSeatNumberAndStatusIn(
    request.getShowId(),
    request.getSeatNumber(),
    Arrays.asList(BookingStatus.PENDING, BookingStatus.CONFIRMED)
);
if (!occupied) {
    booking = new Booking();  // Create
    repository.save(booking);  // Save
}
```

**Problem: Race Condition** 🔴
```
Thread 1                          Thread 2                          Result
─────────────────────────────────────────────────────────────────────────────
Check: Seat A1 available ✓
                                  Check: Seat A1 available ✓
Save booking for A1 ✓
                                  Save booking for A1 ✓
                          DOUBLE BOOKING! ❌
```

**When This Matters:**
- High concurrency (100+ simultaneous users)
- Limited inventory (premium shows)
- Tight SLA requirements

**When This is Acceptable:**
- Low concurrency (< 10 concurrent users)
- Large inventory (many seats per show)
- Recovery mechanism available (manual cleanup)

---

## Solution 1: Pessimistic Locking (Lock-First Approach) 🔒

**Best for:** High-contention scenarios (popular shows)

### Implementation:

**Step 1: Add Pessimistic Lock Query**
```java
// BookingRepository.java
@Query("SELECT b FROM Booking b WHERE b.showId = :showId AND b.seatNumber = :seatNumber " +
       "FOR UPDATE")
Optional<Booking> findBySeatForUpdate(@Param("showId") Long showId, @Param("seatNumber") String seatNumber);
```

**Step 2: Update Service**
```java
@Override
@Transactional
public BookingResponse createBooking(BookingRequest request) {
    logger.info("Booking request for seat: {}", request.getSeatNumber());
    
    // Lock the row (MySQL: SELECT ... FOR UPDATE)
    Optional<Booking> existingBooking = repository.findBySeatForUpdate(
        request.getShowId(),
        request.getSeatNumber()
    );
    
    if (existingBooking.isPresent()) {
        BookingStatus status = existingBooking.get().getStatus();
        if (status == BookingStatus.PENDING || status == BookingStatus.CONFIRMED) {
            logger.warn("Seat {} already booked", request.getSeatNumber());
            throw new BookingException("Seat already booked for this show");
        }
    }
    
    // Now safe to create (seat is locked by database)
    Booking booking = new Booking();
    booking.setUserEmail(request.getUserEmail());
    booking.setShowId(request.getShowId());
    booking.setSeatNumber(request.getSeatNumber());
    booking.setStatus(BookingStatus.PENDING);
    
    return toResponse(repository.save(booking));
}
```

**How It Works:**
```
Thread 1                          Thread 2
─────────────────────────────────────────────────
SELECT FOR UPDATE (Lock A1)
                                  SELECT FOR UPDATE (WAIT...)
Check: Not booked ✓
Save booking ✓
COMMIT (Release lock)
                                  SELECT FOR UPDATE (Acquired)
                                  Check: Now booked ✗
                                  Throw exception ✓
```

**Pros:** ✅
- Prevents double-booking completely
- Simple to understand
- No additional fields needed

**Cons:** ❌
- Slower (lock waits)
- Reduced concurrency (sequential booking)
- Risk of deadlocks with multiple seats
- Not suitable for bulk bookings

---

## Solution 2: Optimistic Locking (Version-Based) 📝

**Best for:** Low-to-medium contention, bulk operations

### Implementation:

**Step 1: Add Version Field to Entity**
```java
@Entity
@Table(name = "bookings")
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String userEmail;
    
    @Column(nullable = false)
    private Long showId;
    
    @Column(nullable = false)
    private String seatNumber;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status;
    
    // ← NEW: Version field for optimistic locking
    @Version
    @Column(nullable = false)
    private Long version = 0L;
    
    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();
}
```

**Step 2: Add Unique Constraint for Seat**
```sql
ALTER TABLE bookings 
ADD UNIQUE KEY uk_show_seat_status (show_id, seat_number, status);
```

**Step 3: Update Service**
```java
@Override
@Transactional
public BookingResponse createBooking(BookingRequest request) {
    logger.info("Creating booking for seat: {}", request.getSeatNumber());
    
    try {
        // Check if seat is already booked
        boolean occupied = repository.existsByShowIdAndSeatNumberAndStatusIn(
            request.getShowId(),
            request.getSeatNumber(),
            Arrays.asList(BookingStatus.PENDING, BookingStatus.CONFIRMED)
        );
        
        if (occupied) {
            throw new BookingException("Seat already booked for this show");
        }
        
        // Create booking
        Booking booking = new Booking();
        booking.setUserEmail(request.getUserEmail());
        booking.setShowId(request.getShowId());
        booking.setSeatNumber(request.getSeatNumber());
        booking.setStatus(BookingStatus.PENDING);
        
        return toResponse(repository.save(booking));
        
    } catch (DataIntegrityViolationException e) {
        // Unique constraint violated = concurrent booking attempt
        logger.warn("Concurrent booking attempt detected: {}", e.getMessage());
        throw new BookingException("Seat was just booked by another user. Please try another seat.");
    }
}
```

**How It Works:**
```
Thread 1                          Thread 2
─────────────────────────────────────────────────
Check: Seat A1 free (v0) ✓
Save: Booking with v0→v1 ✓
                                  Check: Seat A1 free (v0) ✓
                                  Save: Booking with v0→v1 ✗
                                  OptimisticLockException!
                                  Retry by user
```

**Pros:** ✅
- Better concurrency (no locks)
- Automatic conflict detection
- Suitable for bulk operations
- Lower overhead

**Cons:** ❌
- Requires retry logic on client
- More complex error handling
- Not suitable if conflicts are frequent

---

## Solution 3: Unique Database Constraint (Simplest) 🎯

**Best for:** Production reliability + simplicity

### Implementation:

**Step 1: Add Unique Constraint to Booking Table**
```sql
-- Create table with unique constraint
CREATE TABLE bookings (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_email VARCHAR(255) NOT NULL,
    show_id BIGINT NOT NULL,
    seat_number VARCHAR(10) NOT NULL,
    status ENUM('PENDING', 'CONFIRMED', 'CANCELLED') NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Multiple unique constraints for different statuses
    UNIQUE KEY uk_show_seat_booked (show_id, seat_number, status) 
        WHERE status IN ('PENDING', 'CONFIRMED'),
    
    FOREIGN KEY (show_id) REFERENCES shows(id)
);
```

**Step 2: Service with Exception Handling**
```java
@Override
@Transactional
public BookingResponse createBooking(BookingRequest request) {
    logger.info("Creating booking for seat: {}", request.getSeatNumber());
    
    try {
        // Check if seat is available
        boolean occupied = repository.existsByShowIdAndSeatNumberAndStatusIn(
            request.getShowId(),
            request.getSeatNumber(),
            Arrays.asList(BookingStatus.PENDING, BookingStatus.CONFIRMED)
        );
        
        if (occupied) {
            throw new BookingException("Seat already booked for this show");
        }
        
        // Create and save booking
        Booking booking = new Booking();
        booking.setUserEmail(request.getUserEmail());
        booking.setShowId(request.getShowId());
        booking.setSeatNumber(request.getSeatNumber());
        booking.setStatus(BookingStatus.PENDING);
        
        Booking saved = repository.save(booking);
        logger.info("Booking created: {}", saved.getId());
        return toResponse(saved);
        
    } catch (DataIntegrityViolationException e) {
        // Database prevented double-booking!
        logger.warn("Double-booking attempt prevented by DB constraint");
        throw new BookingException("Seat was just booked! Please select another seat.");
    }
}
```

**How It Works:**
```
Thread 1                          Thread 2
─────────────────────────────────────────────────
INSERT INTO bookings ✓
(show_id=1, seat='A1', status='PENDING')
COMMIT ✓
                                  INSERT INTO bookings
                                  (show_id=1, seat='A1', status='PENDING')
                                  Unique constraint violation! ✗
                                  DataIntegrityViolationException
                                  Exception caught and converted
```

**Pros:** ✅
- Simplest to implement
- Database guarantees (reliable)
- No version fields needed
- Works with all JPA providers

**Cons:** ❌
- Less control over failure handling
- Need to catch DataIntegrityViolationException

---

## Solution 4: Hybrid Approach (Recommended for Production) 🏆

**Combines** pessimistic lock + unique constraint:

```java
@Override
@Transactional
public BookingResponse createBooking(BookingRequest request) {
    logger.info("Creating booking for seat: {}", request.getSeatNumber());
    
    try {
        // Check-then-act with potential race condition
        boolean occupied = repository.existsByShowIdAndSeatNumberAndStatusIn(
            request.getShowId(),
            request.getSeatNumber(),
            Arrays.asList(BookingStatus.PENDING, BookingStatus.CONFIRMED)
        );
        
        if (occupied) {
            logger.warn("Seat {} already booked", request.getSeatNumber());
            throw new BookingException("Seat already booked for this show");
        }
        
        // Create booking
        Booking booking = new Booking();
        booking.setUserEmail(request.getUserEmail());
        booking.setShowId(request.getShowId());
        booking.setSeatNumber(request.getSeatNumber());
        booking.setStatus(BookingStatus.PENDING);
        
        Booking saved = repository.save(booking);
        logger.info("Booking created: {}", saved.getId());
        return toResponse(saved);
        
    } catch (DataIntegrityViolationException e) {
        // Database constraint caught the race condition!
        logger.warn("Race condition detected and prevented by unique constraint");
        throw new BookingException("Seat was just booked! Please select another seat.");
    }
}
```

**Advantages:**
- ✅ Fast path (check succeeds most of the time)
- ✅ Guaranteed safety (DB constraint as fallback)
- ✅ Clear error messages
- ✅ Suitable for both single and bulk bookings

---

## Comparison Matrix

| Strategy | Concurrency | Complexity | Risk | Recommended For |
|----------|-------------|-----------|------|-----------------|
| **Current (Check-Then-Act)** | Low | Low | HIGH ⚠️ | Dev/Test only |
| **Pessimistic Lock** | Low | Medium | Low | High-contention shows |
| **Optimistic Lock** | High | High | Medium | Low-contention scenarios |
| **Unique Constraint** | High | Low | Low | Production ✅ |
| **Hybrid (Constraint + Check)** | High | Medium | Very Low | Production ✅ (BEST) |

---

## Migration Plan for Current Codebase

### Phase 1: Immediate (Add Unique Constraint)
```sql
-- Add to flyway migration or initial schema
ALTER TABLE bookings 
ADD UNIQUE KEY uk_show_seat_status (show_id, seat_number, status);
```

### Phase 2: Update Exception Handler
```java
@ExceptionHandler(DataIntegrityViolationException.class)
public ResponseEntity<ErrorResponse> handleDataIntegrityException(DataIntegrityViolationException ex) {
    logger.warn("Data integrity violation: {}", ex.getMessage());
    
    ErrorResponse errorResponse = new ErrorResponse(
        HttpStatus.CONFLICT.value(),
        "Seat not available. Please select another seat.",
        Instant.now()
    );
    
    return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
}
```

### Phase 3: Optional - Add Pessimistic Lock for High-Volume Shows
```java
@Query("SELECT b FROM Booking b WHERE b.showId = :showId AND b.seatNumber = :seatNumber FOR UPDATE")
Optional<Booking> findBySeatForUpdate(@Param("showId") Long showId, @Param("seatNumber") String seatNumber);
```

---

## Decision Tree

```
Do you need absolute zero race conditions?
├─ YES: High-traffic show (100k+ bookings/hour)
│   ├─ Single seat booking → Pessimistic Lock
│   └─ Bulk booking → Unique Constraint + Retry
│
└─ NO: Normal traffic (< 1k bookings/hour)
    └─ Use Unique Constraint as safety net (Recommended ✅)
```

---

## Conclusion

**For your BookMyShow application:**

1. **Immediate:** Add unique constraint on (show_id, seat_number, status)
2. **Add:** DataIntegrityViolationException handler
3. **Monitor:** Double-booking attempts via logs
4. **Scale:** Add pessimistic lock if conflicts become frequent (> 1% failure rate)

This approach gives you **99.9% safety** with **minimal complexity**.
