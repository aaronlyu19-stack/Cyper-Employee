package cn.caijiajia.fundcore.service.pipeline.insurancepolicy;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.common.InsurancePolicyNmSyncInfoBo;
import cn.caijiajia.fundcore.bo.common.InsurancePolicyNmSyncResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.insurance.sync.IInsurancePolicyNmSyncService;
import cn.caijiajia.fundcore.service.fundcore.insurance.sync.InsurancePolicyNmSyncServiceFactory;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 保单号同步process
 *
 * @Author wangjingyuan
 * @Date 2019-04-10 19:43
 * @Version 1.0
 **/
@Slf4j
@Component
public class InsurancePolicyNmSyncProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private InsurancePolicyNmSyncServiceFactory serviceFactory;

    /**
     * 保单号同步
     *
     * @param processContext
     * @param lendTransBo
     * @return
     */
    @Override
    public ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {

        LendForm lendForm = lendTransBo.getLendForm();
        String orderNo = lendForm.getStageOrderNo();
        String insurancePolicyNm = lendTransBo.getLendProcess().getInsurancePolicyNm();
        String bankSupport = lendForm.getBank();
        IInsurancePolicyNmSyncService syncService = serviceFactory.getService(bankSupport);
        try {
            InsurancePolicyNmSyncInfoBo infoBo = InsurancePolicyNmSyncInfoBo.builder()
                    .uid(lendForm.getUid())
                    .orderNo(lendForm.getStageOrderNo()).bank(bankSupport)
                    .applyNo(lendTransBo.getLendProcess().getApplyNo())
                    .loanNo(lendTransBo.getLendProcess().getLoanNo())
                    .insurancePolicyNm(insurancePolicyNm)
                    .build();
            InsurancePolicyNmSyncResult result = syncService.bindInsurancePolicyNm(infoBo);
            if (StatusEnum.SUCCESS == result.getStatus()) {
                return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
            }
        } catch (Exception e) {
            log.warn("订单" + orderNo + "保单号同步失败", e);
        }
        return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();

    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
