package cn.caijiajia.fundcore.service.standard.creditportrait;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.CreditPortraitResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditPortraitService;
import cn.caijiajia.fundcore.service.fundcore.common.factory.OperatorDataBaseFactory;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author huangshimin
 * @desc ：联合建模 征信准入成功
 * @auth ：majc
 * @date ：2023/9/12
 **/
@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.CREDIT_BEFORE_PERSONALIZATION)
public class FundStandardCreditPortraitSuccessProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private CreditPortraitService creditPortraitService;
    @Autowired
    private OperatorDataBaseFactory operatorDataBaseFactory;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String uid = lendForm.getUid();
        String orderNo = lendForm.getStageOrderNo();
        LendProcessParam resultParam = lendTransBo.getLendProcess();
        CreditPortraitResult result = resultParam.getCreditPortraitResult();
        if (result == null) {
            throw new CjjServerException(ErrorResponse.NOT_SUPPORTED_CODE, ErrorResponse.NOT_SUPPORTED_MSG + "-联合建模准入非成功状态");
        } else if (StatusEnum.SUCCESS == result.getStatus()) {
            log.info("用户准入成功,uid={},orderNo={}", uid, orderNo);
            // 更新授信表状态
            creditPortraitService.updateCreditPortraitDone(result, lendTransBo.getBizSerial(),processContext.getFacts());

            // 人行成功后节点
            operatorDataBaseFactory.findConcreteService(lendTransBo.getBank()).doAfterPortraitQuery(processContext);
            // 授信成功后扩展点
            return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
        } else {
            throw new CjjServerException(ErrorResponse.NOT_SUPPORTED_CODE, ErrorResponse.NOT_SUPPORTED_MSG + "-联合建模准入非成功状态");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
