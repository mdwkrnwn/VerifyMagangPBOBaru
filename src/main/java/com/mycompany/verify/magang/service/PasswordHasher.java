/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.verify.magang.service;

public interface PasswordHasher {
    String hash(String password);
    boolean cocok(String password, String tersimpan);
}

