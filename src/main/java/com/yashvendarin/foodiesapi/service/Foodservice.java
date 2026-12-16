package com.yashvendarin.foodiesapi.service;

import com.yashvendarin.foodiesapi.io.FoodRequest;
import com.yashvendarin.foodiesapi.io.FoodResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface Foodservice {
   String  uploadFile(MultipartFile file);

   FoodResponse addfood(FoodRequest request, MultipartFile file);

   List<FoodResponse> readfood();

   FoodResponse readFood(String id);

   boolean deleteFile(String Filename);

   void deleteFood(String id);

}
