/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.verify.magang.dao;

import java.sql.SQLException;

public interface AkunRepository {
    boolean isUsernameDipakai(String username) throws SQLException;
    boolean updatePassword(int userId, String passwordHash) throws SQLException;
}

