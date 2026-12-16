package com.yashvendarin.foodiesapi.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection="fodies")
public class Foodentity {
    @Id
    private String id;
    private String imageUrl;
    private String name;
    private String description;
    private double price;
    private String category;

}
