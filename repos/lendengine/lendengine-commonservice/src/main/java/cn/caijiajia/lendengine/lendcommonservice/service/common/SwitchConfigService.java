package cn.caijiajia.lendengine.lendcommonservice.service.common;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.lendcommonservice.configuration.LcConfigs;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author: 黄昊
 * @date: 2025/2/20 2:59 PM
 * 开关相关配置处理类
 */
@Service
@Slf4j
public class SwitchConfigService {

    /**
     * TT额度节点校验逻辑下线
     */
    public static final String TT_CHECK_OFFLINE = "TT_CHECK_OFFLINE";

    /**
     * 额度小于500校验
     */
    public static final String LIMIT_LESS_500 = "MIN_LIMIT_CHECK";

    /**
     * 资方可用额度取策略输出开关key
     */
    public static final String STAGE_BOUND_FILTER = "STAGE_BOUND_FILTER";

    /**
     * 分期上下限改从策略获取开关key
     */
    public static final String STAGE_UPPER_LOWER_LIMIT = "STAGE_UPPER_LOWER_LIMIT";

    /**
     * 轻资产预借款借款上下限取值开关
     */
    public static final String PRE_LOAN_UPPER_LIMIT = "PRE_LOAN_UPPER_LIMIT";

    @Autowired
    private LcConfigs lcConfigs;

    /**
     * lendMatch 额度校验优化开关
     *
     * @param key 优化场景key
     * @param uid 用户id
     * @return true/false
     */
    public boolean lendMatchLimitSwitch(String key, String uid) {
        boolean switchResult = false;
        String currUid = ParameterThreadLocal.getUid();
        try {
            // 防止公参中没有uid，开关灰度获取为空
            if (StringUtils.isBlank(currUid)) {
                ParameterThreadLocal.setUid(uid);
            }
            switchResult = BooleanUtils.isTrue(lcConfigs.getLendMatchLimitSwitch().get(key));
        } catch (Exception e) {
            LELog.error(log, e, () -> LogPayLoad.of("lendMatch额度校验优化开关异常", key));
        } finally {
            // 将公参中uid还原回去，防止参数覆盖
            ParameterThreadLocal.setUid(currUid);
        }
        return switchResult;
    }


    /**
     * lendMatchV2 接口代码优化开关
     *
     * @return true 走新代码/false 走老逻辑
     */
    public boolean lendMatchCodeRebuildSwitch() {
        return 1 == lcConfigs.getLendMatchV2CodeRebuildSwitch();
    }

}
