package cn.caijiajia.fundcore.service.pipeline.upload;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.*;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditPortraitService;
import cn.caijiajia.fundcore.service.fundcore.limit.FundLimitRateService;
import cn.caijiajia.fundcore.service.fundcore.upload.impl.UploadDataService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * 放款过程中进行文件传输
 *
 * @Author wangjingyuan
 * @Date 2019-07-15 16:23
 * @Version 1.0
 **/
@Slf4j
@Component
public class SrcbUploadDataProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private UploadDataService uploadDataService;
    @Autowired
    private CreditPortraitService creditPortraitService;
    @Autowired
    private Configs configs;
    @Autowired
    private BfFlowService bfFlowService;
    @Autowired
    private CollectionFileUploadByFw fileUploadByFw;
    @Autowired
    private FundLimitRateService fundLimitRateService;

    private static final String TCQZC_UPLOAD_FAIL_MSG = "授信申请不存在";

    /**
     * 通过sftp上传资方影像资料
     */
    private static final List<String> sftpTransferBank = Arrays.asList(BankEnum.HRBANK.name(),BankEnum.DYBANK.name());

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {

        if (fundLimitRateService.ifLimit(lendTransBo.getBank(), lendTransBo.getBizSupport())) {
            return createPausedProcessResult(lendTransBo.getBank() + "资方限流，稍后执行");
        }

        LendForm lendForm = lendTransBo.getLendForm();
        CreditApplyResult creditResult = lendTransBo.getLendProcess().getCreditResult();
        UploadFaceImageInfoBo uploadFaceImageInfoBo = UploadFaceImageInfoBo.builder()
                .bank(lendForm.getBank())
                .idCard(lendTransBo.getLendProcess().getIdCard())
                .name(lendTransBo.getLendProcess().getCustName())
                .build();

        SrcbUploadFileResult result;
        //通过sftp上传
        if (sftpTransferBank.contains(lendTransBo.getBank())){
            fileUploadByFw.doProcess(context, lendTransBo);
            result = SrcbUploadFileResult.builder().status(StatusEnum.SUCCESS).build();
        }else{
            //通过http接口传输
            result = uploadDataService.uploadDataForSRCB(lendForm, uploadFaceImageInfoBo, creditResult);
        }
        if (null == result) {
            creditPortraitService.updatePortrait(buildLendTransBo(lendTransBo,"上传失败，重新上传影像"));
            return createPausedProcessResult("上传失败，重新上传影像");
        }

        if (StatusEnum.NOT_EXIST.equals(result.getStatus())
                && TCQZC_UPLOAD_FAIL_MSG.equals(result.getRetMsg()) && bfFlowService.checkCurrentProcessExecuteTime(lendForm.getBizSerial(), getName(), context.getFacts(), null)) {
            creditResult = CreditApplyResult.builder()
                    .status(StatusEnum.FAIL)
                    .reason(result.getRetMsg())
                    .build();
            lendTransBo.getLendProcess().setCreditResult(creditResult);
            context.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, StatusEnum.FAIL);
            return createSuccessProcessResult();
        }


        if (StatusEnum.SUCCESS.equals(result.getStatus())) {
            context.addFact(DecisionInputConstant.FACT_CHECK_UPLOAD_DATA_RESULT, StatusEnum.SUCCESS);

            lendTransBo.getLendProcess().setToken(result.getToken());
            return createSuccessProcessResult();
        } else if(StatusEnum.FAIL.equals(result.getStatus())) {
            context.addFact(DecisionInputConstant.FACT_CHECK_UPLOAD_DATA_RESULT, StatusEnum.FAIL);
            lendTransBo.getLendProcess().setLendResult(QuotaHandleResult.builder()
                    .status(StatusEnum.FAIL)
                    .retMsg(result.getRetMsg())
                    .orderNo(lendForm.getStageOrderNo())
                    .useAmt(lendForm.getAmount())
                    .build());
            lendTransBo.getLendProcess().setCreditResult(CreditApplyResult.builder()
                    .status(StatusEnum.FAIL)
                    .retMsg(result.getRetMsg())
                    .retCode(result.getRetCode())
                    .reason(result.getRetMsg())
                    .build());
            if(result.getRetMsg()!=null && result.getRetMsg().contains("S3影像资料不存在")){
                creditPortraitService.updatePortrait(buildLendTransBo(lendTransBo,result.getRetMsg()));
            }
            return createSuccessProcessResult();
        }else {
            return createPausedProcessResult(result.getRetMsg());
        }
    }

    private LendTransBo buildLendTransBo(LendTransBo lendTransBo,String msg) {
        JSONObject creditResult=new JSONObject();
        creditResult.put("status",StatusEnum.FAIL.toString());
        creditResult.put("msg",msg);
        creditResult.put("pbcData","");
        lendTransBo.getLendProcess().setPortraitResult(LprApplyResult.builder()
                .retMsg(msg)
                .status(StatusEnum.FAIL)
                .bussSeqNo("")
                .creditResult(creditResult.toJSONString())
                .isFundRetMsg(false)
                .build());
        return lendTransBo;
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
