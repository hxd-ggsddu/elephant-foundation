package cn.iocoder.yudao.module.system.service.systeminfo;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.infra.controller.admin.config.vo.ConfigSaveReqVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.config.ConfigDO;
import cn.iocoder.yudao.module.infra.service.config.ConfigService;
import cn.iocoder.yudao.module.system.service.systeminfo.dto.SystemInfoSettings;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class SystemInfoServiceImpl implements SystemInfoService {

    private static final String CATEGORY = "system-info";
    private static final String SYSTEM_NAME_KEY = "system.info.name";
    private static final String SYSTEM_LOGO_KEY = "system.info.logo";

    @Resource
    private ConfigService configService;

    @Override
    public SystemInfoSettings getSystemInfo() {
        SystemInfoSettings settings = new SystemInfoSettings();
        settings.setSystemName(getConfigValue(SYSTEM_NAME_KEY));
        settings.setSystemLogo(getConfigValue(SYSTEM_LOGO_KEY));
        return settings;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSystemInfo(String systemName, String systemLogo) {
        saveConfig(SYSTEM_NAME_KEY, "系统名称", StrUtil.trim(systemName));
        if (StrUtil.isBlank(systemLogo)) {
            deleteConfig(SYSTEM_LOGO_KEY);
        } else {
            saveConfig(SYSTEM_LOGO_KEY, "系统图标", systemLogo);
        }
    }

    private String getConfigValue(String key) {
        ConfigDO config = configService.getConfigByKey(key);
        return config == null ? null : config.getValue();
    }

    private void saveConfig(String key, String name, String value) {
        ConfigDO existing = configService.getConfigByKey(key);
        ConfigSaveReqVO reqVO = new ConfigSaveReqVO();
        reqVO.setCategory(CATEGORY);
        reqVO.setName(name);
        reqVO.setKey(key);
        reqVO.setValue(value);
        reqVO.setVisible(true);
        reqVO.setRemark("由系统信息模块维护");
        if (existing == null) {
            configService.createConfig(reqVO);
        } else {
            reqVO.setId(existing.getId());
            configService.updateConfig(reqVO);
        }
    }

    private void deleteConfig(String key) {
        ConfigDO existing = configService.getConfigByKey(key);
        if (existing != null) {
            configService.deleteConfig(existing.getId());
        }
    }

}
