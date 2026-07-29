package cn.caijiajia.fundcore.service.pipeline.lend;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.lend.FundLendOrderReq;
import cn.caijiajia.fundcore.bo.lend.FundLendOrderResp;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 通过fundgw调用资金方接口【创建借钱订单】，然后后续process再根据这个资金方订单号申请放款
 */
@Slf4j
@Component
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_APPLY)
public class FundLendOrderProcess extends AutoNameProcess<LendTransBo> {

    @Resource
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Resource
    private CreditInfoService creditInfoService;

    @Resource
    private ValidationLogService validationLogService;

    @Resource(name = "obtainDataFlowService")
    private IObtainDataService obtainDataService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        try {
            String openId = creditInfoService.obtainFundOpenId(lendTransBo.getCreditInfoCondition());
            ValidationLog validationLog = validationLogService.queryValidationLog(lendTransBo.getUid(), lendTransBo.getLendForm().getDebitCardNo());
            log.info("绑卡信息lendTransBo.getUid=[{}] debitCardNo=[{}] validationLog=[{}]", lendTransBo.getUid(), lendTransBo.getLendForm().getDebitCardNo(), JSONObject.toJSONString(validationLog));
            if (validationLog == null || StringUtils.isBlank(validationLog.getThirdPartyChannel())) {
                log.warn("创建借款订单前，查询绑卡信息失败");
                processContext.addFact(DecisionInputConstant.FACT_FUND_CREATE_ORDER_STATUS, StatusEnum.FAIL);
                return createSuccessProcessResult();
            }

            // 魔方取数：ip/设备信息/app版本等信息
            JSONObject data = obtainDataService.obtainDate(lendTransBo.getBank(), ObtainTypeEnum.FUND_LEND_ORDER_CREATE, lendTransBo);
            log.info("取数结果data=[{}]", data);
            if (data == null || data.isEmpty()) {
                log.warn("获取ip、设备信息、app版本等信息失败");
                processContext.addFact(DecisionInputConstant.FACT_FUND_CREATE_ORDER_STATUS, StatusEnum.FAIL);
                return createSuccessProcessResult();
            }
            if (lendTransBo.getDataJson() == null) {
                lendTransBo.setDataJson(data);
            } else {
                lendTransBo.getDataJson().putAll(data);
            }
            FundLendOrderReq fundLendOrderReq;
            if (lendTransBo.getLendProcess().getFundLendOrderReq() == null) {
                fundLendOrderReq = new FundLendOrderReq();
            } else {
                fundLendOrderReq = lendTransBo.getLendProcess().getFundLendOrderReq();
            }

            LendForm lendForm = lendTransBo.getLendForm();
            fundLendOrderReq.setBankAccountNo(openId).setLendForm(lendForm).setCardIndex(Integer.parseInt(validationLog.getThirdPartyChannel())).setData(data);
            lendTransBo.getLendProcess().setFundLendOrderReq(fundLendOrderReq);
            FundLendOrderResp fundLendOrderResp = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), TransCodeEnum.CREATE_FUND_LEND_ORDER,
                    JSONObject.toJSONString(fundLendOrderReq), FundLendOrderResp.class);

            if (fundLendOrderResp == null || StatusEnum.PROCESS.equals(fundLendOrderResp.getStatus())) {
                processContext.addFact(DecisionInputConstant.FACT_FUND_CREATE_ORDER_STATUS, StatusEnum.PROCESS);
                return createSuccessProcessResult();
            }
            lendTransBo.getLendProcess().setFundLendOrderResp(fundLendOrderResp);
            lendTransBo.getLendProcess().setLoanNo(fundLendOrderResp.getFundOrderNo());
            processContext.addFact(DecisionInputConstant.FACT_FUND_CREATE_ORDER_STATUS, fundLendOrderResp.getStatus());
            return createSuccessProcessResult();
        } catch (Exception ex) {
            log.warn("创建借钱订单时发生异常", ex);
        }
        return createPausedProcessResult("创建借钱订单时发生异常，暂停执行");
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
