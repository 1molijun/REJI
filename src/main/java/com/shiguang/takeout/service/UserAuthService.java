package com.shiguang.takeout.service;

import com.shiguang.takeout.common.BusinessException;
import com.shiguang.takeout.common.JwtUtil;
import com.shiguang.takeout.dto.UserLoginDTO;
import com.shiguang.takeout.entity.User;
import com.shiguang.takeout.mapper.UserMapper;
import com.shiguang.takeout.vo.UserLoginVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class UserAuthService {

    private static final Logger log = LoggerFactory.getLogger(UserAuthService.class);

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    private final ConcurrentHashMap<String, String> codeCache = new ConcurrentHashMap<>();

    public UserAuthService(UserMapper userMapper, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
    }

    public void sendCode(String phone) {
        if (phone == null || !phone.matches("^1[3-9]\\d{9}$")) {
            throw new BusinessException("手机号格式不正确");
        }

        String code = String.format("%06d", new Random().nextInt(1000000));
        codeCache.put(phone, code);

        log.info("【短信验证码】手机号={} 验证码={}", phone, code);
        System.out.println("========================================");
        System.out.println("  验证码已发送到 " + phone);
        System.out.println("  验证码: " + code);
        System.out.println("========================================");
    }

    public UserLoginVO login(UserLoginDTO dto) {
        String cachedCode = codeCache.get(dto.getPhone());
        if (cachedCode == null) {
            throw new BusinessException("请先获取验证码");
        }
        if (!cachedCode.equals(dto.getCode())) {
            throw new BusinessException("验证码不正确");
        }

        codeCache.remove(dto.getPhone());

        User user = userMapper.getByPhone(dto.getPhone());
        boolean isNew = false;

        if (user == null) {
            user = new User();
            user.setPhone(dto.getPhone());
            user.setName("食光用户" + dto.getPhone().substring(7));
            userMapper.insert(user);
            isNew = true;
        }

        String token = jwtUtil.createUserToken(user.getId());
        return new UserLoginVO(token, user.getId(), user.getPhone(), user.getName(), isNew);
    }

    public User getById(Long id) {
        return userMapper.getById(id);
    }
}
