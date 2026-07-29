package cn.caijiajia.fundcore.service.pipeline.register.xwbank;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.UploadFileResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

/**
 * 新网银行ocr上传
 */
@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.CREDIT_BEFORE_PERSONALIZATION)
public class XwbankOutOcrUploadProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private Configs configs;

    @Autowired
    private ConfigurationService configurationService;

    private static final String ID_CARD_FONT_RESULT = "idCardFontResult";
    private static final String ID_CARD_BACK_RESULT = "idCardBackResult";
    private static final String LIVE_PHOTO1_RESULT = "livePhoto1Result";


    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String creditApplyNo = lendTransBo.getLendProcess().getCreditApplyNo();
        // 订单号
        String orderNo = lendForm.getStageOrderNo();
        // 用户ID
        String uid = lendForm.getUid();
        // 支持的银行卡
        String bankSupport = lendForm.getBank();
        UploadFileResult result;

        Map<String, String> imagesFile = lendTransBo.getImagesFile();
        String bucketName = imagesFile.get("bucketName");

        JSONObject lendTransBoDataJson = lendTransBo.getDataJson() == null ? new JSONObject() : lendTransBo.getDataJson();
        lendTransBoDataJson.put("bucketName", bucketName);
        try {
            // 附带增强参数，以区分具体业务
            JSONObject dataJson = new JSONObject();
            dataJson.put(GwParamKeyConstant.BIZ_SERIAL, lendForm.getBizSerial());
            dataJson.put(GwParamKeyConstant.ORDER_NO, orderNo);
            dataJson.put(GwParamKeyConstant.UID, uid);
            dataJson.put(GwParamKeyConstant.BANK, bankSupport);
            dataJson.put(GwParamKeyConstant.CHANNEL, configs.getChannel().get(bankSupport));
            dataJson.put(GwParamKeyConstant.REQUEST_NO, creditApplyNo);
            dataJson.put(GwParamKeyConstant.APPLY_NO, creditApplyNo);
            dataJson.put(GwParamKeyConstant.LINKED_TRANSFER_SEQ, lendTransBo.getTransferSeq());
            dataJson.put(GwParamKeyConstant.MERCHANT_NO, configs.getBankMerchantNoConfig().get(bankSupport));
            dataJson.put(GwParamKeyConstant.TIMESTAMP, String.valueOf(DateUtils.getCurrentTimestamp()));
            dataJson.put(GwParamKeyConstant.LEND_FORM, JSONObject.toJSON(lendForm));
            dataJson.put(GwParamKeyConstant.LEND_PROCESS_PARAM, lendTransBo.getLendProcess());
            dataJson.put(GwParamKeyConstant.COST_OF_CAPITAL, configurationService.getInterestRateByPeriods(lendForm.getBank(), lendForm.getAssetId(), lendForm.getTotalStage()));
            dataJson.put(GwParamKeyConstant.IMAGE_INFO, null);

            if (Objects.isNull(lendTransBo.getDataJson().get(ID_CARD_FONT_RESULT))) {
                // idCardFont 上传
                lendTransBoDataJson.put("fileTypeName", "idCardFont");
                lendTransBoDataJson.put("fileS3Path", imagesFile.get("idCardFont"));
                dataJson.put(GwParamKeyConstant.DATA, lendTransBoDataJson);
                result = fundGatewayAdaptor.sendMsg(bankSupport, TransCodeEnum.UPLOAD_OCR_INFO,
                        JSONObject.toJSONString(dataJson), UploadFileResult.class);
                if (result == null || !Objects.equals(result.getStatus(), StatusEnum.SUCCESS)) {
                    return returnPaused(context, lendTransBo.getBizSerial(), "idCardFont");
                }
                lendTransBo.getDataJson().put(ID_CARD_FONT_RESULT, result.getFileInfos());
            }

            if (Objects.isNull(lendTransBo.getDataJson().get(ID_CARD_BACK_RESULT))) {
                // idCardBack 上传
                lendTransBoDataJson.put("fileTypeName", "idCardBack");
                lendTransBoDataJson.put("fileS3Path", imagesFile.get("idCardBack"));
                dataJson.put(GwParamKeyConstant.DATA, lendTransBoDataJson);
                result = fundGatewayAdaptor.sendMsg(bankSupport, TransCodeEnum.UPLOAD_OCR_INFO,
                        JSONObject.toJSONString(dataJson), UploadFileResult.class);
                if (result == null || !Objects.equals(result.getStatus(), StatusEnum.SUCCESS)) {
                    return returnPaused(context, lendTransBo.getBizSerial(), "idCardBack");
                }
                lendTransBo.getDataJson().put(ID_CARD_BACK_RESULT, result.getFileInfos());
            }

            if (Objects.isNull(lendTransBo.getDataJson().get(LIVE_PHOTO1_RESULT))) {
                // livePhoto1 上传
                lendTransBoDataJson.put("fileTypeName", "livePhoto1");
                lendTransBoDataJson.put("fileS3Path", imagesFile.get("livePhoto1"));
                dataJson.put(GwParamKeyConstant.DATA, lendTransBoDataJson);
                result = fundGatewayAdaptor.sendMsg(bankSupport, TransCodeEnum.UPLOAD_OCR_INFO,
                        JSONObject.toJSONString(dataJson), UploadFileResult.class);
                if (result == null || !Objects.equals(result.getStatus(), StatusEnum.SUCCESS)) {
                    return returnPaused(context, lendTransBo.getBizSerial(), "livePhoto1");
                }
                lendTransBo.getDataJson().put(LIVE_PHOTO1_RESULT, result.getFileInfos());
            }
        } catch (Exception e) {
            log.warn("新网OCR上传异常, uid:{} order_no:{}", uid, orderNo, e);
            return createPausedProcessResult("新网OCR上传异常");
        }
        return createSuccessProcessResult();
    }

    private ProcessResult returnPaused(ProcessContext<LendTransBo> context, String bizSerial, String fileTypeName) {
        log.warn("新网银行{}上传失败，bizSerial:{}", fileTypeName, bizSerial);
        return createPausedProcessResult("新网银行" + fileTypeName + "上传失败");
    }


    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
