package com.shiguang.takeout.controller;

import com.shiguang.takeout.common.Result;
import com.shiguang.takeout.entity.Employee;
import com.shiguang.takeout.service.EmployeeService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @PostMapping("/employee")
    public Result<Void> save(@RequestBody Employee employee) {
        employeeService.save(employee);
        return Result.success("账号创建成功", null);
    }

    /** 旧的单数路径，兼容之前任务31的前端调用 */
    @GetMapping("/employee/{id}")
    public Result<Employee> getById(@PathVariable Long id) {
        Employee employee = employeeService.getById(id);
        return Result.success(employee);
    }

    // ==================== 第13周作业：接口开发（二） ====================

    /**
     * 任务1：按编号查账号
     * GET /admin/employees/{id}
     * id 不存在时返回 data=null（不是抛异常）
     */
    @GetMapping("/employees/{id}")
    public Result<Employee> getByIdNew(@PathVariable Long id) {
        Employee employee = employeeService.getById(id);
        return Result.success(employee);
    }

    /**
     * 任务2：带可选条件的列表
     * GET /admin/employees?name=&status=
     * 四种组合都能查：
     *   - name 和 status 都不传 → 查全部
     *   - 只传 name → 按姓名模糊查
     *   - 只传 status → 按状态查
     *   - 两个都传 → 同时过滤
     * name 传空串视为不传，status 传空串视为不传（用 required=false + 手动判空）
     */
    @GetMapping("/employees")
    public Result<List<Employee>> list(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer status) {
        List<Employee> list = employeeService.list(name, status);
        return Result.success(list);
    }

    /**
     * 任务3：批量停用
     * PUT /admin/employees/disable
     * 请求体是 id 数组，如 [1,2,3]
     * 把这些账号的 status 全部改为 0
     */
    @PutMapping("/employees/disable")
    public Result<Void> disable(@RequestBody List<Long> ids) {
        employeeService.batchDisable(ids);
        return Result.success("批量停用成功", null);
    }
}
