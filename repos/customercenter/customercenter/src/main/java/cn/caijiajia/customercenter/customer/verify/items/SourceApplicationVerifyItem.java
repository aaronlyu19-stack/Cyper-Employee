package cn.caijiajia.customercenter.customer.verify.items;

import cn.caijiajia.customercenter.base.configuration.CommonConfigs;
import cn.caijiajia.customercenter.base.enums.CodeEnum;
import cn.caijiajia.customercenter.base.enums.SceneEnum;
import cn.caijiajia.customercenter.base.util.ExceptionUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 来源系统校验
 *      校验来源系统是否合理，主要用于更新类业务
 *
 * @author 付晓飞
 * @date 2024/5/11 5:12 下午
 */
@Component
public class SourceApplicationVerifyItem {

    @Autowired
    private CommonConfigs commonConfigs;

    /**
     * 校验该场景是否允许该应用调用
     *
     * @param scene 场景
     * @throws CjjClientException 校验未通过时，抛出 CjjClientException
     */
    public void verify(SceneEnum scene) {
        // 1. 获取场景校验数据
        final String sourceApplication = ParameterThreadLocal.getRequester();
        // 2. 获取场景下可操作的来源系统列表
        final Map<String, List<String>> applications = commonConfigs.getSceneEnableOperationApplications();
        // 3. 校验场景下来源系统是否合法
        if (scene != null && applications.containsKey(scene.name())) {
            if (StringUtils.isBlank(sourceApplication)) {
                ExceptionUtil.throwVerifyException(CodeEnum.CCVE_SOURCE_APPLICATION_EMPTY, scene);
            }
            if (!applications.get(scene.name()).contains(sourceApplication)) {
                ExceptionUtil.throwVerifyException(CodeEnum.CCVE_APPLICATION_NOT_SUPPORT_SCENE, scene);
            }
        }
    }

}
