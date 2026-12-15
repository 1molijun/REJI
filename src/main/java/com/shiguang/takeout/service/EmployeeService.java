package com.shiguang.takeout.service;

import com.shiguang.takeout.common.BusinessException;
import com.shiguang.takeout.common.JwtUtil;
import com.shiguang.takeout.common.PasswordValidator;
import com.shiguang.takeout.common.ResultCode;
import com.shiguang.takeout.dto.AdminLoginDTO;
import com.shiguang.takeout.dto.PasswordDTO;
import com.shiguang.takeout.entity.Employee;
import com.shiguang.takeout.mapper.EmployeeMapper;
import com.shiguang.takeout.vo.AdminLoginVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class EmployeeService {

    private static final Logger log = LoggerFactory.getLogger(EmployeeService.class);

    private static final int MAX_FAIL_COUNT = 5;
    private static final long LOCK_WINDOW_MILLIS = 5 * 60 * 1000L;

    private final EmployeeMapper employeeMapper;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    private final ConcurrentHashMap<String, FailInfo> failMap = new ConcurrentHashMap<>();

    public EmployeeService(EmployeeMapper employeeMapper, BCryptPasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.employeeMapper = employeeMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public AdminLoginVO login(AdminLoginDTO dto) {
        String username = dto.getUsername().trim();

        FailInfo failInfo = failMap.get(username);
        if (failInfo != null && failInfo.isLocked()) {
            long remain = (failInfo.firstFailTime + LOCK_WINDOW_MILLIS - System.currentTimeMillis()) / 1000;
            throw new BusinessException("账号已锁定，请" + remain + "秒后再试");
        }

        Employee employee = employeeMapper.getByUsername(username);
        if (employee == null) {
            recordFail(username);
            throw new BusinessException(ResultCode.PASSWORD_ERROR, "账号或密码错误");
        }

        if (!passwordEncoder.matches(dto.getPassword(), employee.getPassword())) {
            recordFail(username);
            throw new BusinessException(ResultCode.PASSWORD_ERROR, "账号或密码错误");
        }

        if (employee.getStatus() != null && employee.getStatus() == 0) {
            throw new BusinessException("该账号已被禁用，请联系管理员");
        }

        failMap.remove(username);

        String token = jwtUtil.createAdminToken(employee.getId(), employee.getUsername(), employee.getName());
        return new AdminLoginVO(token, employee.getId(), employee.getUsername(), employee.getName(), employee.getRole());
    }

    private void recordFail(String username) {
        long now = System.currentTimeMillis();
        FailInfo info = failMap.compute(username, (k, old) -> {
            if (old == null || now - old.firstFailTime > LOCK_WINDOW_MILLIS) {
                return new FailInfo(1, now);
            }
            return new FailInfo(old.count + 1, old.firstFailTime);
        });
        if (info.count >= MAX_FAIL_COUNT) {
            log.warn("账号 {} 在5分钟内登录失败 {} 次，已锁定", username, info.count);
        }
    }

    public Employee getById(Long id) {
        Employee e = employeeMapper.getById(id);
        if (e != null) {
            e.setPassword(null);
        }
        return e;
    }

    /**
     * 带可选条件的列表查询。
     * name 为空不按名字过滤，status 为空不按状态过滤，四种组合都能查。
     * 返回前把密码清掉，不暴露给前端。
     */
    public List<Employee> list(String name, Integer status) {
        List<Employee> list = employeeMapper.list(name, status);
        for (Employee e : list) {
            e.setPassword(null);
        }
        return list;
    }

    /**
     * 批量停用：把给定 id 列表的账号 status 全部改为 0。
     * 空列表直接抛业务异常，避免拼出 update ... where id in () 这种非法 SQL。
     */
    public void batchDisable(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("请选择要停用的账号");
        }
        employeeMapper.batchDisable(ids);
    }

    public void save(Employee employee) {
        if (!StringUtils.hasText(employee.getUsername())) {
            throw new BusinessException("请输入登录账号");
        }
        if (!StringUtils.hasText(employee.getName())) {
            throw new BusinessException("请输入姓名");
        }
        if (employeeMapper.countByUsername(employee.getUsername().trim(), null) > 0) {
            throw new BusinessException("账号已存在，请更换");
        }

        String raw = employee.getPassword();
        if (!StringUtils.hasText(raw)) {
            throw new BusinessException("请输入密码");
        }
        PasswordValidator.validate(raw);

        employee.setUsername(employee.getUsername().trim());
        employee.setPassword(passwordEncoder.encode(raw));
        employee.setRole(StringUtils.hasText(employee.getRole()) ? employee.getRole() : "EMPLOYEE");
        employee.setStatus(employee.getStatus() == null ? 1 : employee.getStatus());

        employeeMapper.insert(employee);
    }

    public void changePassword(Long id, PasswordDTO dto) {
        Employee employee = employeeMapper.getById(id);
        if (employee == null) {
            throw new BusinessException("账号不存在");
        }
        if (!passwordEncoder.matches(dto.getOldPassword(), employee.getPassword())) {
            throw new BusinessException("原密码不正确");
        }
        PasswordValidator.validate(dto.getNewPassword());

        Employee update = new Employee();
        update.setId(id);
        update.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        employeeMapper.update(update);
    }

    private static class FailInfo {
        final int count;
        final long firstFailTime;

        FailInfo(int count, long firstFailTime) {
            this.count = count;
            this.firstFailTime = firstFailTime;
        }

        boolean isLocked() {
            if (count >= MAX_FAIL_COUNT) {
                return System.currentTimeMillis() - firstFailTime < LOCK_WINDOW_MILLIS;
            }
            return false;
        }
    }
}
