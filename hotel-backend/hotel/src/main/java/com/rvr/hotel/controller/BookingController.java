package com.rvr.hotel.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rvr.hotel.dto.Response;
import com.rvr.hotel.entity.Booking;
import com.rvr.hotel.service.interfac.IBookingService;

@RestController
@RequestMapping("/bookings")
public class BookingController {

    @Autowired
    private IBookingService bookingService;

    // CREATE BOOKING
    @PostMapping("/book-room/{roomId}/{userId}")
    public ResponseEntity<Response> saveBooking(
            @PathVariable Long roomId,
            @PathVariable Long userId,
            @RequestBody Booking bookingRequest
    ) {

        Response response = bookingService.saveBooking(roomId, userId, bookingRequest);

        return ResponseEntity
                .status(response.getStatusCode())
                .body(response);
    }

    // GET ALL BOOKINGS (ADMIN)
    @GetMapping("/all")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Response> getAllBookings() {

        Response response = bookingService.getAllBookings();

        return ResponseEntity
                .status(response.getStatusCode())
                .body(response);
    }

    // GET BOOKING BY CONFIRMATION CODE
    @GetMapping("/get-by-confirmation-code/{confirmationCode}")
    public ResponseEntity<Response> getBookingByConfirmationCode(
            @PathVariable String confirmationCode
    ) {

        Response response =
                bookingService.findBookingByConfirmationCode(confirmationCode);

        return ResponseEntity
                .status(response.getStatusCode())
                .body(response);
    }

    // CANCEL BOOKING
    @DeleteMapping("/cancel/{bookingId}")
    public ResponseEntity<Response> cancelBooking(
            @PathVariable Long bookingId
    ) {

        Response response = bookingService.cancelBooking(bookingId);

        return ResponseEntity
                .status(response.getStatusCode())
                .body(response);
    }
}