package cn.caijiajia.channelcoreapi.processor.access;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.config.AccessConfig;
import cn.caijiajia.channelcoreapi.constants.access.AccessType;
import cn.caijiajia.channelcoreapi.domain.access.AccessBO;
import cn.caijiajia.channelcoreapi.domain.access.LightAccessBO;
import cn.caijiajia.channelcoreapi.service.access.AccessLightService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 轻资产撞库
 *
 * @author 黄士民
 * @date 2024/12/25 11:04
 */
@Service
public class AccessLight extends BaseAccessProcess {

    @Autowired
    private AccessLightService accessLightService;

    /**
     * 轻资产直接调用资金fundcore撞库即可，可能配置多个轻资产
     *
     * @param processContext 业务流上下文
     * @param accessContext  撞库上下文
     * @return ProcessResult
     */
    @Override
    public ProcessResult process(ProcessContext<AccessContext> processContext, AccessContext accessContext) {
        AccessBO accessBO = accessContext.getAccessBO();
        AccessConfig accessConfig = accessContext.getAccessConfig();
        // 包含了轻资产撞库或者轻重一起
        if (AccessType.LIGHT_ACCESS.equals(accessBO.getAccessType())
                || AccessType.AUDIT_CORE.equals(accessBO.getAccessType())) {
            List<LightAccessBO> lightAccessBOList = accessLightService.accessLight(accessBO, accessConfig);
            accessBO.setLightAccessBOS(lightAccessBOList);
        }
        return createSuccessProcessResult();
    }


    @Override
    public String getName() {
        return "轻资产撞库";
    }
}
