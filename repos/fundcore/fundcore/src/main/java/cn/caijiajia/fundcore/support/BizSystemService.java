package cn.caijiajia.fundcore.support;

import cn.caijiajia.biz.sys.exec.service.PlanBizSystemTriggerService;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.fundcore.configuration.Configs;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Created by huangshimin on 7/3/23.
 */
@Service
public class BizSystemService {

    @Autowired
    private Configs configs;
    @Autowired
    private PlanBizSystemTriggerService planBizSystemTriggerService;

    public static final String BIZ_KEY_MAP_CONF = "bizKeyMapConf";
    /**
     * 获取1.5key
     *
     * @param bank
     * @param bsKey
     * @return
     */
    public String getBizSystemKey(String bank, String bsKey) {
        String bizKey = null;
        if (configs.getBizFlowGrayConf().containsKey(bank) || configs.getBizFlowGrayConf().containsKey("ALLBANK") || bsKey.startsWith("PF")) {
            bizKey = bsKey.startsWith("PF") ? bsKey : configs.getBizFlowGrayConf().get(BIZ_KEY_MAP_CONF).get(bsKey);
        }
        return bizKey;
    }

    /**
     * 创建1.5业务流
     * @param bank
     * @param bizKey
     * @param bizSerial
     * @param facts
     * @param bo
     * @param <T>
     */
    public <T> void storeSystemPlanV2(String bank, String bizKey, String bizSerial, Map<String, Object> facts, T bo) {
        planBizSystemTriggerService.storeSystemPlanV2(SystemPlanExecBo.builder()
                .bizKey(bizKey)
                .bizSerial(bizSerial)
                .facts(facts)
                .build(), () -> bo);
    }

    /**
     * 同步创建并执行业务流
     * @param bank
     * @param bizKey
     * @param bizSerial
     * @param facts
     * @param bo
     * @param <T>
     * @return
     */
    public <T> BizflowResp<T> dealSystemPlanV2(String bank, String bizKey, String bizSerial, Map<String, Object> facts, T bo) {
        return planBizSystemTriggerService.dealSystemPlanV2(SystemPlanExecBo.builder()
                .bizKey(bizKey)
                .bizSerial(bizSerial)
                .facts(facts)
                .build(), () -> bo).getBizflowResp();
    }

    /**
     * 拉起业务流执行
     * @param bank
     * @param bizKey
     * @param bizSerial
     */
    public void rerunSystemPlanV2(String bank, String bizKey, String bizSerial) {
        planBizSystemTriggerService.rerunSystemPlanV2(bizKey, bizSerial, true);
    }
}
