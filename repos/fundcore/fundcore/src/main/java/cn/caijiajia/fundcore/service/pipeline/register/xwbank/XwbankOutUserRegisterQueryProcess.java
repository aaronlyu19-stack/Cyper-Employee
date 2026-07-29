package cn.caijiajia.fundcore.service.pipeline.register.xwbank;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.UserRegisterResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FUND_STANDARD_CREDIT_BEFORE_PERSONALIZED_STATUS;

/**
 * 新网银行用户注册结果查询
 */
@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.CREDIT_BEFORE_PERSONALIZATION)
public class XwbankOutUserRegisterQueryProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private Configs configs;

    @Autowired
    private ConfigurationService configurationService;

    @Autowired
    private CreditInfoService creditInfoService;

    private static final String NO_CREDIT_RECORD = "新网银行用户注册，未查询到授信纪录";


    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String creditApplyNo = lendTransBo.getLendProcess().getCreditApplyNo();
        // 订单号
        String orderNo = lendForm.getStageOrderNo();
        // 用户ID
        String uid = lendForm.getUid();
        // 支持的银行卡
        String bankSupport = lendForm.getBank();

//        // 减轻资方系统压力，给他们一点反应时间，先等待两分钟
//        if (!bfFlowService.checkProcessTimeout(context.getBizSerial(), getName(), 1)) {
//            context.addFact(FUND_STANDARD_CREDIT_BEFORE_PERSONALIZED_STATUS, StatusEnum.PROCESS);
//            return createPausedProcessResult("等待一会再查询用户注册结果");
//        }
        UserRegisterResult result;
        try {
            // 附带增强参数，以区分具体业务
            JSONObject dataJson = new JSONObject();
            dataJson.put(GwParamKeyConstant.BIZ_SERIAL, lendForm.getBizSerial());
            dataJson.put(GwParamKeyConstant.ORDER_NO, orderNo);
            dataJson.put(GwParamKeyConstant.UID, uid);
            dataJson.put(GwParamKeyConstant.BANK, bankSupport);
            dataJson.put(GwParamKeyConstant.CHANNEL, configs.getChannel().get(bankSupport));
            dataJson.put(GwParamKeyConstant.REQUEST_NO, creditApplyNo);
            dataJson.put(GwParamKeyConstant.APPLY_NO, creditApplyNo);
            dataJson.put(GwParamKeyConstant.LINKED_TRANSFER_SEQ, lendTransBo.getTransferSeq());
            dataJson.put(GwParamKeyConstant.MERCHANT_NO, configs.getBankMerchantNoConfig().get(bankSupport));
            dataJson.put(GwParamKeyConstant.TIMESTAMP, String.valueOf(DateUtils.getCurrentTimestamp()));
            dataJson.put(GwParamKeyConstant.LEND_FORM, JSONObject.toJSON(lendForm));
            dataJson.put(GwParamKeyConstant.DATA, lendTransBo.getDataJson());
            dataJson.put(GwParamKeyConstant.LEND_PROCESS_PARAM, lendTransBo.getLendProcess());
            dataJson.put(GwParamKeyConstant.COST_OF_CAPITAL, configurationService.getInterestRateByPeriods(lendForm.getBank(), lendForm.getAssetId(), lendForm.getTotalStage()));
            dataJson.put(GwParamKeyConstant.IMAGE_INFO, null);

            result = fundGatewayAdaptor.sendMsg(bankSupport, TransCodeEnum.USER_REGISTER_QUERY,
                    JSONObject.toJSONString(dataJson), UserRegisterResult.class);
            lendTransBo.getLendProcess().setUserRegisterResult(result);

            if (result == null) {
                context.addFact(FUND_STANDARD_CREDIT_BEFORE_PERSONALIZED_STATUS, StatusEnum.PROCESS);
                return createPausedProcessResult("新网银行用户注册结果返回为空");
            }
            if (result.getStatus() == StatusEnum.PROCESS) {
                context.addFact(FUND_STANDARD_CREDIT_BEFORE_PERSONALIZED_STATUS, StatusEnum.PROCESS);
                return createPausedProcessResult("新网银行用户注册结果返回处理中");
            }
            if (result.getStatus() == StatusEnum.FAIL) {
                log.info("新网银行用户注册返回FAIL, bizSerial:{}", lendTransBo.getBizSerial());
                context.addFact(FUND_STANDARD_CREDIT_BEFORE_PERSONALIZED_STATUS, StatusEnum.FAIL);
                context.addFact(FUND_STANDARD_CREDIT_BEFORE_PERSONALIZED_STATUS, StatusEnum.FAIL);
                // 注册失败，则授信失败
                context.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, StatusEnum.FAIL);
                // 设置授信结果
                CreditApplyResult creditApplyResult = CreditApplyResult.builder()
                        .uid(lendTransBo.getUid()).bank(lendTransBo.getBank())
                        .status(StatusEnum.FAIL)
                        .retMsg(result.getRetMsg())
                        .reason(result.getRetMsg())
                        .build();
                lendTransBo.getLendProcess().setCreditResult(creditApplyResult);
            }
            if (result.getStatus() == StatusEnum.SUCCESS) {
                CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
                if (creditInfo == null) {
                    log.info("新网银行用户注册查询授信记录为空, bizSerial:{}", lendTransBo.getBizSerial());
                    context.addFact(FUND_STANDARD_CREDIT_BEFORE_PERSONALIZED_STATUS, StatusEnum.FAIL);
                    // 注册失败，则授信失败
                    context.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, StatusEnum.FAIL);
                    // 设置授信结果
                    CreditApplyResult creditApplyResult = CreditApplyResult.builder()
                            .uid(lendTransBo.getUid()).bank(lendTransBo.getBank())
                            .status(StatusEnum.FAIL)
                            .retMsg(NO_CREDIT_RECORD)
                            .reason(NO_CREDIT_RECORD)
                            .build();
                    lendTransBo.getLendProcess().setCreditResult(creditApplyResult);
                    return createSuccessProcessResult();
                }
                setCertNo(creditInfo, result);
                context.addFact(FUND_STANDARD_CREDIT_BEFORE_PERSONALIZED_STATUS, StatusEnum.SUCCESS);
            }
            return createSuccessProcessResult();
        } catch (Exception e) {
             log.warn("新网银行用户注册查询异常, uid:{}, orderNo:{}, bizSerial:{}", uid, orderNo, lendTransBo.getBizSerial(), e);
            context.addFact(FUND_STANDARD_CREDIT_BEFORE_PERSONALIZED_STATUS, StatusEnum.PROCESS);
            return createPausedProcessResult("新网银行用户注册查询异常");
        }
    }

    private void setCertNo(CreditInfo creditInfo, UserRegisterResult result) {
        CreditInfoWithBLOBs updateInfo = new CreditInfoWithBLOBs();
        updateInfo.setId(creditInfo.getId());
        updateInfo.setCertNo(result.getOpenId());
        creditInfoService.updateByPrimaryKeySelective(updateInfo);
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
