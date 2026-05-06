package com.example.poject_a.service.impl;


import com.example.poject_a.dao.UserRepo;
import com.example.poject_a.entity.User;
import com.example.poject_a.exception.BusinessException;
import com.example.poject_a.exception.BusinessExceptionCode;
import com.example.poject_a.req.RegisterReq;
import com.example.poject_a.resp.UserLoginResp;
import com.example.poject_a.service.UserService;
import com.example.poject_a.utils.Constant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class UserServiceImpl implements UserService{

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final Logger LOG = LoggerFactory.getLogger(UserServiceImpl.class);

    private static final String UPLOAD_DIR = "C:\\Users\\16620\\Desktop\\uploads\\";

    @Override
    public User getUserById(Long id){
        return userRepo.findById(id).orElseThrow(RuntimeException::new);
    }

    @Override
    public User getUserByEmail(String email) {
        User user = userRepo.findByEmail(email);
        if(ObjectUtils.isEmpty(user)){
            LOG.info("该邮箱未注册，{}",email);
            throw new BusinessException(BusinessExceptionCode.LOGIN_USER_ERROR);
        }else{
            if (user.getPassword().equals(user.getPassword())){
                //login success
                LOG.info("查询到用户,{}",email);
                return user;
            } else{
                throw new BusinessException(BusinessExceptionCode.PSW_ERROR);
            }
        }
    }

    @Override
    public User getUserByUsername(String username) {
        return userRepo.findByUsername(username);
    }

    @Override
    public Optional<User> findById(Long userId) {
        return userRepo.findById(userId);
    }

    @Override
    public User registerUser(RegisterReq registerReq) {
        // 检查邮箱是否已存在
        if (userRepo.findByEmail(registerReq.getEmail()) != null) {
            LOG.warn("邮箱已注册: {}", registerReq.getEmail());
            throw new RuntimeException("邮箱已被注册");
        }

        User user = new User();
        user.setEmail(registerReq.getEmail());
        user.setPassword(passwordEncoder.encode(registerReq.getPassword())); // BCrypt 加密
        user.setUsername(registerReq.getUsername());
        user.setStatus(0); // 默认状态 0（未激活，可根据业务调整）
        user.setCreateTime(Instant.now()); // 当前时间
        // permissions 默认值待定（可能需要关联默认权限）

        LOG.info("注册新用户: {}", registerReq.getEmail());
        return userRepo.save(user);
    }


    @Override
    public UserLoginResp updateUserInfo(Long userId, String username, MultipartFile avatar) throws IOException {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        boolean hasChanges = false;

        // 检查用户名是否有变化
        if (username != null && !username.trim().isEmpty() && !username.equals(user.getUsername())) {
            user.setUsername(username.trim());
            hasChanges = true;
            LOG.info("用户名更新");
        }

        // 处理头像上传
        if (avatar != null && !avatar.isEmpty()) {
            String fileName = UUID.randomUUID() + "_" + avatar.getOriginalFilename();
            File dest = new File(UPLOAD_DIR + fileName);
            if (!dest.getParentFile().exists()) {
                dest.getParentFile().mkdirs();
            }
            avatar.transferTo(dest);
            user.setProfilePicture("/uploads/" + fileName);
            hasChanges = true;
            LOG.info("头像变化");
        }

        // 只有有变化时才更新
        if (hasChanges) {
            userRepo.save(user);
            // 获取 Redis 中当前的 TTL
            String userKey = Constant.Redis_User + userId;
            Long ttl = redisTemplate.getExpire(userKey, TimeUnit.MILLISECONDS);
            if (ttl != null && ttl > 0) {
                // 更新 Redis 中的用户信息，保留原有 TTL
                redisTemplate.opsForValue().set(userKey, user, ttl, TimeUnit.MILLISECONDS);
                LOG.info("更新 Redis 用户信息，key: {}, TTL: {}ms", userKey, ttl);
            } else {
                // 如果 Redis 中没有该键（可能已过期），按默认时间存储（可选
                LOG.warn("不可预计的错误");
                throw new BusinessException(BusinessExceptionCode.UNPREDICTABLE_ERROR);
            }
        }

        // 构建返回数据
        UserLoginResp resp = new UserLoginResp();
        resp.setId(user.getId());
        resp.setUsername(user.getUsername());
        resp.setProfilePicture(user.getProfilePicture());
        resp.setEmail(user.getEmail());
        resp.setPhone(user.getPhone());
        resp.setBanExpiration(user.getBanExpiration());

        return resp;
    }

//    @Override
//    public UserLoginResp loadUserByUsername(String email) throws UsernameNotFoundException {
//        //security下的表单验证方法实现 ***Have been deserted***
//        User user = userRepo.findByEmail(email);
//        if(ObjectUtils.isEmpty(user)){
//            LOG.info("该邮箱未注册，{}",email);
//            throw new BusinessException(BusinessExceptionCode.LOGIN_USER_ERROR);
//        }else {
//            UserLoginResp resp = CopyUtil.copy(user, UserLoginResp.class);
//            return resp;
//        }
//    }
}
