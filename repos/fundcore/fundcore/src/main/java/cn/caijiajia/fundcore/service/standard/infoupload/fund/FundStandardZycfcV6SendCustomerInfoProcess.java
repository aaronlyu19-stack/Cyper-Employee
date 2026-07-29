package cn.caijiajia.fundcore.service.standard.infoupload.fund;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CustomerInfoResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.RejectPhaseEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 发送客户信息
 * TODO 后续建议迁移到标准流程种
 *
 * @author zengxiaojie
 */
@Slf4j
@Service
public class FundStandardZycfcV6SendCustomerInfoProcess extends AbstractStandardBizFlowProcess<LendTransBo> {


    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private BfFlowService bfFlowService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        // 用户ID
        String uid = lendForm.getUid();
        // 订单号
        String orderNo = lendForm.getStageOrderNo();
        // 支持的银行卡
        String bankSupport = lendForm.getBank();
        try {

            // 附带增强参数，以区分具体业务
            JSONObject dataJson = new JSONObject();
            dataJson.put(GwParamKeyConstant.BIZ_SERIAL, lendForm.getBizSerial());
            dataJson.put(GwParamKeyConstant.UID, uid);
            dataJson.put(GwParamKeyConstant.BANK, bankSupport);
            dataJson.put(GwParamKeyConstant.TIMESTAMP, String.valueOf(DateUtils.getCurrentTimestamp()));
            dataJson.put(GwParamKeyConstant.LEND_FORM, JSONObject.toJSON(lendForm));
            dataJson.put(GwParamKeyConstant.DATA, lendTransBo.getDataJson());

            CustomerInfoResult result = fundGatewayAdaptor.sendMsg(bankSupport, TransCodeEnum.CUSTOMER_INFO_MAINTAIN,
                    JSONObject.toJSONString(dataJson), CustomerInfoResult.class);
            if (result == null) {
                return createPausedProcessResult("未获取到客户返回空");
            }
            // 超出时间仍为不存在则确认失败
            if (result.getStatus() == StatusEnum.NOT_EXIST) {
                result.setRetCode(result.getRetCode());
                // 优先使用reason作为错误描述
                result.setRetMsg(Strings.isNullOrEmpty(result.getReason()) ? result.getRetMsg() : result.getReason());

                boolean isOverTimeLimit = bfFlowService.checkCurrentProcessExecuteTime(lendForm.getBizSerial(), getName(), processContext.getFacts(), null);
                if (isOverTimeLimit) {
                    result.setStatus(StatusEnum.FAIL);
                }
            }
            // 设置输入项，成功进入成功路径，失败进入失败路径
            processContext.addFact(DecisionInputConstant.FACT_CUSTOMERINFO_MAINTAIN_STATUS, result.getStatus());
            if (result.getStatus() == StatusEnum.FAIL) {
                processContext.addFact(DecisionInputConstant.FUNDSTANDARD_LEND_PERSONALIZED_STATUS, StatusEnum.FAIL);
                processContext.addFact(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.FAIL);
                QuotaHandleResult quotaHandleResult = QuotaHandleResult.builder()
                        .status(StatusEnum.FAIL).orderNo(orderNo)
                        .retCode(result.getRetCode())
                        .retMsg(result.getRetMsg())
                        .build();
                lendTransBo.getLendProcess().setLendResult(quotaHandleResult);
                // 将返回的客户信息存到上下文中
                lendTransBo.getLendProcess().setCustomerInfoResult(result);
                lendTransBo.setRejectPhase(RejectPhaseEnum.CREDIT_FAILED_OUT.name());
                return createSuccessProcessResult();
            } else if (result.getStatus() == StatusEnum.SUCCESS) {
                // 将返回的客户信息存到上下文中
                lendTransBo.getLendProcess().setCustomerInfoResult(result);
                lendTransBo.getLendProcess().setIdCard(dataJson.getString("idNo"));
                lendTransBo.getLendProcess().setCustName(dataJson.getString("name"));
                return createSuccessProcessResult();
            }

        } catch (Exception e) {
            log.warn(String.format("用户%s的放款订单%s客户维护异常", uid, orderNo), e);
            return createPausedProcessResult("发送客户信息异常");
        }
        return createSuccessProcessResult();

    }


    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
