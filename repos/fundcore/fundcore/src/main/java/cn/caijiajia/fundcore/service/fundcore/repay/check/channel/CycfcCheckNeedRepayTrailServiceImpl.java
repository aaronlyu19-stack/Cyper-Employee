package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.resource.ResourceMappingTool;
import cn.caijiajia.fundcore.service.fundcore.repay.check.ICheckNeedRepayTrailService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.impl.CommonRepayCheckService;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.payment.common.resp.PaymentContractNoResp;
import cn.caijiajia.payment.feignclient.PaymentFeignClient;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 检验是否需要试算
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.CYCFC)
public class CycfcCheckNeedRepayTrailServiceImpl implements ICheckNeedRepayTrailService {
    @Autowired
    private CommonRepayCheckService commonRepayCheckService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private ResourceMappingTool resourceMappingTool;
    @Autowired
    private PaymentFeignClient paymentFeignClient;
    @Autowired
    private TransLogService transLogService;

    @Override
    public boolean needRepayTrail(RepayTransBo repayTransBo) {
        SparklingStrategyOutBo sparklingStrategyOutBo = repayTransBo.getSparklingStrategyOutBo();
        String repayType = getRepayType(repayTransBo);
        RepayReq repayReq = repayTransBo.getRepayReq();
        JSONObject dataJson = new JSONObject();
        dataJson.put("repayType", getRepayType(repayTransBo));
        dataJson.put("totalWarrentyFee", getTotalWarrentyFee(repayReq));
        dataJson.put("channelInfo", getContractNo(repayReq));
        dataJson.put("cyTransType", getCyTransType(repayReq));
        repayTransBo.setDataJson(dataJson);
        // 需要试算的场景
        List<String> repayTrialScenes = Optional.ofNullable(sparklingStrategyOutBo)
                .map(SparklingStrategyOutBo::getRepayTrialScenes).orElse(null);
        if (CollectionUtils.isEmpty(repayTrialScenes)) {
            return true;
        }

        if (repayType.equals("04")) {
            return true;
        }
        return commonRepayCheckService.isSettleAdvance(repayTransBo)
                && repayTrialScenes.contains(RepayCheckEnum.SETTLE_ADVANCE.name());
    }

    private Integer getTotalWarrentyFee(RepayReq repayReq) {
        try {
            return resourceMappingTool.getWarrantyFeeNew(repayReq.getUid(), repayReq.getOrderNo());
        } catch (Exception e) {
            log.warn("保费获取失败", e);
        }
        return null;
    }

    private PaymentContractNoResp getContractNo(RepayReq repayReq) {
        try {
            List<PaymentContractNoResp> contractNos = paymentFeignClient.getContractNosByCardNo(repayReq.getCardNo());
            if (CollectionUtils.isEmpty(contractNos)) {
                return null;
            }

            for (PaymentContractNoResp contractNoResp : contractNos) {
                if (contractNoResp.getChannel().equals("ALLINPAY") || contractNoResp.getChannel().equals("BAOFOOPAY")) {
                    return contractNoResp;
                }
            }
            return contractNos.get(0);
        } catch (Exception e) {
            log.warn("协议号获取失败", e);
        }
        return null;
    }

    private String getCyTransType(RepayReq repayReq) {
        TransLog transLog = transLogService.findTransLogByBizSerial(repayReq.getBizSerial());
        if (transLog != null) {
            return transLog.getTransType();
        }
        return null;
    }

    private String getRepayType(RepayTransBo repayTransBo) {
        if (commonRepayCheckService.isSettleAdvance(repayTransBo)) {
            return "02";
        }
        List<RepayReq.StagePlanBo> stagePlans = repayTransBo.getRepayReq().getStagePlans();
        RepayReq.StagePlanBo stagePlan = stagePlans.get(0);
        StagePlan queryStagePlan = stagePlanService.getStagePlan(stagePlan.getStageOrderNo(), stagePlan.getStage());
        if (stagePlanService.isOverdue(queryStagePlan)) {
            return "04";
        }
        return "01";
    }

    @Override
    public void dataMarker(RepayTransBo repayTransBo) {
        RepayReq repayReq = repayTransBo.getRepayReq();
        JSONObject dataJson = new JSONObject();
        dataJson.put("repayType", getRepayType(repayTransBo));
        dataJson.put("totalWarrentyFee", getTotalWarrentyFee(repayReq));
        dataJson.put("channelInfo", getContractNo(repayReq));
        dataJson.put("cyTransType", getCyTransType(repayReq));
        repayTransBo.setDataJson(dataJson);

    }
}
