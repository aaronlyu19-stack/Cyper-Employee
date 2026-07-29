package cn.caijiajia.fundcore.service.pipeline.credit;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.FenqileUploadFileResult;
import cn.caijiajia.fundcore.bo.common.UserIdentifyCheckResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.credit.IdentifyCheckService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

/**
 * 1、上传文件
 * 2、上传刷脸结果
 */
@Slf4j
@Component
public class UploadFaceInfoProcess extends AutoNameProcess<LendTransBo> {

    private static final String IMAGE_BEST = "image_best";

    @Autowired
    private IdentifyCheckService service;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        UserIdentifyCheckResult result = lendTransBo.getLendProcess().getIdentifyCheckResult();
        log.info("用户核身输入项:{}", result.getVerifyRes());
        LendForm lendForm = lendTransBo.getLendForm();
        Boolean isVerify = false;
        for (JSONObject jsonObject : result.getVerifyRes()) {
            if ("face_verify".equals(jsonObject.get("item"))) {
                isVerify = (Boolean) jsonObject.get("is_verify");
                log.info("上传刷脸信息:{}", isVerify);
            }
        }

        try {
            if (isVerify) {
                JSONObject dataJson = new JSONObject();
                dataJson.put(GwParamKeyConstant.OPEN_ID, lendTransBo.getLendProcess().getOpenId());
                dataJson.put(GwParamKeyConstant.DATA, lendTransBo.getDataJson());
                //上传文件之前判断bo中是否已经存在人脸信息路径，存在则不用上传
                Map<String, String> imagesFile = lendTransBo.getImagesFile();
                if (imagesFile != null && imagesFile.containsKey("livePhoto1")) {
                    dataJson.put(IMAGE_BEST, imagesFile.get("livePhoto1"));
                } else {
                    //1 上传文件
                    FenqileUploadFileResult info = service.faceVeriry(lendTransBo);
                    if (info == null || info.getStatus() != StatusEnum.SUCCESS) {
                        return createPausedProcessResult("上传刷脸信息文件失败");
                    }
                    if (StatusEnum.SUCCESS == info.getStatus()) {
                        Map<String, String> srcPaths = info.getSrcPaths();
                        if (lendTransBo.getImagesFile() != null) {
                            srcPaths.putAll(lendTransBo.getImagesFile());
                        }
                        //文件保存路径放入上下文
                        lendTransBo.setImagesFile(srcPaths);
                        dataJson.put(IMAGE_BEST, srcPaths.get("livePhoto1"));
                    }
                }
                //2、调用上传第三方刷脸结果
                FenqileUploadFileResult msg = fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.UPLOAD_DATA,
                        JSONObject.toJSONString(dataJson), FenqileUploadFileResult.class);
                log.info("上传刷脸信息返回msg:{}", JSONObject.toJSONString(msg));
                if (msg != null && msg.getStatus().equals(StatusEnum.FAIL)) {
                    log.info("用户上传人脸照片fail");
                    //上传人脸照片失败，走授信失败流程
                    lendTransBo.getLendProcess().setCreditResult(CreditApplyResult.builder().status(StatusEnum.FAIL)
                            .retMsg(Optional.ofNullable(msg.getRetMsg()).orElse("授信失败"))
                            .retCode(Optional.ofNullable(msg.getRetCode()).orElse(null))
                            .reason(Optional.ofNullable(msg.getRetMsg()).orElse(null)).build());
                    context.addFact(DecisionInputConstant.USER_IDENTIFY_CHECK, StatusEnum.FAIL);
                    return createSuccessProcessResult();
                } else if (msg != null && msg.getStatus().equals(StatusEnum.SUCCESS)) {
                    log.info("用户上传人脸照片success");
                    context.addFact(DecisionInputConstant.USER_IDENTIFY_CHECK, StatusEnum.SUCCESS);
                    return createSuccessProcessResult();
                } else if (msg == null) {
                    return createPausedProcessResult("上传刷脸证信息失败");
                } else {
                    return createPausedProcessResult("未查询到结果,请重试");
                }
            }
        } catch (Exception e) {
            log.warn("上传刷脸信息异常", e);
            return createPausedProcessResult("上传刷脸信息异常");
        }
        log.info("用户核身人脸照片success");
        context.addFact(DecisionInputConstant.USER_IDENTIFY_CHECK, StatusEnum.SUCCESS);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
