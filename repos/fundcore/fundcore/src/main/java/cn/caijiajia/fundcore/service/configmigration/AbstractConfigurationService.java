package cn.caijiajia.fundcore.service.configmigration;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;

@Slf4j
public abstract class AbstractConfigurationService{

    @Autowired
    protected Configs configs;

    protected <T> T getComparedConfig(String key,T configNew,T configPlus) {
        if (StringUtils.isBlank(key)) {
            return null;
        }
        if (!configIsMigration(key)) {
            return configPlus;
        }
        if (!compareConfig(configNew, configPlus)) {
            log.warn("配置获取异常，资金配置中心和confplus值不一致,key:{}",key);
            return configPlus;
        }
        return configNew;
    }

    private <T> boolean compareConfig(T configInNew, T configInConfplus) {
        if (null == configInConfplus) {
            return true;
        }
        if (null == configInNew) {
            return false;
        }
        if (!configInNew.getClass().isAssignableFrom(configInConfplus.getClass())) {
            log.warn("新老配置类型不一致：new:{},old:{}",configInNew.getClass().getName(),configInConfplus.getClass().getName());
            return false;
        }
        if (configInNew.getClass().isAssignableFrom(String.class) ||
                configInNew.getClass().isAssignableFrom(Integer.class) ||
                configInNew.getClass().isAssignableFrom(Long.class) ||
                configInNew.getClass().isAssignableFrom(Double.class) ||
                configInNew.getClass().isAssignableFrom(Float.class) ||
                configInNew.getClass().isAssignableFrom(Boolean.class) ||
                configInNew.getClass().isAssignableFrom(BigDecimal.class)) {
            return Objects.equals(configInNew,configInConfplus);
        }
        return complexCompare(configInNew,configInConfplus);
    }

    /**
     * 复杂格式比较，默认不支持，如果需要，子类实现
     * @param configInNew
     * @param configInConfplus
     * @return
     */
    protected <T> boolean complexCompare(T configInNew, T configInConfplus) {
        throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "暂不支持复杂格式的数据结构比较");
    }

    public boolean configIsMigration(String key) {
        Map<String, String> configMigrationFlag = this.configs.getConfigMigrationFlag();
        if (null == configMigrationFlag) {
            return false;
        }
        String keyFlag = configMigrationFlag.get(key);
        return StringUtils.isNotBlank(keyFlag) && Boolean.valueOf(keyFlag);
    }
}
