package cn.caijiajia.channelcoreapi.processor.access;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.constants.access.AccessType;
import cn.caijiajia.channelcoreapi.domain.access.AccessBO;
import cn.caijiajia.channelcoreapi.domain.riskbizcore.RiskAccessBO;
import cn.caijiajia.channelcoreapi.service.access.AccessHeavyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 重资产撞库
 *
 * @author 黄士民
 * @date 2024/12/25 11:04
 */
@Service
public class AccessHeavy extends BaseAccessProcess {
    @Autowired
    private AccessHeavyService accessHeavyService;

    @Override
    public ProcessResult process(ProcessContext<AccessContext> processContext, AccessContext accessContext) {

        AccessBO accessBO = accessContext.getAccessBO();
        // 包含了重资产撞库或者轻重一起
        if (AccessType.HEAVY_ACCESS.equals(accessBO.getAccessType())
                || AccessType.AUDIT_CORE.equals(accessBO.getAccessType())) {
            RiskAccessBO auditApiAccessBO = accessHeavyService.accessHeavy(accessBO, accessContext.getAccessConfig());
            accessBO.setRiskAccessBO(auditApiAccessBO);
        }
        return createSuccessProcessResult();
    }


    @Override
    public String getName() {
        return "重资产撞库";
    }
}
