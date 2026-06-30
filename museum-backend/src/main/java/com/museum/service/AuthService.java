package com.museum.service;

import com.museum.dto.LoginResponse;
import com.museum.entity.Staff;
import com.museum.mapper.StaffMapper;
import com.museum.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private StaffMapper staffMapper;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 用户登录验证
     */
    public LoginResponse login(String account, String password) {
        Staff staff = staffMapper.login(account, password);
        if (staff == null) {
            throw new RuntimeException("账号或密码错误");
        }

        String token = jwtUtil.generateToken(
                staff.get员工工号(),
                staff.get登录账号(),
                staff.get角色(),
                staff.get真实姓名()
        );

        return new LoginResponse(
                token,
                staff.get角色(),
                staff.get真实姓名(),
                staff.get员工工号()
        );
    }
}
