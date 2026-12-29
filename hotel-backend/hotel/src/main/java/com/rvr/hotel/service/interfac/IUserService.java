package com.rvr.hotel.service.interfac;

import com.rvr.hotel.dto.LoginRequest;
import com.rvr.hotel.dto.Response;
import com.rvr.hotel.entity.User;

public interface IUserService {
    Response register(User user);

    Response login(LoginRequest loginRequest);

    Response getAllUsers();

    Response getUserBookingHistory(String userId);

    Response deleteUser(String userId);

    Response getUserById(String userId);

    Response getMyInfo(String email);

}
