package cn.caijiajia.fundcore.service.pipeline.upload;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.FileAnalysisServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.IFileAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.file.split.impl.ImageFileSplitService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_CHECK_UPLOAD_DATA_RESULT;
import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.SUPPORT_SECOND_CREDIT;


@Slf4j
@Component
public class UploadDataInitProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private ImageFileSplitService fileSplitService;

    @Autowired
    private FileAnalysisServiceFactory fileAnalysisServiceFactory;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private S3Service s3Service;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        try {
            LendForm lendForm = lendTransBo.getLendForm();
            if (!lendForm.getBank().equals(BankEnum.ZYBANK.name())) {
                if (MapUtils.isNotEmpty(processContext.getFacts())) {
                    Object secondCredit = processContext.getFacts().get(SUPPORT_SECOND_CREDIT);
                    if (secondCredit != null) {
                        if (YesNoEnum.NO.name().equals(secondCredit)) {
                            // 上个process失败则直接失败
                            processContext.addFact(FACT_CHECK_UPLOAD_DATA_RESULT, "FAIL");
                            return createSuccessProcessResult();
                        }
                    }
                }
            }


            log.info("上传影像资料process开始，bank={}，uid={}", lendForm.getBank(), lendForm.getUid());

            // 获取文件生成服务类
            IFileAnalysisService fileAnalysisService = fileAnalysisServiceFactory.getSupportService(FileGenTypeEnum.CREDITIMAGEFILE);

            // 构建放款流程参数
            String bankSupport = lendForm.getBank();
            // 生成授信申请号
            String creditApplyNo = getCreditApplyNo(bankSupport, lendTransBo);
            LendProcessParam lendProcess = lendTransBo.getLendProcess();
            if (lendProcess == null) {
                lendProcess = LendProcessParam.builder()
                        .creditApplyNo(creditApplyNo)
                        .stageOrder(lendForm.getStageOrderNo())
                        .build();
                lendTransBo.setLendProcess(lendProcess);
            } else {
                lendProcess.setCreditApplyNo(creditApplyNo);
            }
            // 通过体系化取数获取用户影像资料或者协议文件信息
            String lendDetail = null;
            if (lendForm.getBank().equals(BankEnum.ZYBANK.name())
                    || Objects.equals(lendForm.getBank(), BankEnum.ZAFR.name())) {
                Map extsMap = new HashMap<>();
                extsMap.put("uid", lendForm.getUid());
                lendDetail = fileAnalysisService.analysis(creditApplyNo, lendForm.getStageOrderNo(), extsMap);
            } else {
                lendDetail = fileAnalysisService.analysis(creditApplyNo, lendForm.getStageOrderNo());
            }
            FileTransferBo fileTransferBo = new FileTransferBo();
            List<String> fileContent = new ArrayList<>();
            fileContent.add(lendDetail);

            // 影响资料及协议文件不存在，放款失败
            if (StringUtils.isBlank(lendDetail) && !photoFileExist(JSON.parseObject(lendDetail))) {
                processContext.addFact(FACT_CHECK_UPLOAD_DATA_RESULT, "FAIL");
                return createSuccessProcessResult();
            }

            // 构建文件传输BO
            FileTransferNode node = fileSplitService.splitToTransferNode(fileContent, lendTransBo.getLendForm());
            fileTransferBo.setFirst(node);
            lendTransBo.setFileTransferBo(fileTransferBo);

            processContext.addFact(FACT_CHECK_UPLOAD_DATA_RESULT, "SUCCESS");
            return createSuccessProcessResult();

        } catch (Exception e) {
            log.warn("资方{}获取影像失败", lendTransBo.getBank(), e);
            return createPausedProcessResult("获取影像失败，待重试");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }


    private boolean photoFileExist(JSONObject jsonObject) {
        boolean flag = false;
        if (s3Service.doesObjectExist(jsonObject.getString("bucketName"), jsonObject.getString("idCardFont")) && s3Service.doesObjectExist(jsonObject.getString("bucketName"), jsonObject.getString("idCardBack"))
                && CollectionUtils.isNotEmpty(jsonObject.getJSONArray("livePhotos"))) {
            flag = true;
        }
        return flag;
    }

    private String getCreditApplyNo(String bankSupport, LendTransBo lendTransBo) {
        // 众安分润影像通知，使用已有applyNo
        if (Objects.equals(bankSupport, BankEnum.ZAFR.name())
                && Objects.equals(lendTransBo.getBizSupport(), BizSupportEnum.ID_CARD_CHANGE_NOTIFY)) {
            return lendTransBo.getLendProcess().getApplyNo();
        }
        return sequenceUtil.getSeqNo(bankSupport, BizSupportEnum.CREDIT);
    }

}
