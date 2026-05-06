package com.example.poject_a.controller;

import com.example.poject_a.entity.Book;
import com.example.poject_a.entity.User;
import com.example.poject_a.resp.UserLoginResp;
import com.example.poject_a.service.BookService;
import com.example.poject_a.service.UserService;
import com.example.poject_a.utils.ApiResponse;
import com.example.poject_a.utils.Constant;
import com.example.poject_a.utils.CopyUtil;
import com.example.poject_a.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private BookService bookService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private RedisTemplate redisTemplate;

    @GetMapping("/User/{id}")
    public User getUserById(@PathVariable Long id){
        return userService.getUserById(id);
    }


    @GetMapping("/UserInfo")//*****具体逻辑可以迁移至service
    public ResponseEntity<ApiResponse<?>> getCurrentUser() {
        // 从 Spring Security Context 中获取当前认证用户的信息
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication instanceof UsernamePasswordAuthenticationToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.error("User not authenticated"));
        }

        String userId = (String) authentication.getPrincipal(); // 获取用户 ID

        Object object = redisTemplate.opsForValue().get(Constant.Redis_User + userId);//redis中获取用户信息
        if(object != null) {
            UserLoginResp resp = CopyUtil.copy(object, UserLoginResp.class);
            return ResponseEntity.ok(ApiResponse.success(resp));
        }

        // 从数据库获取用户信息
        User user = userService.getUserById(Long.valueOf(userId));
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.error("User not found"));
        }
        UserLoginResp resp = CopyUtil.copy(user, UserLoginResp.class);
        return ResponseEntity.ok(ApiResponse.success(user)); // 返回用户信息
    }

    @PostMapping(value = "/updateUserinfo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<UserLoginResp> updateUserinfo(
            @RequestParam("username") String username,
            @RequestParam(value = "avatar", required = false) MultipartFile avatar) {
        // 从 Spring Security Context 获取当前认证用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication instanceof UsernamePasswordAuthenticationToken)) {
            return ApiResponse.authError("User not authenticated");
        }

        // 获取用户ID
        Long userId;
        try {
            userId = Long.valueOf(authentication.getPrincipal().toString());
        } catch (NumberFormatException e) {
            return ApiResponse.authError("Invalid user ID format");
        }

        // 更新用户信息并获取更新后的数据
        UserLoginResp updatedUser;
        try {
            updatedUser = userService.updateUserInfo(userId, username, avatar);
        } catch (Exception e) {
            return ApiResponse.error("Failed to update user info: " + e.getMessage());
        }

        // 返回更新后的用户信息给前端
        return ApiResponse.success(updatedUser);
    }

    @GetMapping("/user/likes")
    public ApiResponse<List<Book>> getUserLikedBooks(@RequestParam("userId") Long userId) {
        if (userId == null) {
            return ApiResponse.error("缺少 userId 参数");
        }

        List<Book> likedBooks = bookService.getLikedBooksByUserId(userId);
        if (likedBooks == null || likedBooks.isEmpty()) {
            return ApiResponse.error("无法预计的错误");
        }

        return ApiResponse.success(likedBooks);
    }



//    @PostMapping("/UserLogIn")
//    public UserLoginResp LogIn(@Valid @RequestBody UserLoginReq userLoginReq){
//        //前后端交互测试用
////        UserLoginResp userLoginResp = (UserLoginResp) authentication.getPrincipal();
////                            String accessToken = JwtUtil.generateToken(String.valueOf(userLoginResp.getId()), JwtUtil.ACCESS_TOKEN_EXPIRATION);
////                            System.out.println("用户登录 生成accessToken："+accessToken);
////                            String refreshToken = JwtUtil.generateToken(String.valueOf(userLoginResp.getId()), JwtUtil.REFRESH_TOKEN_EXPIRATION);
////
////                            // 存储 Refresh Token 到 Redis，使用用户 id 作为 key
////                            redisTemplate.opsForValue().set(userLoginResp.getId().toString(), refreshToken, JwtUtil.REFRESH_TOKEN_EXPIRATION, TimeUnit.MILLISECONDS);
////                            System.out.println("存储refreshToken_id:"+ userLoginResp.getId()+",refreshToken="+ refreshToken);
////
////                            response.setStatus(HttpServletResponse.SC_OK);//200 : ok
////                            response.setContentType("application/json");
////
////                            // 返回用户基本信息***测试用
////                            Map<String, Object> responseData = new HashMap<>();
////                            responseData.put("refreshToken", refreshToken);
////                            responseData.put("accessToken", accessToken);
////                            responseData.put("userid", userLoginResp.getId());
////                            responseData.put("username", userLoginResp.getUsername());
////                            responseData.put("imageUrl", userLoginResp.getProfilePicture());
////                            ApiResponse<Map<String, Object>> apiResponse = ApiResponse.success(responseData);
////                            response.getWriter().write(new ObjectMapper().writeValueAsString(apiResponse));
//        return userService.getUserByEmail(userLoginReq);
//    }
}
