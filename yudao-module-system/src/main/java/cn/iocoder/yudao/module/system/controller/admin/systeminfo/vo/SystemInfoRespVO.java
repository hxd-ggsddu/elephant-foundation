package cn.iocoder.yudao.module.system.controller.admin.systeminfo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 系统信息 Response VO")
@Data
public class SystemInfoRespVO {

    @Schema(description = "系统名称", example = "Elephant SSO")
    private String systemName;

    @Schema(description = "系统图标地址")
    private String systemLogo;

}
