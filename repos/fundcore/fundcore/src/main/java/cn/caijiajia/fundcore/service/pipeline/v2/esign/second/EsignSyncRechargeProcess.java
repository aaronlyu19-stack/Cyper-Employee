package cn.caijiajia.fundcore.service.pipeline.v2.esign.second;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.esign.IEsignRechargeBo;
import cn.caijiajia.fundcore.configuration.ESignConfigs;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.esign.recharge.ESignRechargeService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * esign同步回灌
 *
 * @Author wangjingyuan
 * @Date 2019-08-06 16:33
 * @Version 1.0
 **/
@Slf4j
public class EsignSyncRechargeProcess extends AutoNameProcess<IEsignRechargeBo> {

    @Autowired
    private ESignConfigs eSignConfigs;
    @Autowired
    private ESignRechargeService eSignRechargeService;

    @Override
    protected ProcessResult doProcess(ProcessContext<IEsignRechargeBo> context, IEsignRechargeBo esignRechargeBo) {
        try {
            String bank = esignRechargeBo.getBank();
            BizSupportEnum bankSupport = esignRechargeBo.getBizSupport();

            StringBuilder esignKey = new StringBuilder(bank);
            if (bankSupport != null) {
                esignKey.append(".").append(bankSupport.name());
            }
            // 优先读取阶段回灌合同
            String esignBank = bank;
            if (eSignConfigs.getESignMappings().containsKey(esignKey.toString())) {
                esignBank = esignKey.toString();
            }
            boolean isRechargeOk = eSignRechargeService.recharge(esignRechargeBo.getStageOrderNo(), esignBank, esignRechargeBo.getRechargeDt());
            return isRechargeOk ? next() : pause("协议回灌未完成");
        } catch (Exception e) {
            log.warn("ESign信息同步回灌失败", e);
            return createPausedProcessResult("ESign信息同步回灌失败");
        }
    }
}
