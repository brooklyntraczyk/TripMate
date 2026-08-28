package com.example.demo.car;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Basic car entity for springboot testing.
 *
 * @author Westly Orr
 */
@Getter
@Setter
@NoArgsConstructor
public class Car {
    private String model; // TODO: not a unique identifier.
    private int numOfWheels;
    private String color;
    private int year;
}
