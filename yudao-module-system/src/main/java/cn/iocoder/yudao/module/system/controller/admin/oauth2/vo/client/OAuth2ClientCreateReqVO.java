package cn.iocoder.yudao.module.system.controller.admin.oauth2.vo.client;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "管理后台 - OAuth2 客户端创建 Request VO")
public class OAuth2ClientCreateReqVO extends OAuth2ClientSaveReqVO {

    @Override
    @NotBlank(message = "客户端密钥不能为空")
    @Schema(description = "客户端密钥", requiredMode = Schema.RequiredMode.REQUIRED, example = "fan")
    public String getSecret() {
        return super.getSecret();
    }

}
