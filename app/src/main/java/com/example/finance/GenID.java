package com.example.finance;

import java.util.UUID;

public class GenID {
    public String generateID(){
        return UUID.randomUUID().toString().substring(0, 8);
    }
}
