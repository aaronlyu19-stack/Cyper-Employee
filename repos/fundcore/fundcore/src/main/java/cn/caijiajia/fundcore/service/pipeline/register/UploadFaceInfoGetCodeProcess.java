package cn.caijiajia.fundcore.service.pipeline.register;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.UserRegisterResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.service.pipeline.upload.UploadFileProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

/**
 * 传入刷脸信息进行验证授权
 */
@Slf4j
@Component
public class UploadFaceInfoGetCodeProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.DATA, lendTransBo.getDataJson());
        dataJson.put(GwParamKeyConstant.UID,lendForm.getUid());
        //图片地址
        Map<String, String> imagesFile = lendTransBo.getImagesFile();
        dataJson.put("image_best",imagesFile.get(UploadFileProcess.FACEING));

        UserRegisterResult result = fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.FACE_INFO_FOR_CODE,
                JSONObject.toJSONString(dataJson), UserRegisterResult.class);
        if (result == null){
            return createPausedProcessResult("传入刷脸信息返回null");
        }
        if (StatusEnum.PROCESS == result.getStatus()){
            return createPausedProcessResult("未查询到结果,请重试");
        }
        if (StatusEnum.SUCCESS == result.getStatus()) {
            String code = result.getCode();
            if (StringUtils.isBlank(code)){
                return createPausedProcessResult("传入刷脸信息进行验证获取code is null");
            }
            lendTransBo.setCode(code);
            //成功，走判断节点
            processContext.addFact(DecisionInputConstant.FACT_CHECK_USER_REGISTER_DATA_RESULT, StatusEnum.SUCCESS);
            return createSuccessProcessResult();
        }else {
            //失败直接走授信失败流程
            lendTransBo.getLendProcess().setCreditResult(CreditApplyResult.builder().status(StatusEnum.FAIL)
                    .retMsg(Optional.ofNullable(result.getRetMsg()).orElse("授信失败"))
                    .retCode(Optional.ofNullable(result.getRetCode()).orElse(null))
                    .reason(Optional.ofNullable(result.getRetMsg()).orElse(null)).build());
            processContext.addFact(DecisionInputConstant.FACT_CHECK_USER_REGISTER_DATA_RESULT, StatusEnum.FAIL);
            return createSuccessProcessResult();
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
