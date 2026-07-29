package cn.caijiajia.fundcore.service.pipeline.upload;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 该process用于决策影像资料单个上传的资方。
 * Created by huangshimin on 2019-05-28.
 */
@Slf4j
@Component
public class UploadDataDecisionProcess extends AutoNameProcess<LendTransBo> {

    @Value("${aws.s3.bucketName.contract}")
    private String contractBucket;
    @Autowired
    private ContractLogService contractLogService;
    @Autowired
    private UploadDataStartProcess  uploadDataStartProcess;


    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo>  context, LendTransBo lendTransBo) {
        List<JSONObject> fileList = lendTransBo.getUploadDataList();
        try {
            if (!fileList.isEmpty()) {
                lendTransBo.setUploadData(fileList.remove(0));
                context.addFact(DecisionInputConstant.FACT_CONTINUE_OBTAIN_DATA, YesNoEnum.YES);
            } else {
                context.addFact(DecisionInputConstant.FACT_CONTINUE_OBTAIN_DATA, YesNoEnum.NO);
            }
        } catch (Exception e) {
            log.warn("决策影像资料流程异常",e);
            return createPausedProcessResult("决策影像资料流程异常");
        }
        return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
