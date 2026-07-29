package cn.caijiajia.fundcore.service.standard.lend.spd;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.LprQueryResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleInfoBo;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.lpr.impl.DefaultLprInfoResolveService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.FeeToMaxUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author admin
 */
@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_BEFORE_PERSONALIZATION)
public class FundStandardOutSpdLendContractSignProcess extends AbstractStandardBizFlowProcess<LendTransBo> {
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private ConfigurationService configurationService;
    @Autowired
    private DefaultLprInfoResolveService defaultLprInfoResolveService;
    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        try {
            LendForm lendForm = lendTransBo.getLendForm();
            // 用户ID
            String uid = lendForm.getUid();
            // 订单号
            String orderNo = lendForm.getStageOrderNo();
            // 支持的银行
            String bank = lendForm.getBank();

            CreditApplyResult creditResult = lendTransBo.getLendProcess().getCreditResult();
            String applyNo = lendTransBo.getLendProcess().getApplyNo();
            Date lendApplyTime = new Date();
            QuotaHandleInfoBo quotaHandleInfoBo = QuotaHandleInfoBo.builder()
                    .applyNo(applyNo)
                    .creditContractNo(creditResult != null ? creditResult.getCreditContractNo() : null)
                    .orderNo(lendForm.getStageOrderNo())
                    .useAmt(lendForm.getAmount()).uid(uid).bank(bank).dataJson(lendTransBo.getDataJson())
                    .entrustDt(lendTransBo.getLendProcess().getEntrustDt())
                    .creditApplyNo(lendTransBo.getLendProcess().getCreditApplyNo())
                    .transferReq(lendTransBo.getTransferSeq())
                    .creditContractInfo(lendTransBo.getCreditContractInfo())
                    .applyDt(lendApplyTime)
                    .lendForm(lendTransBo.getLendForm())
                    .lendProcessParam(lendTransBo.getLendProcess())
                    .build();
            lendTransBo.getLendProcess().setLendApplyTime(lendApplyTime);
            lendTransBo.getLendProcess().setBigAmount(FeeToMaxUtils.change(Double.parseDouble(MoneyUtil.fen2YuanString(lendForm.getAmount()))));
            // 固定年化利率配置
            String interestRate = configurationService.getInterestRateByPeriods(lendForm.getBank(), lendForm.getAssetId(), lendForm.getTotalStage());
            JSONObject dataJson = lendTransBo.getDataJson() == null ? new JSONObject() : lendTransBo.getDataJson();
            dataJson.put(GwParamKeyConstant.COST_OF_CAPITAL, interestRate);
            // LPR浮动费率信息
            LprQueryResult lprResult = defaultLprInfoResolveService.getLprInfoDefault("AIBANK","AIBANK");
            // 基础费率
            String baseRateStr = lprResult.getBaseRate();
            BigDecimal baseRate = new BigDecimal(baseRateStr).multiply(new BigDecimal("100"));
            // 浮动费率
            BigDecimal floatRate = new BigDecimal(interestRate).subtract(baseRate);
            dataJson.put(GwParamKeyConstant.COST_OF_INTERESTRATE, floatRate.multiply(new BigDecimal("100")));
            lendTransBo.setDataJson(dataJson);


            QuotaHandleResult quotaHandleResult = fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.LEND_CONTRACT_SIGN, JSONObject.toJSONString(quotaHandleInfoBo), QuotaHandleResult.class);
            if (quotaHandleResult == null) {
                return createPausedProcessResult("浦发借款合同合成签名异常，请重试",true);
            }
            //保存协议下载编号及表单编号
            if(StatusEnum.SUCCESS.equals(quotaHandleResult.getStatus())){
                lendTransBo.getLendProcess().setContractDownloadUrl(quotaHandleResult.getContractDownloadUrl());
                lendTransBo.getLendProcess().setFormNO(quotaHandleResult.getFormNO());
            }
        } catch (Exception e) {
            log.warn("FundStandardOutSpdLendContractSignProcess,协议签章异常", e);
            return createPausedProcessResult("FundStandardOutSpdLendContractSignProcess,协议签章异常");
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
