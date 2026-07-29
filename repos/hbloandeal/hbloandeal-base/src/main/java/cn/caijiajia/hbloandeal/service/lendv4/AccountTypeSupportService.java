package cn.caijiajia.hbloandeal.service.lendv4;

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
 * 资产轻重类型服务类
 *
 * @author gyk
 * @date 2024/05/06 17:44
 */
@Slf4j
@Service
public class AccountTypeSupportService {

    @Autowired
    private SwitchContext switchContext;

    @Autowired
    private ListhubFeignclient listhubFeignclient;

    private static final String DEFAULT = "DEFAULT";


    /**
     * 判断业务类型
     *
     * @param uid 用户id
     * @return 业务类型
     */
    public String judgeBusinessType(String uid) {
        //判断本次放款类型
        String accountStatus = DEFAULT;
        AccountStatusEnum accountStatusEnum = judgeHeavyOrLight(uid);
        if (null != accountStatusEnum) {
            if (accountStatusEnum.equals(AccountStatusEnum.HEAVY_ASSET)) {
                accountStatus = AccountStatusEnum.HEAVY_ASSET.name();
            } else if (accountStatusEnum.equals(AccountStatusEnum.LIGHT_ASSET)) {
                accountStatus = AccountStatusEnum.LIGHT_ASSET.name();
            }
        }
        return accountStatus;


    }

    /**
     * 调用风控接口，判断当前用户是轻资产还是重资产状态（借款链接使用）
     *
     * @param uid 用户id
     * @return cn.caijiajia.loanproduct.constant.AccountStatusEnum
     */
    public AccountStatusEnum judgeHeavyOrLight(String uid) {
        if (hlmByUserPlatformSwitch()) {
            return hlmFromListHub(uid, "loan");
        }
        return null;
    }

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
     * hlm迁移开关
     *
     * @return true/false
     */
    public Boolean hlmByUserPlatformSwitch() {
        return 1 == switchContext.getSwitch("hlm_by_user_platform_switch", Integer.class, 0);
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
}
