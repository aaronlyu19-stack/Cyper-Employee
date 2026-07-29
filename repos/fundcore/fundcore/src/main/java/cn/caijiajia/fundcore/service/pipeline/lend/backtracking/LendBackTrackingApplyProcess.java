package cn.caijiajia.fundcore.service.pipeline.lend.backtracking;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.common.BackTrackingApplyBo;
import cn.caijiajia.fundcore.bo.common.QuotaHandleInfoBo;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.common.UploadFaceImageInfoBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.lend.backtracking.LendBackTrackingServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.upload.impl.UploadDataService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSON;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

import static cn.caijiajia.fundcore.constant.BackTrackingConstant.*;

/**
 * 补录申请流程
 *
 * @author liuchenglong
 * @date 2021/09/26 下午5:41
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LendBackTrackingApplyProcess extends AutoNameProcess<LendTransBo> {

    private final LendBackTrackingServiceFactory backTrackingServiceFactory;
    private final UploadDataService uploadDataService;


    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        log.info("补录申请流程 lendTransBo:{}", JSON.toJSONString(lendTransBo));
        try {
            LendForm lendForm = lendTransBo.getLendForm();
            String uid = lendForm.getUid();
            String bankSupport = lendForm.getBank();
            QuotaHandleResult lendResult = lendTransBo.getLendProcess().getLendResult();
            Map<String, String> lendExtParam = lendResult.getLendExtParam();
            String applyNo = lendResult.getApplyNo();
            BackTrackingApplyBo backTrackingApplyBo = BackTrackingApplyBo.build();
            backTrackingApplyBo.setBank(lendTransBo.getLendForm().getBank());
            backTrackingApplyBo.setUid(uid);
            backTrackingApplyBo.setLoanNo(applyNo);
            backTrackingApplyBo.setInputType(lendExtParam.get(INPUT_TYPE));
            backTrackingApplyBo.setRedistributeFlag(lendExtParam.get(REDISTRIBUTE_FLAG));
            backTrackingApplyBo.setIskInput(lendExtParam.get(ISK_INPUT));
            backTrackingApplyBo.setAgreement(lendExtParam.get(AGREEMENT));
            backTrackingApplyBo.setAgreementCommon(lendExtParam.get(AGREEMENT_COMMON));
            backTrackingApplyBo.setAgreementLoan(lendExtParam.get(AGREEMENT_LOAN));

            // 需要活体影像
            if (Objects.equals(lendExtParam.get(NEED_IMAGE), NECESSARY)) {
                UploadFaceImageInfoBo uploadFaceImageInfoBo = UploadFaceImageInfoBo.builder()
                        .bank(lendForm.getBank())
                        .idCard(lendTransBo.getLendProcess().getIdCard())
                        .name(lendTransBo.getLendProcess().getCustName())
                        .build();
                uploadDataService.uploadDataForPic(lendForm, uploadFaceImageInfoBo);
                backTrackingApplyBo.setUploadFaceImageInfoBo(uploadFaceImageInfoBo);
            }
            QuotaHandleInfoBo quotaHandleInfoBo = QuotaHandleInfoBo.builder()
                    .applyNo(applyNo)
                    .orderNo(lendForm.getStageOrderNo())
                    .useAmt(lendForm.getAmount()).uid(uid).bank(bankSupport).dataJson(lendTransBo.getDataJson())
                    .entrustDt(lendTransBo.getLendProcess().getEntrustDt())
                    .creditApplyNo(lendTransBo.getLendProcess().getCreditApplyNo())
                    .transferReq(lendTransBo.getTransferSeq())
                    .lendProcessParam(lendTransBo.getLendProcess())
                    .build();
            QuotaHandleResult result = backTrackingServiceFactory
                    .getCreditAccountService(lendTransBo.getLendForm().getBank())
                    .apply(lendForm, quotaHandleInfoBo, backTrackingApplyBo);
            log.info("{}补录申请网关处理结果，result:{}", bankSupport, JSON.toJSONString(result));
            if (Objects.isNull(result) || Objects.equals(result.getStatus(), StatusEnum.FAIL)) {
                log.warn("{}补录申请失败，等待重试，请求参数， lendForm:{}, quotaHandleInfoBo:{}, backTrackingApplyBo:{}",
                        bankSupport, lendForm, quotaHandleInfoBo, backTrackingApplyBo);
                return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();
            }
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("补录申请失败，等待重试", e);
            return createPausedProcessResult("补录申请失败");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
