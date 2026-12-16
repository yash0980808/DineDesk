package com.yashvendarin.foodiesapi.repository;

import com.yashvendarin.foodiesapi.entity.Foodentity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FoodRepository extends MongoRepository<Foodentity,String> {
}
