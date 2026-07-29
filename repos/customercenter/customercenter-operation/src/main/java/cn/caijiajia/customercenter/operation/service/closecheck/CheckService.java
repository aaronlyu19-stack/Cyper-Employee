package cn.caijiajia.customercenter.operation.service.closecheck;

import cn.caijiajia.customercenter.operation.configuration.CustomerCenterOperationConfigs;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

/**
 * 功能描述：校验服务接口
 *
 * @author 刘豪
 * @date 2024/5/24 11:40
 */

@Slf4j
public abstract class CheckService implements CheckServiceInterface {

    @Resource
    protected CustomerCenterOperationConfigs configs;


    /**
     * 检查给定的切换键是否在切换映射中启用。
     *
     * @param toggleKey 需要检查是否启用的切换键。
     * @return 如果切换键存在于映射中且状态为1，则返回true；否则返回false。
     */
    public boolean isEnabled(String toggleKey) {

        if (configs.getToggleMapping() == null) {
            log.info("系统功能开关控制集 - 不存在", toggleKey);
            return false;
        }

        return configs.getToggleMapping().containsKey(toggleKey) && configs.getToggleMapping().get(toggleKey) == 1;
    }

}
