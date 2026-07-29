package cn.caijiajia.fundcore.service.pipeline.upload;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.common.UploadFaceImageInfoBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.upload.impl.UploadDataService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 放款过程中进行文件传输
 *
 * @Author wangjingyuan
 * @Date 2019-07-15 16:23
 * @Version 1.0
 **/
@Slf4j
@Component
public class UploadDataSyncProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private UploadDataService uploadDataService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        try {
            LendForm lendForm = lendTransBo.getLendForm();
            CreditApplyResult creditResult = lendTransBo.getLendProcess().getCreditResult();
            JSONObject dataJson = new JSONObject();
            String applyNo;
            if (BankEnum.ZYXFBANK.name().equals(lendForm.getBank())) {
                applyNo = lendTransBo.getLendProcess().getCreditApplyNo();
                dataJson.put("facts", JSONObject.toJSON(context.getFacts()));
            } else {
                applyNo = creditResult.getApplyNo();
            }
            UploadFaceImageInfoBo uploadFaceImageInfoBo = UploadFaceImageInfoBo.builder()
                    .applyNo(applyNo)
                    .bank(lendForm.getBank())
                    .idCard(lendTransBo.getLendProcess().getIdCard())
                    .name(lendTransBo.getLendProcess().getCustName())
                    .dataJson(dataJson)
                    .build();
            CreditApplyResult result = uploadDataService.uploadData(lendForm, uploadFaceImageInfoBo);
            if (null == result) {
                return createPausedProcessResult("上传失败，重新上传影像");
            }
            if (StatusEnum.SUCCESS.equals(result.getStatus())) {
                context.addFact(DecisionInputConstant.FACT_CHECK_UPLOAD_DATA_RESULT, StatusEnum.SUCCESS);
                return createSuccessProcessResult();
            } else if (StatusEnum.FAIL.equals(result.getStatus())) {
                context.addFact(DecisionInputConstant.FACT_CHECK_UPLOAD_DATA_RESULT, StatusEnum.FAIL);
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
        } catch (Exception e) {
            log.warn("资方{}上传影像异常", lendTransBo.getBank(), e);
            return createPausedProcessResult(e.getMessage());
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
