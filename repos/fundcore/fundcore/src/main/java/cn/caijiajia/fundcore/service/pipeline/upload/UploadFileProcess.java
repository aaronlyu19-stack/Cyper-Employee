package cn.caijiajia.fundcore.service.pipeline.upload;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.FenqileUploadFileResult;
import cn.caijiajia.fundcore.bo.common.UploadFaceImageInfoBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.upload.impl.UploadDataService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


/**
 * 上传刷脸信息
 */
@Slf4j
@Component
public class UploadFileProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private UploadDataService uploadDataService;

    //刷脸图片
    public static final String FACEING = "livePhoto1";
    public static final String OCR = "ocr";



    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        log.info("传入刷脸信息进行验证授权请求开始，请求参数：{}", lendTransBo);
        LendForm lendForm = lendTransBo.getLendForm();
        UploadFaceImageInfoBo uploadFaceImageInfoBo = UploadFaceImageInfoBo.builder()
                .bank(lendForm.getBank())
                .idCard(lendTransBo.getLendProcess().getIdCard())
                .name(lendTransBo.getLendProcess().getCustName())
                .build();
        try {
            //上传文件（刷脸文件）
            FenqileUploadFileResult result = uploadDataService.uploadDataForFenqile(lendForm, uploadFaceImageInfoBo,FACEING);
            if (result == null){
                return createPausedProcessResult("传入刷脸信息进行验证授权返回null");
            }
            if (StatusEnum.SUCCESS == result.getStatus()) {
                //文件保存路径放入上下文
                lendTransBo.setImagesFile(result.getSrcPaths());
                return createSuccessProcessResult();
            }else {
                return createPausedProcessResult("传入刷脸信息进行验证授权上传文件失败");
            }
        }catch (Exception e){
            log.warn("传入刷脸信息进行验证授权异常",e);
            return createPausedProcessResult("传入刷脸信息进行验证授权异常");
        }

    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
