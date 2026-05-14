package klu.CarRentalSystem.repository;

import java.time.LocalDate;
import java.util.List;

import klu.CarRentalSystem.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByCar_IdAndEndDateGreaterThanEqualAndStartDateLessThanEqual(
            Long carId,
            LocalDate requestedStartDate,
            LocalDate requestedEndDate);

    List<Booking> findByUser_IdOrderByStartDateDesc(Long userId);
}
