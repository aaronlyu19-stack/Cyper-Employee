package cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.builder.bank;

import cn.caijiajia.fundcore.bo.clearing.ClearingExtraComponentBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.builder.CommonRepaySuccessBuilder;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

/**
 * 新网银行还款成功处理类
 */
@Slf4j
@Service
public class XwbankRepaySuccessBuilder extends CommonRepaySuccessBuilder {

    @Override
    public boolean supportBuild(StageOrder stageOrder) {
        return BankEnum.XWBANK.name().equals(stageOrder.getFund());
    }

    @Override
    protected void setShuheAmount(ClearingExtraComponentBo clearingExtraComponentBo, RepayTransBo repayTransBo, RepayPlanItemBo itemBo) {
        JSONObject dataJson = repayTransBo.getDataJson();
        if (Objects.nonNull(dataJson)
                && Objects.equals(dataJson.getBoolean("isOffRepay"), Boolean.TRUE)) {
            // 线下不设置拓展参数
            return;
        }
        RepayTrialResp repayTrialResp = repayTransBo.getRepayTrialResp();
        if (Objects.isNull(repayTrialResp)) {
            log.info("新网银行二清设置拓展参数失败，试算数据为空，bizSerial:{}", repayTransBo.getBizSerial());
            return;
        }
        Map<String, Object> extraParam = repayTrialResp.getExtraParam();
        if (MapUtils.isEmpty(extraParam)) {
            log.info("新网银行二清设置拓展参数失败，保费数据为空，bizSerial:{}", repayTransBo.getBizSerial());
            return;
        }
        Boolean principalInterestRecharge = (Boolean) extraParam.get("principalInterestRecharge");
        if (Objects.equals(principalInterestRecharge, Boolean.TRUE)) {
            // 本息回灌
            setIfPrincipalInterestRecharge(clearingExtraComponentBo, repayTrialResp.getTrialAmount().intValue(), extraParam);
            return;
        }
        // 新网返回的平台担保费
        int platformGuaranteeFeeAmnt = (int) extraParam.get("platformGuaranteeFeeAmnt");
        // 新网返回的逾期担保费
        int overGuaranteeFeeAmnt = (int) extraParam.get("overGuaranteeFeeAmnt");
        // 保费
        int premium = platformGuaranteeFeeAmnt + overGuaranteeFeeAmnt;
        clearingExtraComponentBo.setBankAmount(repayTrialResp.getTrialAmount().intValue() - premium);
        clearingExtraComponentBo.setRepaidBankAmount(repayTrialResp.getTrialAmount().intValue() - premium);
        clearingExtraComponentBo.setShuheAmount(checkAmount(premium));
        clearingExtraComponentBo.setRepaidShuHeAmount(checkAmount(premium));
    }

    private static void setIfPrincipalInterestRecharge(ClearingExtraComponentBo clearingExtraComponentBo,
                                                       int trialAmount, Map<String, Object> extraParam) {
        // 融担费
        int platformGuaranteeFeeAmnt = (int) extraParam.get("platformGuaranteeFeeAmntPIR");
        // 融担罚费
        int overGuaranteeFeeAmnt = (int) extraParam.get("overGuaranteeFeeAmntPIR");
        // 保费
        int premium = platformGuaranteeFeeAmnt + overGuaranteeFeeAmnt;
        clearingExtraComponentBo.setBankAmount(trialAmount);
        clearingExtraComponentBo.setRepaidBankAmount(trialAmount);
        clearingExtraComponentBo.setShuheAmount(checkAmount(premium));
        clearingExtraComponentBo.setRepaidShuHeAmount(checkAmount(premium));
    }

}
