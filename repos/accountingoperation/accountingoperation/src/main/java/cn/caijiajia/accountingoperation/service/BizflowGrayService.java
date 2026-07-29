package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.bo.BizFlowVersionUpGrayConfigBo;
import cn.caijiajia.accountingoperation.common.constants.BizFlowKeyEnum;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.biz.sys.exec.service.PlanBizSystemTriggerService;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.bo.BizSystemBo;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.function.Supplier;

/**
 * @author maxinyu
 * @description: bizflow灰度业务类
 * @date 2023-05-08 18:50
 */
@Slf4j
@Service
public class BizflowGrayService {

    @Autowired
    private Configs configs;
    @Autowired
    private PlanBizSystemTriggerService planBizSystemTriggerService;

    /**
     * 1.5版本调用
     * @param bizKey
     * @param bizSerial
     * @param requestParamSupplier
     * @return
     */
    public <T> BizflowResp runBizflowV15(String bizKey, String bizSerial, Supplier<T> requestParamSupplier) {
        log.info("bizflow1.5执行-bizKey:{},bizSerial:{},req:{}", bizKey, bizSerial, JSON.toJSONString(requestParamSupplier));
        SystemPlanExecBo execBo = new SystemPlanExecBo();
        execBo.setBizKey(bizKey);
        execBo.setBizSerial(bizSerial);
        execBo.setFacts(new HashMap<>());
        BizSystemBo bizSystemBo = planBizSystemTriggerService.dealSystemPlanV2(execBo, requestParamSupplier);
        return bizSystemBo.getBizflowResp();
    }

    /**
     * bizflow1.5升级uid灰度逻辑
     * @param uid
     * @param bizFlowKeyEnum
     * @return
     */
    public boolean isGrayUid(String uid, BizFlowKeyEnum bizFlowKeyEnum) {
        List<BizFlowVersionUpGrayConfigBo> grayConfigs = configs.getVersionUpGrayConfigBo();
        BizFlowVersionUpGrayConfigBo config = grayConfigs.stream().filter(f->f.getBizKey().equals(bizFlowKeyEnum.getV15())).findFirst().orElse(null);
        if(config != null) {
            if(config.isOpenSwitch()) {
                return true;
            }

            if(config.getGrayUidList().contains(uid)) {
                return true;
            }

            for (String preUid : config.getGrayUidPrefixList()) {
                if(uid.startsWith(preUid)) {
                    return true;
                }
            }
        }
        return false;
    }

}
