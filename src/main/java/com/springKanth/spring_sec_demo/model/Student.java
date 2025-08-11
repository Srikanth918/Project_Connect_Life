package com.springKanth.spring_sec_demo.model;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class Student {
    private int id;
    private String name;
    private String tech;


    public Student(int i, String navin, String java) {
    }
}
