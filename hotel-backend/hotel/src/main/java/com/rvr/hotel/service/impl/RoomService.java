package com.rvr.hotel.service.impl;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.rvr.hotel.dto.Response;
import com.rvr.hotel.dto.RoomDTO;
import com.rvr.hotel.entity.Room;
import com.rvr.hotel.exception.OurException;
import com.rvr.hotel.repo.BookingRepository;
import com.rvr.hotel.repo.RoomRepository;
import com.rvr.hotel.service.FileStorageService; // Imported your new service
import com.rvr.hotel.service.interfac.IRoomService;
import com.rvr.hotel.utils.Utils;

@Service
public class RoomService implements IRoomService {

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private FileStorageService fileStorageService; // Swapped out S3 for local storage

    @Override
    public Response addNewRoom(MultipartFile photo,
                               String roomType,
                               BigDecimal roomPrice,
                               String description) {

        Response response = new Response();

        try {
            // Saves picture onto your computer hard drive and gets the local text link back
            String imageUrl = fileStorageService.saveFile(photo);

            Room room = new Room();
            room.setRoomPhotoUrl(imageUrl);
            room.setRoomType(roomType);
            room.setRoomPrice(roomPrice);
            room.setRoomDescription(description);

            Room savedRoom = roomRepository.save(room);

            RoomDTO roomDTO =
                    Utils.mapRoomEntityToRoomDTO(savedRoom);

            response.setStatusCode(200);
            response.setMessage("successful");
            response.setRoom(roomDTO);

        } catch (IOException e) {
            response.setStatusCode(500);
            response.setMessage("Error saving a room " + e.getMessage());
        }

        return response;
    }

    @Override
    public List<String> getAllRoomTypes() {
        return roomRepository.findDistinctRoomTypes();
    }

    @Override
    public Response getAllRooms() {

        Response response = new Response();

        try {

            List<Room> roomList =
                    roomRepository.findAll(
                            Sort.by(Sort.Direction.DESC, "id"));

            List<RoomDTO> roomDTOList =
                    Utils.mapRoomListEntityToRoomListDTO(roomList);

            response.setStatusCode(200);
            response.setMessage("successful");
            response.setRoomList(roomDTOList);

        } catch (Exception e) {
            response.setStatusCode(500);
            response.setMessage("Error getting all rooms " + e.getMessage());
        }

        return response;
    }

    @Override
    public Response deleteRoom(Long roomId) {

        Response response = new Response();

        try {

            roomRepository.findById(roomId)
                    .orElseThrow(() ->
                            new OurException("Room Not Found"));

            roomRepository.deleteById(roomId);

            response.setStatusCode(200);
            response.setMessage("successful");

        } catch (OurException e) {

            response.setStatusCode(404);
            response.setMessage(e.getMessage());

        } catch (Exception e) {
            response.setStatusCode(500);
            response.setMessage("Error deleting room " + e.getMessage());
        }

        return response;
    }

    @Override
    public Response updateRoom(Long roomId,
                               String description,
                               String roomType,
                               BigDecimal roomPrice,
                               MultipartFile photo) {

        Response response = new Response();

        try {

            String imageUrl = null;

            // Saves new file locally if a replacement picture was provided
            if (photo != null && !photo.isEmpty()) {
                imageUrl = fileStorageService.saveFile(photo);
            }

            Room room = roomRepository.findById(roomId)
                    .orElseThrow(() ->
                            new OurException("Room Not Found"));

            if (roomType != null)
                room.setRoomType(roomType);

            if (roomPrice != null)
                room.setRoomPrice(roomPrice);

            if (description != null)
                room.setRoomDescription(description);

            if (imageUrl != null)
                room.setRoomPhotoUrl(imageUrl);

            Room updatedRoom = roomRepository.save(room);

            RoomDTO roomDTO =
                    Utils.mapRoomEntityToRoomDTO(updatedRoom);

            response.setStatusCode(200);
            response.setMessage("successful");
            response.setRoom(roomDTO);

        } catch (OurException e) {

            response.setStatusCode(404);
            response.setMessage(e.getMessage());

        } catch (IOException e) {
            response.setStatusCode(500);
            response.setMessage("Error updating room " + e.getMessage());
        }

        return response;
    }

    @Override
    public Response getRoomById(Long roomId) {

        Response response = new Response();

        try {

            Room room = roomRepository.findById(roomId)
                    .orElseThrow(() ->
                            new OurException("Room Not Found"));

            RoomDTO roomDTO =
                    Utils.mapRoomEntityToRoomDTOPlusBookings(room);

            response.setStatusCode(200);
            response.setMessage("successful");
            response.setRoom(roomDTO);

        } catch (OurException e) {

            response.setStatusCode(404);
            response.setMessage(e.getMessage());

        } catch (Exception e) {
            response.setStatusCode(500);
            response.setMessage("Error fetching room " + e.getMessage());
        }

        return response;
    }

    @Override
    public Response getAvailableRoomsByDataAndType(
            LocalDate checkInDate,
            LocalDate checkOutDate,
            String roomType) {

        Response response = new Response();

        try {

            List<Room> availableRooms =
                    roomRepository.findAvailableRoomsByDatesAndTypes(
                            checkInDate,
                            checkOutDate,
                            roomType
                    );

            List<RoomDTO> roomDTOList =
                    Utils.mapRoomListEntityToRoomListDTO(availableRooms);

            response.setStatusCode(200);
            response.setMessage("successful");
            response.setRoomList(roomDTOList);

        } catch (Exception e) {
            response.setStatusCode(500);
            response.setMessage("Error finding available rooms " + e.getMessage());
        }

        return response;
    }

    @Override
    public Response getAllAvailableRooms() {

        Response response = new Response();

        try {

            List<Room> roomList =
                    roomRepository.getAllAvailableRooms();

            List<RoomDTO> roomDTOList =
                    Utils.mapRoomListEntityToRoomListDTO(roomList);

            response.setStatusCode(200);
            response.setMessage("successful");
            response.setRoomList(roomDTOList);

        } catch (OurException e) {

            response.setStatusCode(404);
            response.setMessage(e.getMessage());

        } catch (Exception e) {
            response.setStatusCode(500);
            response.setMessage("Error getting available rooms " + e.getMessage());
        }

        return response;
    }
}