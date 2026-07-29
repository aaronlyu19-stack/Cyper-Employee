package cn.caijiajia.hbloandeal.borrow.v1;

import cn.caijiajia.hbloandeal.common.constant.HbloandealConstants;
import cn.caijiajia.listhub.feignclient.ListhubFeignclient;
import cn.caijiajia.loanproduct.common.constant.AccountStatusEnum;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import cn.caijiajia.switchs.starter.core.SwitchContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

import static cn.caijiajia.hbloandeal.common.LogMonitorUtil.HLM_ROUTER_BY_LIST_HUB_ERR;

/**
 * @author wangtingting
 */
@Slf4j
@Service
public class LendDecisionRouteService {

    @Autowired
    private ListhubFeignclient listhubFeignclient;

    @Autowired
    private SwitchContext switchContext;


    /**
     * 从名单平台获取用户轻重
     *
     * @param uid
     * @return
     */
    private AccountStatusEnum hlmFromListHub(String uid, String scene) {
        try {
            String hlmStatus = listhubFeignclient.hlmListByScene(uid, scene);
            if (HbloandealConstants.HEAVY_H.equals(hlmStatus)) {
                return AccountStatusEnum.HEAVY_ASSET;
            } else if (HbloandealConstants.LIGNT_L.equals(hlmStatus)) {
                return AccountStatusEnum.LIGHT_ASSET;
            } else {
                return null;
            }
        } catch (Exception e) {
            loanUseListHubErr(uid);
            throw e;
        }
    }

    /**
     * @param uid
     */
    private void loanUseListHubErr(String uid) {
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("times", 1);
        jsonMap.put("uid", uid);
        MetricsLogger.logJson(HLM_ROUTER_BY_LIST_HUB_ERR, jsonMap);
    }

    /**
     * 调用风控接口，判断当前用户是轻资产还是重资产状态（借款链接使用）
     *
     * @Param: [uid]
     * @return: cn.caijiajia.loanproduct.constant.AccountStatusEnum
     */
    public AccountStatusEnum judgeHeavyOrLight(String uid) {
        if (hlmByUserPlatformSwitch()) {
            return hlmFromListHub(uid, "loan");
        }
        return null;
    }


    /**
     * hlm迁移开关
     *
     * @return
     */
    public Boolean hlmByUserPlatformSwitch() {
        return 1 == switchContext.getSwitch("hlm_by_user_platform_switch", Integer.class, 0);
    }
}
