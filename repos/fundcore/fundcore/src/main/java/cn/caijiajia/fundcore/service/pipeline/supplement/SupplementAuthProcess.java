package cn.caijiajia.fundcore.service.pipeline.supplement;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 补件认证
 */
@Slf4j
@Component
public class SupplementAuthProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private Configs configs;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context
            , LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        // 支持的银行
        String bankSupport = lendForm.getBank();
        // 用户ID
        String uid = lendForm.getUid();
        // 订单号
        String orderNo = lendForm.getStageOrderNo();
        String reqNo = "RN_"+sequenceUtil.getSeqNo(bankSupport, BizSupportEnum.CREDIT);
        lendTransBo.getDataJson().put("retryRealNameNo", reqNo);
        CreditApplyResult result;
        try {
            JSONObject dataJson = new JSONObject();
            dataJson.put(GwParamKeyConstant.BANK, bankSupport);
            dataJson.put(GwParamKeyConstant.CHANNEL, configs.getChannel().get(bankSupport));
            dataJson.put(GwParamKeyConstant.MERCHANT_NO, configs.getBankMerchantNoConfig().get(bankSupport));
            dataJson.put(GwParamKeyConstant.LEND_PROCESS_PARAM, lendTransBo.getLendProcess());
            dataJson.put(GwParamKeyConstant.LEND_FORM, lendTransBo.getLendForm());
            dataJson.put(GwParamKeyConstant.APPLY_NO, reqNo);
            dataJson.put(GwParamKeyConstant.DATA, lendTransBo.getDataJson());
            // 通过网关进行授信申请
            result = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), TransCodeEnum.SUPPLE_AUTH,
                    JSONObject.toJSONString(dataJson), CreditApplyResult.class);
            if (result == null) {
                return pause();
            }
            context.addFact(DecisionInputConstant.FACT_SUPPLEMENT_STATUS, StatusEnum.PROCESS);

            if (result.getStatus() == StatusEnum.SUCCESS
                    || result.getStatus() == StatusEnum.FAIL) {
                // 将授信结果存储到上下文中
                lendTransBo.getLendProcess().setCreditResult(result);

                // 设置输入项，进入成功或失败路线
                context.addFact(DecisionInputConstant.FACT_SUPPLEMENT_STATUS, result.getStatus());
            }

        } catch (CjjClientException ex) {
            log.warn(String.format("用户%s的放款订单%s补单异常", uid, orderNo), ex);
            return pause();
        } catch (Exception e) {
            log.warn(String.format("用户%s的放款订单%s补单异常", uid, orderNo), e);
            return pause();
        }
        return next();
    }
}
