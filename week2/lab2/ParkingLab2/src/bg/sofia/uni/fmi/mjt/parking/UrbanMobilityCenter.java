package bg.sofia.uni.fmi.mjt.parking;

import bg.sofia.uni.fmi.mjt.parking.location.Location;
import bg.sofia.uni.fmi.mjt.parking.sanction.Sanction;
import bg.sofia.uni.fmi.mjt.parking.sanction.TowAway;
import bg.sofia.uni.fmi.mjt.parking.sanction.WheelClamp;
import bg.sofia.uni.fmi.mjt.parking.vehicle.LicensePlate;
import bg.sofia.uni.fmi.mjt.parking.vehicle.Vehicle;
import bg.sofia.uni.fmi.mjt.parking.zone.BlueZone;
import bg.sofia.uni.fmi.mjt.parking.zone.GreenZone;
import bg.sofia.uni.fmi.mjt.parking.zone.ParkingZone;

import java.time.LocalDateTime;
import java.util.Arrays;

public class UrbanMobilityCenter implements ParkingClientAPI, ParkingInspectorAPI {
    private final BlueZone blueZone;
    private final GreenZone greenZone;

    private Payment[] payments;
    private int paymentCount;

    public UrbanMobilityCenter(BlueZone blueZone, GreenZone greenZone){
        this.blueZone = blueZone;
        this.greenZone = greenZone;
        this.payments = new Payment[10];
        this.paymentCount = 0;
    }

    @Override
    public boolean sendSms(String smsNumber, String plate, LocalDateTime moment) {
        if (smsNumber == null || plate == null || moment == null) {
            return false;
        }

        ParkingZone zone = findZoneBySmsNumber(smsNumber);
        if (zone == null) {
            return false;
        }

        LicensePlate licensePlate = LicensePlate.parse(plate);
        if (licensePlate == null) {
            return false;
        }

        ensureCapacity();
        payments[paymentCount] = new Payment(licensePlate, zone, moment);
        paymentCount++;

        return true;
    }

    @Override
    public Sanction inspect(Vehicle vehicle, Location location, LocalDateTime moment) {
        if (vehicle == null || location == null || moment == null) {
            return null;
        }

        ParkingZone zone = findZoneByLocation(location);
        if (zone == null) {
            return null;
        }

        if (hasActivePayment(vehicle.getLicensePlate(), zone, moment)) {
            return null;
        }

        if (zone == blueZone) {
            return new TowAway(vehicle, zone);
        }

        return new WheelClamp(vehicle, zone);
    }

    private ParkingZone findZoneBySmsNumber(String smsNumber) {
        if (blueZone.getSmsNumber().equals(smsNumber)) {
            return blueZone;
        }

        if (greenZone.getSmsNumber().equals(smsNumber)) {
            return greenZone;
        }

        return null;
    }

    private ParkingZone findZoneByLocation(Location location) {
        // BlueZone has priority if both zones contain the location.
        if (blueZone.contains(location)) {
            return blueZone;
        }

        if (greenZone.contains(location)) {
            return greenZone;
        }

        return null;
    }

    private boolean hasActivePayment(LicensePlate plate, ParkingZone zone, LocalDateTime inspectionMoment) {
        if (plate == null) {
            return false;
        }

        for (int i = 0; i < paymentCount; i++) {
            Payment payment = payments[i];

            if (!payment.licensePlate().equals(plate)) {
                continue;
            }

            if (payment.zone() != zone) {
                continue;
            }

            LocalDateTime start = payment.start();
            LocalDateTime end = start.plusHours(1);

            boolean started = !inspectionMoment.isBefore(start);
            boolean notExpired = inspectionMoment.isBefore(end);

            if (started && notExpired) {
                return true;
            }
        }
        return false;
    }

    private void ensureCapacity() {
        if (paymentCount < payments.length) {
            return;
        }
        payments = Arrays.copyOf(payments, payments.length * 2);
    }

    private record Payment(LicensePlate licensePlate, ParkingZone zone, LocalDateTime start) {}
}
