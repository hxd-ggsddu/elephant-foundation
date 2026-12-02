package cn.iocoder.yudao.module.system.controller.admin.systeminfo;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.module.system.controller.admin.systeminfo.vo.SystemInfoRespVO;
import cn.iocoder.yudao.module.system.controller.admin.systeminfo.vo.SystemInfoUpdateReqVO;
import cn.iocoder.yudao.module.system.service.systeminfo.SystemInfoService;
import cn.iocoder.yudao.module.system.service.systeminfo.dto.SystemInfoSettings;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 系统信息")
@RestController
@RequestMapping("/system/system-info")
@Validated
public class SystemInfoController {

    @Resource
    private SystemInfoService systemInfoService;

    @GetMapping("/get")
    @Operation(summary = "获取系统信息")
    @PreAuthorize("@ss.hasPermission('system:system-info:query')")
    public CommonResult<SystemInfoRespVO> getSystemInfo() {
        return success(toRespVO(systemInfoService.getSystemInfo()));
    }

    @PutMapping("/update")
    @Operation(summary = "更新系统信息")
    @PreAuthorize("@ss.hasPermission('system:system-info:update')")
    public CommonResult<Boolean> updateSystemInfo(@Valid @RequestBody SystemInfoUpdateReqVO reqVO) {
        systemInfoService.updateSystemInfo(reqVO.getSystemName(), reqVO.getSystemLogo());
        return success(true);
    }

    @GetMapping("/get-public")
    @Operation(summary = "登录页获取公开系统信息")
    @PermitAll
    @TenantIgnore
    public CommonResult<SystemInfoRespVO> getPublicSystemInfo() {
        return success(toRespVO(systemInfoService.getSystemInfo()));
    }

    private SystemInfoRespVO toRespVO(SystemInfoSettings settings) {
        SystemInfoRespVO respVO = new SystemInfoRespVO();
        respVO.setSystemName(settings.getSystemName());
        respVO.setSystemLogo(settings.getSystemLogo());
        return respVO;
    }

}
