package cn.caijiajia.feecalculator.service;

import cn.caijiajia.biz.sys.exec.service.PlanBizSystemTriggerService;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.bo.BizSystemBo;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.feecalculator.common.bo.config.BizFlowVersionUpGrayConfigBo;
import cn.caijiajia.feecalculator.service.constant.BizFlowKeyEnum;
import com.alibaba.fastjson.JSON;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
        execBo.setFacts(null);
        BizSystemBo bizSystemBo = planBizSystemTriggerService.dealSystemPlanV2(execBo, requestParamSupplier);
        return bizSystemBo.getBizflowResp();
    }

    /**
     * bizflow1.5升级uid灰度逻辑
     * @param uid
     * @param bizFlowKeyEnum
     * @return
     */
    @Deprecated
    // FIXME 逻辑错误,禁止使用
    public boolean isGrayUid(String uid, BizFlowKeyEnum bizFlowKeyEnum) {

        List<BizFlowVersionUpGrayConfigBo> grayConfigs = configs.getVersionUpGrayConfigBo();
        BizFlowVersionUpGrayConfigBo config = grayConfigs.stream().filter(f->f.getBizKey().equals(bizFlowKeyEnum.getV15())).findFirst().orElse(null);
        if(config != null) {
            if(config.isOpenSwitch()) {
                return true;
            }

            if(StringUtil.isEmpty(uid)) {
                return false;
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

    /**
     * bizflow1.5升级,版本灰度逻辑
     * @param bizFlowKeyEnum
     * @return
     */
    public boolean isGray(BizFlowKeyEnum bizFlowKeyEnum) {
        List<BizFlowVersionUpGrayConfigBo> grayConfigs = configs.getVersionUpGrayConfigBo();
        BizFlowVersionUpGrayConfigBo config = grayConfigs.stream().filter(f->f.getBizKey().equals(bizFlowKeyEnum.getV15())).findFirst().orElse(null);
        if(config != null) {
            if(config.isOpenSwitch()) {
                return true;
            }
        }
        return false;
    }

}
