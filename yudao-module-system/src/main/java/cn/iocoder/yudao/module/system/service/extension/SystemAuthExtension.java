package cn.iocoder.yudao.module.system.service.extension;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.system.controller.admin.auth.vo.AuthLoginRespVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface SystemAuthExtension {

    default void onLoginSuccess(AuthLoginRespVO result, HttpServletResponse response) {
    }

    default CommonResult<?> handleLogout(HttpServletRequest request, HttpServletResponse response) {
        return null;
    }

    default CommonResult<?> handleRefreshToken(String refreshToken, HttpServletRequest request,
                                               HttpServletResponse response) {
        return null;
    }

}
