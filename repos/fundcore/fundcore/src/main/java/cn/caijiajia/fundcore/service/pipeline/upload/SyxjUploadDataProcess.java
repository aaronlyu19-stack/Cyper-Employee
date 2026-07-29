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
import cn.caijiajia.fundcore.service.standard.bo.FileUploadResult;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * 盛银文件传输
 **/
@Slf4j
@Component
public class SyxjUploadDataProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private UploadDataService uploadDataService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        try {
            LendForm lendForm = lendTransBo.getLendForm();
            JSONObject dataJson = new JSONObject();
            Optional.ofNullable(lendTransBo.getDataJson()).ifPresent(data -> dataJson.putAll(data));
            UploadFaceImageInfoBo uploadFaceImageInfoBo = UploadFaceImageInfoBo.builder()
                    .applyNo(lendTransBo.getApplyNo())
                    .bank(lendForm.getBank())
                    .dataJson(dataJson)
                    .build();
            FileUploadResult result = uploadDataService.uploadDataForSyxj(lendTransBo, uploadFaceImageInfoBo);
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
                lendTransBo.getLendProcess().setCreditResult(CreditApplyResult.builder()
                        .status(StatusEnum.FAIL)
                        .uid(lendForm.getUid())
                        .applyNo(lendTransBo.getApplyNo())
                        .retMsg(result.getRetMsg())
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
