package cn.caijiajia.fundcore.service.standard.creditportrait;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.CreditApplyInfoBo;
import cn.caijiajia.fundcore.bo.common.CreditPortraitResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.creditportrait.CommonCreditPortraitService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Optional;

/**
 * @author ：majc
 * @desc ：联合建模 征信准入申请
 * @date ：2023/9/12
 **/
@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.CREDIT_BEFORE_PERSONALIZATION)
public class FundStandardOutCreditPortraitApplyProcess extends AbstractStandardBizFlowProcess<LendTransBo> {


    @Autowired
    private CommonCreditPortraitService commonCreditPortraitService;
    @Autowired
    private RedisSerivce redisSerivce;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();

        // 用户ID
        String uid = lendForm.getUid();
        // 订单号
        String orderNo = lendForm.getStageOrderNo();
        // 支持的银行卡
        String bankSupport = lendForm.getBank();
        Optional.ofNullable(lendTransBo.getApplyCreditPortraitForm()).ifPresent(v -> lendTransBo.getDataJson().put("applyCreditPortraitForm", v));
        String portraitApplyNo = lendTransBo.getLendProcess().getPortraitApplyNo();

        CreditPortraitResult result;
        try {
            String pausedKey = redisSerivce.setBizFlowPausedTime(lendTransBo.getCreditAndLendPausedRedisKey(), lendTransBo.getBank(), context.getBizSerial(), BizSupportEnum.CREDIT_PORTRAIT.name());
            lendTransBo.setCreditAndLendPausedRedisKey(pausedKey);

            CreditApplyInfoBo creditApplyInfo = CreditApplyInfoBo.builder()
                    .uid(uid).orderNo(orderNo).bank(bankSupport).applyNo(portraitApplyNo)
                    .prodCode(lendForm.getAssetId()).dataJson(lendTransBo.getDataJson())
                    .linkedTransferReq(lendTransBo.getTransferSeq())
                    .applyDt(new Date())
                    .lendProcessParam(lendTransBo.getLendProcess())
                    .contractNameList(lendTransBo.getContractNames())
                    .build();

            // 授信申请处理，并返回结果
            result = commonCreditPortraitService.creditPortraitApply(lendForm, creditApplyInfo);

            // 如果返回结果为空，则设置为处理中状态
            if (result == null) {
                result = CreditPortraitResult.builder()
                        .status(StatusEnum.PROCESS)
                        .retCode(Integer.toString(ErrorResponse.RESPONSE_BLANK_CODE))
                        .retMsg(String.format(ErrorResponse.RESPONSE_BLANK_MSG, TransCodeEnum.CREDIT_PORTRAIT_APPLY.getBizName()))
                        .build();
            }

            // 将授信结果存储到上下文中
            lendTransBo.getLendProcess().setCreditPortraitResult(result);
            // 设置输入项，走查询路线
            context.addFact(DecisionInputConstant.CREDIT_PORTRAIT_STATUS,
                    result.getStatus() == StatusEnum.SUCCESS ? StatusEnum.SUCCESS : StatusEnum.PROCESS);

        } catch (Exception e) {
            log.warn("用户授信异常,uid={},orderNo={}", uid, orderNo, e);
            // 设置输入项，走查询分支，确认结果
            context.addFact(DecisionInputConstant.CREDIT_PORTRAIT_STATUS, StatusEnum.PROCESS);
        }

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
