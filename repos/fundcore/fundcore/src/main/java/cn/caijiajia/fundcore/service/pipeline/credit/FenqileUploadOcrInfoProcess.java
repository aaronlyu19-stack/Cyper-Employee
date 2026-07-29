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

@Slf4j
@Component
public class FenqileUploadOcrInfoProcess extends AutoNameProcess<LendTransBo> {

    //身份证正面
    private static final String IMAGE_FRONT = "idCardFont";
    //身份证反面
    private static final String IMAGE_BACK = "idCardBack";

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
            if ("scan_ocr".equals(jsonObject.get("item"))) {
                isVerify = (Boolean) jsonObject.get("is_verify");
                log.info("上传身份证信息:{}", isVerify);
            }
        }

        try {
            if (isVerify) {
                //1 上传文件
                FenqileUploadFileResult info = service.uploadIdentifyInfo(lendTransBo);
                if (info == null || info.getStatus() != StatusEnum.SUCCESS) {
                    return createPausedProcessResult("上传身份证文件失败");
                }
                if (StatusEnum.SUCCESS == info.getStatus()) {
                    //得到文件路径
                    Map<String, String> srcPaths = info.getSrcPaths();
                    if (lendTransBo.getImagesFile() != null) {
                        srcPaths.putAll(lendTransBo.getImagesFile());
                    }
                    //文件保存路径放入上下文
                    lendTransBo.setImagesFile(srcPaths);
                    JSONObject dataJson = new JSONObject();
                    dataJson.put(GwParamKeyConstant.OPEN_ID, lendTransBo.getLendProcess().getOpenId());
                    dataJson.put(IMAGE_FRONT, srcPaths.get(IMAGE_FRONT));
                    dataJson.put(IMAGE_BACK, srcPaths.get(IMAGE_BACK));
                    //2 调用上传身份证信息接口
                    FenqileUploadFileResult msg = fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.UPLOAD_OCR_INFO,
                            JSONObject.toJSONString(dataJson), FenqileUploadFileResult.class);
                    log.info("上传身份证信息返回msg:{}", JSONObject.toJSONString(msg));
                    if (msg != null && msg.getStatus() == StatusEnum.FAIL) {
                        log.info("用户ocr失败");
                        //身份证ocr失败，走授信失败流程
                        lendTransBo.getLendProcess().setCreditResult(CreditApplyResult.builder().status(StatusEnum.FAIL)
                                .retMsg(Optional.ofNullable(msg.getRetMsg()).orElse("授信失败"))
                                .retCode(Optional.ofNullable(msg.getRetCode()).orElse(null))
                                .reason(Optional.ofNullable(msg.getRetMsg()).orElse(null)).build());
                        context.addFact(DecisionInputConstant.USER_IDENTIFY_CHECK, StatusEnum.FAIL);
                        return createSuccessProcessResult();
                    } else if (msg != null && msg.getStatus() == StatusEnum.SUCCESS) {
                        log.info("用户ocr成功");
                        context.addFact(DecisionInputConstant.USER_IDENTIFY_CHECK, StatusEnum.SUCCESS);
                        return createSuccessProcessResult();
                    } else {
                        //(msg == null || msg.getStatus() == StatusEnum.PROCESS)
                        return createPausedProcessResult("上传身份证信息失败");
                    }
                }
            }
        } catch (Exception e) {
            log.warn("上传身份证信息异常", e);
            return createPausedProcessResult("上传身份证信息异常");
        }
        log.info("用户核身ocr success");
        context.addFact(DecisionInputConstant.USER_IDENTIFY_CHECK, StatusEnum.SUCCESS);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
