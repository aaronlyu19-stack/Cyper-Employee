package cn.caijiajia.fundcore.service.standard.credit;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.credit.CreditContext;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.credit.CreditHandlerType;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransBizTypeEnum;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransFLowStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.factory.OperatorDataBaseFactory;
import cn.caijiajia.fundcore.service.fundcore.credit.handler.CreditInfoHandlerFactory;
import cn.caijiajia.fundcore.service.standard.AbstractStandardFundFlowControlProcess;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

import static cn.caijiajia.fundcore.bo.config.CreditLimitConfig.CAL_CREDIT_LIMIT;
import static cn.caijiajia.fundcore.bo.config.CreditLimitConfig.HB_CREDIT_LIMIT_BY_RISK;

/**
 * 授信成功结果处理
 *
 * @Author wangjingyuan
 * @Date 2019-04-12 20:09
 * @Version 1.0
 **/
@Slf4j
@Component
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.CREDIT_COMPLETE)
public class FundStandardCreditSuccessProcess extends AbstractStandardFundFlowControlProcess<LendTransBo> {

    @Autowired
    private CreditInfoHandlerFactory creditInfoHandlerFactory;

    @Autowired
    private OperatorDataBaseFactory operatorDataBaseFactory;

    @Autowired
    private CreditInfoService creditInfoService;

    @Override
    protected Pair<FundTransBizTypeEnum, FundTransFLowStatusEnum> flowPhase() {
        return Pair.of(FundTransBizTypeEnum.CREDIT, FundTransFLowStatusEnum.DONE);
    }

    /**
     * 授信结果处理
     *
     * @param context
     * @param lendTransBo
     * @return
     */
    @Override
    public ProcessResult doProcessAction(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String uid = lendForm.getUid();
        String orderNo = lendForm.getStageOrderNo();
        LendProcessParam resultParam = lendTransBo.getLendProcess();
        CreditApplyResult result = resultParam.getCreditResult();
        if (result == null) {
            throw new CjjServerException(ErrorResponse.NOT_SUPPORTED_CODE, ErrorResponse.NOT_SUPPORTED_MSG + "-授信非成功状态");
        } else if (StatusEnum.SUCCESS == result.getStatus()) {
            log.info("用户授信成功,uid={},orderNo={}", uid, orderNo);
            // 使用返回的授信额度或之前计算的额度
            Optional.ofNullable(lendTransBo)
                    .map(LendTransBo::getDataJson)
                    .map(data -> Optional.ofNullable(data.getInteger(HB_CREDIT_LIMIT_BY_RISK))
                            .orElse(data.getInteger(CAL_CREDIT_LIMIT)))
                    .ifPresent(calCreditLimit -> {
                        if (result.getLimitAmt() == null || result.getLimitAmt() == 0) {
                            result.setLimitAmt(calCreditLimit);
                        }
                    });
            // 更新授信表状态
            creditInfoHandlerFactory.findCorrectService(CreditHandlerType.CREDIT_SUCCESS).handler(CreditContext.builder()
                    .fund(lendTransBo.getBank()).uid(lendTransBo.getUid()).assetId(lendTransBo.getAssetId()).lendTransBo(lendTransBo).build());
            // 授信成功后扩展点
            operatorDataBaseFactory.findConcreteService(lendTransBo.getBank()).doAfterCreditSuccess(context);
            // 输入项调用查询，如果有缓存，清除缓存
            creditInfoService.deleteCreditAccountStatusCache(uid, lendTransBo.getBank(),lendTransBo.getAssetId());
            return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
        } else {
            throw new CjjServerException(ErrorResponse.NOT_SUPPORTED_CODE, ErrorResponse.NOT_SUPPORTED_MSG + "-授信非成功状态");
        }
    }



    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
