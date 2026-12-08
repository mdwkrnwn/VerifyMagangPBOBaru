/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.verify.magang.service;

public class Sha256PasswordHasher implements PasswordHasher {
    @Override
    public String hash(String password) {
        return PasswordUtil.hash(password);
    }

    @Override
    public boolean cocok(String password, String tersimpan) {
        return PasswordUtil.cocok(password, tersimpan);
    }
}

