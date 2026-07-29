package cn.caijiajia.fundcore.service.pipeline.file;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.upload.ImageFileUploadService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

@Slf4j
public class ImageFileTransferProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private ImageFileUploadService imageFileUploadService;


    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        try {

            lendTransBo.getLendProcess().setDocTime(new Date());
            BizflowResp bizflowResp = imageFileUploadService.uploadImageFileSftp(lendTransBo, lendTransBo.getImageInfoResp());
            //判断bizFlow是否结束
            BizFlowStatus result = bizflowResp.getResult();
            if (result.equals(BizFlowStatus.SUCCESS)) {
                processContext.addFact(DecisionInputConstant.FACT_CHECK_UPLOAD_DATA_RESULT, StatusEnum.SUCCESS);
                return next();
            } else {
                return pause();
            }
        } catch (Exception e) {
            log.warn("文件上传失败", e);
            return pause();
        }

    }


}
