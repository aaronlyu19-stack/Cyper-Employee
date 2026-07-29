package cn.caijiajia.fundcore.service.pipeline.lend.lanhaibank;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.creditdata.common.resp.UserApplyInfoResp;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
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
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_BEFORE_PERSONALIZATION)
public class FundStandardOutLanhaiCreditInfoProcess extends AutoNameProcess<LendTransBo> {
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    //不可用
    private static final String VALID_STATUS_0 = "0";
    //可用
    private static final String VALID_STATUS_1 = "1";

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        String bank = lendTransBo.getBank();

        //fundgw接口目前已存在，需要组装成对应的请求结构
        UserApplyInfoResp u = new UserApplyInfoResp();
        u.setIdentificationNo(lendTransBo.getLendForm().getIdNo());

        JSONObject userApplyInfoResp = new JSONObject();
        userApplyInfoResp.put("userApplyInfoResp",JSONObject.parseObject(JSONObject.toJSONString(u)));

        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.DATA_JSON,JSONObject.parseObject(JSONObject.toJSONString(userApplyInfoResp)));

        JSONObject data = new JSONObject();
        data.put(GwParamKeyConstant.DATA,JSONObject.parseObject(JSONObject.toJSONString(dataJson)));

        CreditApplyResult rsp = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.CREDIT_QUERY,
                JSONObject.toJSONString(data), CreditApplyResult.class);

        //场景一：可用状态为0时，借款失败   场景二：可用额度<客户借款金额时，借款失败
        if ((rsp != null && VALID_STATUS_0.equals(rsp.getValidStatus()) ) ||
                (rsp != null && rsp.getAvailLimitAmt() < lendTransBo.getLendForm().getAmount())){
            context.addFact(DecisionInputConstant.FUNDSTANDARD_LEND_PERSONALIZED_STATUS, StatusEnum.FAIL);
            context.addFact(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.FAIL);
            QuotaHandleResult result = QuotaHandleResult.builder()
                    .status(StatusEnum.FAIL)
                    .retMsg(rsp.getRetMsg())
                    .retCode(rsp.getRetCode())
                    .build();
            lendTransBo.getLendProcess().setLendResult(result);
        }else{
            context.addFact(DecisionInputConstant.FUNDSTANDARD_LEND_PERSONALIZED_STATUS, StatusEnum.SUCCESS);
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
