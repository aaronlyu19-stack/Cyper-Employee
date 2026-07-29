package cn.caijiajia.fundcore.service.fundcore.lend.quotapost;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.upload.EsignFileUploadService;
import cn.caijiajia.fundcore.service.fundcore.upload.ImageFileUploadService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author 胡彪
 * @date 2020-03-19
 */
@Service
@Slf4j
public class CcicQuotaPostHandleServiceImpl implements QuotaPostHandleService {

    @Autowired
    private ImageFileUploadService imageFileUploadService;
    @Autowired
    private EsignFileUploadService esignFileUploadService;

    @Override
    public ProcessResult handle(LendTransBo bo) {
        try {
            //同步上传影像文件
            BizflowResp imageResp = imageFileUploadService.uploadImageFileSftp(bo, bo.getImageInfoResp());
            if (!imageResp.getResult().equals(BizFlowStatus.SUCCESS)) {
                return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();
            }
            bo.setBizSupport(BizSupportEnum.CREDIT);
            //异步上传协议
            esignFileUploadService.asyncGenAndUploadEsignFile(bo);
            return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
        } catch (Exception e) {
            log.warn("文件上传失败", e);
            return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();
        }
    }
}
