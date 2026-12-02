package cn.iocoder.yudao.module.system.controller.admin.systeminfo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Schema(description = "管理后台 - 系统信息 Update Request VO")
@Data
public class SystemInfoUpdateReqVO {

    @Schema(description = "系统名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "Elephant SSO")
    @NotBlank(message = "系统名称不能为空")
    @Size(max = 100, message = "系统名称不能超过 100 个字符")
    private String systemName;

    @Schema(description = "系统图标地址")
    @Size(max = 500, message = "系统图标地址不能超过 500 个字符")
    private String systemLogo;

}
