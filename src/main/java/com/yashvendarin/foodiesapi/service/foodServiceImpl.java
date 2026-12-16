package com.yashvendarin.foodiesapi.service;

import com.yashvendarin.foodiesapi.entity.Foodentity;
import com.yashvendarin.foodiesapi.io.FoodRequest;
import com.yashvendarin.foodiesapi.io.FoodResponse;
import com.yashvendarin.foodiesapi.repository.FoodRepository;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service

public class foodServiceImpl implements Foodservice{
    public  S3Client s3Client;
    private final FoodRepository foodRepository;

    @Value("${aws.s3.bucketname}")
    protected String bucketName ;

    public foodServiceImpl(S3Client s3Client,FoodRepository foodRepository) {
        this.s3Client = s3Client;
        this.foodRepository=foodRepository;
    }


    @Override
    public String uploadFile(MultipartFile file) {
        String filenameExt= file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf(".")+1);
        String key = UUID.randomUUID().toString()+"."+filenameExt;

//        Ye kyun zaroori hai? Socho do users ek sath pizza.jpg naam ki image upload karein —
//        agar tum original filename hi S3 mein store karo, to dusri image pehli ko overwrite kar degi!
//            UUID use karne se har file ka naam unique hoga:universal unique id


        try{
            PutObjectRequest putObjectRequest= PutObjectRequest.builder().
                    bucket(bucketName)
                    .key(key)
                    .acl("public-read")
                    .contentType(file.getContentType()).build();
            PutObjectResponse response = s3Client.putObject(putObjectRequest, RequestBody.fromBytes(file.getBytes()));

            if(response.sdkHttpResponse().isSuccessful()){
                return "https://"+bucketName+".s3.amazonaws.com/"+key;
            }else{
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"file Uplaod failed");
            }
        }catch (IOException ex){
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"An error occured while uploading the file");

        }


    }
//        "S3 ek object storage service hai jo files ko scalably aur durably store karta hai. Maine apne"
//            " food delivery app mein food images S3 pe upload ki hain kyunki database binary fil" +
//            "es store karne ke liye optimized nahi hota — DB mein sirf image ka S3 URL store karta hoon, jo " +
//            "lightweight aur efficient hai. Isse database performance better rehti hai aur images independently sc" +
//            "ale ho sakti hain, chahe backend servers kitne bhi ho."

    @Override
    public FoodResponse addfood(FoodRequest request, MultipartFile file) {
        Foodentity newFoodentity = converttoentity(request);
        String imageUrl = uploadFile(file);
        newFoodentity.setImageUrl(imageUrl);
         newFoodentity = foodRepository.save(newFoodentity);
         return convertToResponse(newFoodentity);

    }

    @Override
    public List<FoodResponse> readfood() {
        List<Foodentity> databaseEntries = foodRepository.findAll();

        return databaseEntries.stream().map(obj ->convertToResponse(obj)).collect(Collectors.toList());
    }

    @Override
    public FoodResponse readFood(String id) {
        Foodentity existingFood = foodRepository.findById(id).orElseThrow(()->new RuntimeException("" +
                "food Not fpund for this id:" +id));
        return convertToResponse(existingFood);
    }

    @Override
    public boolean deleteFile(String Filename) {
        DeleteObjectRequest deleteObjectRequest = DeleteObjectRequest.builder()
                .bucket(bucketName)
                .key(Filename)
                .build();
    s3Client.deleteObject(deleteObjectRequest);
    return true;
    }

    @Override
    public void deleteFood(String id) {
         FoodResponse response = readFood(id);
         String imageUrl = response.getImageUrl();
         String filename = imageUrl.substring(imageUrl.lastIndexOf("/")+1);
         boolean isFileDeleted = deleteFile(filename);

        if (isFileDeleted) {
            foodRepository.deleteById(response.getId());

        }
    }
//    Request DTO ko Foodentity (DB entity) mein convert karta hai
//    Image ko S3 pe upload karke uska URL entity mein set karta hai
//    Entity ko foodRepository.save() se database (MongoDB) mein save karta hai
//    Saved entity ko wapas FoodResponse DTO mein convert karke return karta hai

    private Foodentity converttoentity(FoodRequest request){
        return  Foodentity.builder().name(request.getName())
                .description(request.getDescription())
                .category(request.getCategory())
                .price(request.getPrice())
                .build();
    }
private  FoodResponse convertToResponse(Foodentity entity){
        return FoodResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .category(entity.getCategory())
                .price(entity.getPrice())
                .imageUrl(entity.getImageUrl())
                .build();
}

}
