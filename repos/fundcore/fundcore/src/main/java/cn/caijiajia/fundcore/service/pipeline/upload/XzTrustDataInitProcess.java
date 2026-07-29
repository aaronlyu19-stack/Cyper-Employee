package cn.caijiajia.fundcore.service.pipeline.upload;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.FileAnalysisServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.IFileAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.file.split.impl.ImageFileSplitService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_CHECK_UPLOAD_DATA_RESULT;


@Slf4j
@Component
public class XzTrustDataInitProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private ImageFileSplitService fileSplitService;

    @Autowired
    private FileAnalysisServiceFactory fileAnalysisServiceFactory;
    @Autowired
    private S3Service s3Service;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        try {
            LendForm lendForm = lendTransBo.getLendForm();
            log.info("上传影像资料process初始化开始，bank={}，uid={}", lendForm.getBank(), lendForm.getUid());

            // 获取文件生成服务类
            IFileAnalysisService fileAnalysisService = fileAnalysisServiceFactory.getSupportService(FileGenTypeEnum.CREDITIMAGEFILE);

            // 授信申请号
            String creditApplyNo = lendTransBo.getLendProcess().getCreditApplyNo();
            // 通过体系化取数获取用户影像资料或者协议文件信息
            String lendDetail = fileAnalysisService.analysis(creditApplyNo, lendForm.getStageOrderNo());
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
}
