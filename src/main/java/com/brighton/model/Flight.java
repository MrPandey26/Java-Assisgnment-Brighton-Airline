package com.brighton.model;

public record Flight(String number, String origin, String destination,

                     String departure, String arrival, String aircraft, String status) {}