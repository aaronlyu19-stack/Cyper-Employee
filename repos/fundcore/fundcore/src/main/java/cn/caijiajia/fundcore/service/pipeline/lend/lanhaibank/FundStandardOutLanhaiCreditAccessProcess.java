package cn.caijiajia.fundcore.service.pipeline.lend.lanhaibank;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.creditdata.common.resp.UserApplyInfoResp;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.credit.CreditContext;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.RejectPhaseEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.credit.CreditHandlerType;
import cn.caijiajia.fundcore.service.fundcore.credit.handler.CreditInfoHandlerFactory;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 蓝海银行-授信查证
 * desc：借款环节，调用借款申请接口前，调用授信查证接口
 */
@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.CREDIT_BEFORE_PERSONALIZATION)
public class FundStandardOutLanhaiCreditAccessProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private CreditInfoHandlerFactory creditInfoHandlerFactory;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        String bank = lendTransBo.getBank();

        //fundgw接口目前已存在，需要组装成对应的请求结构
        UserApplyInfoResp u = new UserApplyInfoResp();
        u.setIdentificationNo(lendTransBo.getLendForm().getIdNo());

        JSONObject userApplyInfoResp = new JSONObject();
        userApplyInfoResp.put("userApplyInfoResp", JSON.parseObject(JSONObject.toJSONString(u)));

        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.DATA_JSON,userApplyInfoResp);

        JSONObject data = new JSONObject();
        data.put(GwParamKeyConstant.DATA,dataJson);
        data.put(GwParamKeyConstant.BANK, lendTransBo.getBank());
        data.put(GwParamKeyConstant.BIZ_SERIAL, lendTransBo.getBizSerial());

        CreditApplyResult rsp = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.CREDIT_ACCESS,
                JSONObject.toJSONString(data), CreditApplyResult.class);
        if(rsp != null){
            if (StatusEnum.FAIL == rsp.getStatus()){
                context.addFact(DecisionInputConstant.FUND_STANDARD_CREDIT_BEFORE_PERSONALIZED_STATUS, StatusEnum.FAIL);
                // 设置授信结果
                CreditApplyResult creditApplyResult = CreditApplyResult.builder()
                        .uid(lendTransBo.getUid())
                        .bank(lendTransBo.getBank())
                        .applyNo(lendTransBo.getCreditApplyNo())
                        .status(StatusEnum.FAIL)
                        .retMsg(rsp.getRetMsg() != null ? rsp.getRetMsg() : "资方撞库拒绝")
                        .reason(rsp.getRetMsg() != null ? rsp.getRetMsg() : "资方撞库拒绝")
                        .build();
                // 用户ID
                lendTransBo.setRejectPhase(RejectPhaseEnum.CREDIT_FAILED_OUT.name());
                lendTransBo.setInsideReject(false);
                creditInfoHandlerFactory.findCorrectService(CreditHandlerType.CREDIT_FAILED).handler(CreditContext.builder()
                        .fund(lendTransBo.getBank()).uid(lendTransBo.getUid()).assetId(lendTransBo.getAssetId()).lendTransBo(lendTransBo).build());

                lendTransBo.getLendProcess().setCreditResult(creditApplyResult);

                QuotaHandleResult result = QuotaHandleResult.builder()
                        .status(StatusEnum.FAIL)
                        .retMsg(rsp.getRetMsg() != null ? rsp.getRetMsg() : "资方撞库拒绝")
                        .retCode(rsp.getRetCode())
                        .build();
                lendTransBo.getLendProcess().setLendResult(result);

            }else{
                context.addFact(DecisionInputConstant.FUND_STANDARD_CREDIT_BEFORE_PERSONALIZED_STATUS, StatusEnum.SUCCESS);
            }
            return createSuccessProcessResult();
        }
        return createPausedProcessResult("蓝海撞库异常，请重试",true);
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
