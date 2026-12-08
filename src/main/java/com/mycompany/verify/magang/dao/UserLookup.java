/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.verify.magang.dao;

import com.mycompany.verify.magang.model.User;
import java.sql.SQLException;
import java.util.Optional;

public interface UserLookup {
    Optional<User> findByUsername(String username) throws SQLException;
}

