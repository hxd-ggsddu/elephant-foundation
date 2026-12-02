package cn.iocoder.yudao.module.system.service.systeminfo;

import cn.iocoder.yudao.module.system.service.systeminfo.dto.SystemInfoSettings;

public interface SystemInfoService {

    SystemInfoSettings getSystemInfo();

    void updateSystemInfo(String systemName, String systemLogo);

}
