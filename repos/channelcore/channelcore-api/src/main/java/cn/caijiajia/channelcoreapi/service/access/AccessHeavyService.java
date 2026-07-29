package cn.caijiajia.channelcoreapi.service.access;

import cn.caijiajia.channelcoreapi.config.AccessConfig;
import cn.caijiajia.channelcoreapi.domain.access.AccessBO;
import cn.caijiajia.channelcoreapi.domain.riskbizcore.RiskAccessBO;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 重资产撞库
 *
 * @author 黄士民
 * @date 2025/1/6 15:47
 */
@Service("apiAccessHeavyService")
public class AccessHeavyService {

    @Autowired
    private DelegatorFactory delegatorFactory;
    @Autowired
    private AccessService accessService;

    /**
     * 重资产撞库
     *
     * @param accessBO
     * @return
     */
    public RiskAccessBO accessHeavy(AccessBO accessBO, AccessConfig accessConfig) {
        // 撞库用户信息
        accessService.fillAccessUserInfo(accessBO, accessConfig);
        // 撞库风险撞库扩展参数
        accessService.fillRiskAccessExtendData(accessBO);
        // 开始撞库
        return accessService.auditApiAccess(accessBO);
    }
}
