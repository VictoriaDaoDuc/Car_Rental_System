package com.example.carrental.datainit;

import com.example.carrental.dto.PersonInfo;
import com.example.carrental.model.*;
import com.example.carrental.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Configuration
@RequiredArgsConstructor
public class InitData implements CommandLineRunner {

    private final OwnerRepository ownerRepository;
    private final CustomerRepository customerRepository;
    private final CarRepository carRepository;
    private final BookingRepository bookingRepository;
    private final PasswordEncoder passwordEncoder;
    private final TransactionRepository transactionRepository;

    @Override
    public void run(String... args) {

        // Create Owner if not exists
        Owner owner = ownerRepository.findByEmail("owner@123.com").orElseGet(() -> {
            Owner o = Owner.builder().name("Alice Johnson").dob(LocalDate.of(1985, 3, 10)).nationalId("OWN123456").phone("555-1234").email("owner@123.com").address("New York City").drivingLicense("DL-OWN-001").wallet(1500.0).password(passwordEncoder.encode("123456")).role("ROLE_OWNER").build();
            return ownerRepository.save(o);
        });

        // Create Customer if not exists
        Customer customer = customerRepository.findByEmail("customer@123.com").orElseGet(() -> {
            Customer c = Customer.builder().name("Bob Smith").dob(LocalDate.of(1990, 7, 22)).nationalId("CUS654321").phone("555-5678").email("customer@123.com").address("Los Angeles").drivingLicense("DL-CUS-002").wallet(800.0).password(passwordEncoder.encode("123456")).role("ROLE_CUSTOMER").build();
            return customerRepository.save(c);
        });

        if (carRepository.count() == 0) {
            List<Car> cars = List.of(Car.builder().licensePlate("NYC-001").name("Toyota Corolla").brand("Toyota").model("Corolla 2020").color("Blue").numberOfSeats(5).productionYear(2020).transmissionType("Automatic").fuelType("Gasoline").mileage(25000.0).fuelConsumption(7.0).basePrice(55.0).reposit(200.0).address("Manhattan, New York").description("Reliable and fuel-efficient sedan").additionalFunctions("Bluetooth, Backup Camera").termsOfUse("No smoking, return with full tank").images("corolla.jpg").owner(owner).status(CarStatus.AVAILABLE).build(),

                    Car.builder().licensePlate("NYC-002").name("Honda Civic").brand("Honda").model("Civic 2021").color("White").numberOfSeats(5).productionYear(2021).transmissionType("Automatic").fuelType("Gasoline").mileage(18000.0).fuelConsumption(6.5).basePrice(60.0).reposit(250.0).address("Brooklyn, New York").description("Sporty and comfortable ride").additionalFunctions("Cruise Control, Apple CarPlay").termsOfUse("No pets allowed").images("civic.jpg").owner(owner).status(CarStatus.AVAILABLE).build(),

                    Car.builder().licensePlate("NYC-003").name("Ford Explorer").brand("Ford").model("Explorer 2019").color("Black").numberOfSeats(7).productionYear(2019).transmissionType("Automatic").fuelType("Diesel").mileage(40000.0).fuelConsumption(9.5).basePrice(80.0).reposit(300.0).address("Queens, New York").description("Spacious SUV for family trips").additionalFunctions("GPS, Sun roof, DVD").termsOfUse("No smoking, No food in cars").images("explorer.jpg").owner(owner).status(CarStatus.AVAILABLE).build(),

                    Car.builder().licensePlate("NYC-004").name("Tesla Model 3").brand("Tesla").model("Model 3 2022").color("Red").numberOfSeats(5).productionYear(2022).transmissionType("Automatic").fuelType("Electric").mileage(12000.0).fuelConsumption(0.0).basePrice(90.0).reposit(400.0).address("Harlem, New York").description("Eco-friendly electric car with autopilot").additionalFunctions("Bluetooth, GPS, USB").termsOfUse("No smoking, No pets").images("model3.jpg").owner(owner).status(CarStatus.AVAILABLE).build(),

                    Car.builder().licensePlate("NYC-005").name("BMW X5").brand("BMW").model("X5 2020").color("Gray").numberOfSeats(5).productionYear(2020).transmissionType("Automatic").fuelType("Gasoline").mileage(30000.0).fuelConsumption(8.5).basePrice(100.0).reposit(500.0).address("SoHo, New York").description("Luxury SUV with premium features").additionalFunctions("Camera, Sun roof, Child seat").termsOfUse("No smoking").images("x5.jpg").owner(owner).status(CarStatus.AVAILABLE).build(),

                    Car.builder().licensePlate("NYC-006").name("Hyundai Elantra").brand("Hyundai").model("Elantra 2018").color("Silver").numberOfSeats(5).productionYear(2018).transmissionType("Manual").fuelType("Gasoline").mileage(50000.0).fuelConsumption(6.8).basePrice(45.0).reposit(150.0).address("Bronx, New York").description("Affordable and reliable compact car").additionalFunctions("Bluetooth, USB").termsOfUse("No food in cars").images("elantra.jpg").owner(owner).status(CarStatus.AVAILABLE).build(),

                    Car.builder().licensePlate("NYC-007").name("Chevrolet Tahoe").brand("Chevrolet").model("Tahoe 2021").color("Dark Green").numberOfSeats(8).productionYear(2021).transmissionType("Automatic").fuelType("Diesel").mileage(22000.0).fuelConsumption(10.0).basePrice(110.0).reposit(600.0).address("Staten Island, New York").description("Powerful SUV for long trips").additionalFunctions("GPS, DVD, Child lock").termsOfUse("No smoking, Other").images("tahoe.jpg").owner(owner).status(CarStatus.AVAILABLE).build(),

                    Car.builder().licensePlate("NYC-008").name("Mazda CX-5").brand("Mazda").model("CX-5 2020").color("Maroon").numberOfSeats(5).productionYear(2020).transmissionType("Automatic").fuelType("Gasoline").mileage(27000.0).fuelConsumption(7.2).basePrice(65.0).reposit(220.0).address("Chelsea, New York").description("Stylish crossover with great handling").additionalFunctions("Bluetooth, Camera, USB").termsOfUse("No pets, No food in cars").images("cx5.jpg").owner(owner).status(CarStatus.AVAILABLE).build(),

                    Car.builder().licensePlate("NYC-009").name("Kia Sportage").brand("Kia").model("Sportage 2019").color("Orange").numberOfSeats(5).productionYear(2019).transmissionType("Automatic").fuelType("Gasoline").mileage(35000.0).fuelConsumption(7.8).basePrice(58.0).reposit(180.0).address("Midtown, New York").description("Compact SUV with modern features").additionalFunctions("GPS, Bluetooth, Child seat").termsOfUse("No smoking").images("sportage.jpg").owner(owner).status(CarStatus.AVAILABLE).build(),

                    Car.builder().licensePlate("NYC-010").name("Audi A4").brand("Audi").model("A4 2022").color("Black").numberOfSeats(5).productionYear(2022).transmissionType("Automatic").fuelType("Gasoline").mileage(10000.0).fuelConsumption(6.2).basePrice(95.0).reposit(450.0).address("Upper East Side, New York").description("Premium sedan with sleek design").additionalFunctions("Bluetooth, GPS, Sun roof").termsOfUse("No smoking, No pets").images("a4.jpg").owner(owner).status(CarStatus.AVAILABLE).build());

            carRepository.saveAll(cars);
        }

        if (bookingRepository.count() == 0) {
            List<Car> cars = carRepository.findAll();
            LocalDateTime now = LocalDateTime.now();

            PersonInfo sampleRenter = PersonInfo.builder()
                    .fullName("Bob Smith")
                    .birthDate(LocalDate.of(1990, 7, 22))
                    .phone("555-5678")
                    .email("renter@sample.com")
                    .nationalId("CUS654321")
                    .drivingLicense("DL-CUS-002")
                    .address("Los Angeles")
                    .build();

            PersonInfo sampleDriver = PersonInfo.builder()
                    .fullName("John Doe")
                    .birthDate(LocalDate.of(1992, 5, 15))
                    .phone("555-9999")
                    .email("driver@sample.com")
                    .nationalId("DRV123456")
                    .drivingLicense("DL-DRV-003")
                    .address("San Francisco")
                    .build();

            List<Booking> bookings = List.of(
                    Booking.builder()
                            .bookingNo("BK001")
                            .customer(customer)
                            .cars(List.of(cars.get(0)))
                            .startDateTime(now.minusDays(5))
                            .endDateTime(now.minusDays(2))
                            .status(BookingStatus.COMPLETED)
                            .paymentMethod("wallet")
                            .renterInfo(sampleRenter)
                            .driverInfo(sampleDriver)
                            .build(),

                    Booking.builder()
                            .bookingNo("BK002")
                            .customer(customer)
                            .cars(List.of(cars.get(1)))
                            .startDateTime(now.minusDays(3))
                            .endDateTime(now.plusDays(1))
                            .status(BookingStatus.IN_PROGRESS)
                            .paymentMethod("wallet")
                            .renterInfo(sampleRenter)
                            .driverInfo(sampleDriver)
                            .build(),

                    Booking.builder()
                            .bookingNo("BK003")
                            .customer(customer)
                            .cars(List.of(cars.get(2)))
                            .startDateTime(now.plusDays(2))
                            .endDateTime(now.plusDays(5))
                            .status(BookingStatus.CONFIRMED)
                            .paymentMethod("wallet")
                            .renterInfo(sampleRenter)
                            .driverInfo(sampleDriver)
                            .build(),

                    Booking.builder()
                            .bookingNo("BK004")
                            .customer(customer)
                            .cars(List.of(cars.get(3)))
                            .startDateTime(now.plusDays(3))
                            .endDateTime(now.plusDays(6))
                            .status(BookingStatus.PENDING_DEPOSIT)
                            .paymentMethod("bank_transfer")
                            .renterInfo(sampleRenter)
                            .driverInfo(sampleDriver)
                            .build(),

                    Booking.builder()
                            .bookingNo("BK005")
                            .customer(customer)
                            .cars(List.of(cars.get(4)))
                            .startDateTime(now.plusDays(4))
                            .endDateTime(now.plusDays(7))
                            .status(BookingStatus.PENDING_PAYMENT)
                            .paymentMethod("cash")
                            .renterInfo(sampleRenter)
                            .driverInfo(sampleDriver)
                            .build(),

                    Booking.builder()
                            .bookingNo("BK006")
                            .customer(customer)
                            .cars(List.of(cars.get(5)))
                            .startDateTime(now.minusDays(10))
                            .endDateTime(now.minusDays(7))
                            .status(BookingStatus.CANCELLED)
                            .paymentMethod("wallet")
                            .renterInfo(sampleRenter)
                            .driverInfo(sampleDriver)
                            .build(),

                    Booking.builder()
                            .bookingNo("BK007")
                            .customer(customer)
                            .cars(List.of(cars.get(6)))
                            .startDateTime(now.plusDays(1))
                            .endDateTime(now.plusDays(4))
                            .status(BookingStatus.IN_PROGRESS)
                            .paymentMethod("wallet")
                            .renterInfo(sampleRenter)
                            .driverInfo(sampleDriver)
                            .build()
            );

            bookingRepository.saveAll(bookings);

            bookings.forEach(b -> {
                b.getCars().forEach(c -> {
                    c.setStatus(CarStatus.BOOKED);
                    carRepository.save(c);
                });
            });
        }
        createSampleTransactions(owner, customer, carRepository.findAll());
    }
    private void createSampleTransactions(Owner owner, Customer customer, List<Car> cars) {
        if (transactionRepository.count() == 0) {

            Long ownerId = owner.getId();
            Long customerId = customer.getId();

            List<Transaction> transactions = List.of(
                    Transaction.builder()
                            .userId(customerId)
                            .userRole(customer.getRole())
                            .amount(500.0)
                            .transactionType(TransactionType.TOP_UP)
                            .bookingNo(null)
                            .carName(null)
                            .createdAt(LocalDateTime.now().minusDays(15))
                            .build(),

                    Transaction.builder()
                            .userId(customerId)
                            .userRole(customer.getRole())
                            .amount(-200.0)
                            .transactionType(TransactionType.PAY_DEPOSIT)
                            .bookingNo("BK001")
                            .carName(cars.get(0).getName())
                            .createdAt(LocalDateTime.now().minusDays(5))
                            .build(),

                    Transaction.builder()
                            .userId(customerId)
                            .userRole(customer.getRole())
                            .amount(-300.0)
                            .transactionType(TransactionType.OFFSET_FINAL_PAYMENT)
                            .bookingNo("BK001")
                            .carName(cars.get(0).getName())
                            .createdAt(LocalDateTime.now().minusDays(2))
                            .build(),

                    Transaction.builder()
                            .userId(customerId)
                            .userRole(customer.getRole())
                            .amount(200.0)
                            .transactionType(TransactionType.REFUND_DEPOSIT)
                            .bookingNo("BK006") // Booking bị HỦY
                            .carName(cars.get(5).getName())
                            .createdAt(LocalDateTime.now().minusDays(6))
                            .build(),

                    // 2. Giao dịch của Owner (Rút tiền, Nhận cọc)
                    Transaction.builder()
                            .userId(ownerId)
                            .userRole(owner.getRole())
                            .amount(200.0)
                            .transactionType(TransactionType.RECEIVE_DEPOSIT)
                            .bookingNo("BK001")
                            .carName(cars.get(0).getName())
                            .createdAt(LocalDateTime.now().minusDays(5).plusMinutes(10))
                            .build(),

                    Transaction.builder()
                            .userId(ownerId)
                            .userRole(owner.getRole())
                            .amount(300.0)
                            .transactionType(TransactionType.OFFSET_FINAL_PAYMENT)
                            .bookingNo("BK001")
                            .carName(cars.get(0).getName())
                            .createdAt(LocalDateTime.now().minusDays(2).plusMinutes(10))
                            .build(),

                    Transaction.builder()
                            .userId(ownerId)
                            .userRole(owner.getRole())
                            .amount(-1000.0)
                            .transactionType(TransactionType.WITHDRAW)
                            .bookingNo(null)
                            .carName(null)
                            .createdAt(LocalDateTime.now().minusDays(1))
                            .build()
            );
            transactionRepository.saveAll(transactions);
            System.out.println("✅ Sample transactions initialized.");
        }
    }
}
