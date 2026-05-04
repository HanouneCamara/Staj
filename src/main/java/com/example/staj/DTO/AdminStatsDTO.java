package com.example.staj.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AdminStatsDTO {
    private long totalStudents;
    private long totalCompanies;
    private long totalOffers;
    private long totalApplications;
}