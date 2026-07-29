package cn.caijiajia.fundcore.service.pipeline.supplement;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.common.SrcbUploadFileResult;
import cn.caijiajia.fundcore.bo.common.UploadFaceImageInfoBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.upload.impl.UploadDataService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 上传补件
 */
@Slf4j
@Component
public class SupplementUploadDateProcess extends AutoNameProcess<LendTransBo> {
    @Autowired
    private UploadDataService uploadDataService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        UploadFaceImageInfoBo uploadFaceImageInfoBo = UploadFaceImageInfoBo.builder()
                .bank(lendForm.getBank())
                .idCard(lendTransBo.getLendProcess().getIdCard())
                .name(lendTransBo.getLendProcess().getCustName())
                .build();
        SrcbUploadFileResult result = uploadDataService.uploadDataForSRCB(lendForm, uploadFaceImageInfoBo, lendTransBo.getLendProcess().getCreditResult() == null ? CreditApplyResult.builder().build() : lendTransBo.getLendProcess().getCreditResult());
        if (null == result) {
            return createPausedProcessResult("上传失败，重新上传影像");
        }
        if (StatusEnum.SUCCESS.equals(result.getStatus())) {
            context.addFact(DecisionInputConstant.FACT_SUPPLEMENT_STATUS, StatusEnum.SUCCESS);
            lendTransBo.getLendProcess().setToken(result.getToken());
            return createSuccessProcessResult();
        } else if (StatusEnum.FAIL.equals(result.getStatus())) {
            context.addFact(DecisionInputConstant.FACT_SUPPLEMENT_STATUS, StatusEnum.FAIL);
            lendTransBo.getLendProcess().setLendResult(QuotaHandleResult.builder()
                    .status(StatusEnum.FAIL)
                    .retMsg(result.getRetMsg())
                    .orderNo(lendForm.getStageOrderNo())
                    .useAmt(lendForm.getAmount())
                    .build());
            return createSuccessProcessResult();
        } else {
            return createPausedProcessResult(result.getRetMsg());
        }
    }
}
