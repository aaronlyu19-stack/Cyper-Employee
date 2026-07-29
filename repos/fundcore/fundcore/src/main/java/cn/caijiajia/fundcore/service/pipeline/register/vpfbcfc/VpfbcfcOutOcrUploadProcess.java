package cn.caijiajia.fundcore.service.pipeline.register.vpfbcfc;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.UploadFaceImageInfoBo;
import cn.caijiajia.fundcore.bo.common.UploadFileResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.upload.impl.UploadDataService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 唯品消金上传ocr
 */
@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.CREDIT_BEFORE_PERSONALIZATION)
public class VpfbcfcOutOcrUploadProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private Configs configs;
    @Autowired
    private UploadDataService uploadDataService;
    @Autowired
    private ConfigurationService configurationService;

    private static final String ID_CARD_FONT_RESULT = "idCardFontResult";
    private static final String ID_CARD_BACK_RESULT = "idCardBackResult";
    private static final String LIVE_PHOTO1_RESULT = "livePhoto1Result";

    private static final String SUCCESS = "SUCCESS";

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

        try {

            // 文件流, 如果配置了对应的银行编码，则把身份证OCR、活体图片塞到申请字段里直接传给资方
            UploadFaceImageInfoBo uploadFaceImageInfoBo = UploadFaceImageInfoBo.builder()
                        .bank(lendForm.getBank())
                        .idCard(lendTransBo.getLendProcess().getIdCard())
                        .name(lendTransBo.getLendProcess().getCustName())
                        .build();
            uploadDataService.uploadDataForPic(lendForm, uploadFaceImageInfoBo);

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
            dataJson.put(GwParamKeyConstant.IMAGE_INFO, uploadFaceImageInfoBo);

            if (Objects.isNull(lendTransBo.getDataJson().get(ID_CARD_FONT_RESULT))) {
                // idCardFont 上传
                dataJson.put("fileTypeName", "idCardFont");
                result = fundGatewayAdaptor.sendMsg(bankSupport, TransCodeEnum.UPLOAD_OCR_INFO,
                        JSONObject.toJSONString(dataJson), UploadFileResult.class);
                if (result == null || !Objects.equals(result.getStatus(), StatusEnum.SUCCESS)) {
                    return returnPaused(context, lendTransBo.getBizSerial(), "idCardFont");
                }
                lendTransBo.getDataJson().put(ID_CARD_FONT_RESULT, SUCCESS);
            }

            if (Objects.isNull(lendTransBo.getDataJson().get(ID_CARD_BACK_RESULT))) {
                // idCardBack 上传
                dataJson.put("fileTypeName", "idCardBack");
                result = fundGatewayAdaptor.sendMsg(bankSupport, TransCodeEnum.UPLOAD_OCR_INFO,
                        JSONObject.toJSONString(dataJson), UploadFileResult.class);
                if (result == null || !Objects.equals(result.getStatus(), StatusEnum.SUCCESS)) {
                    return returnPaused(context, lendTransBo.getBizSerial(), "idCardBack");
                }
                lendTransBo.getDataJson().put(ID_CARD_BACK_RESULT, SUCCESS);
            }

            if (Objects.isNull(lendTransBo.getDataJson().get(LIVE_PHOTO1_RESULT))) {
                // livePhoto1 上传
                dataJson.put("fileTypeName", "livePhoto1");
                result = fundGatewayAdaptor.sendMsg(bankSupport, TransCodeEnum.UPLOAD_OCR_INFO,
                        JSONObject.toJSONString(dataJson), UploadFileResult.class);
                if (result == null || !Objects.equals(result.getStatus(), StatusEnum.SUCCESS)) {
                    return returnPaused(context, lendTransBo.getBizSerial(), "livePhoto1");
                }
                lendTransBo.getDataJson().put(LIVE_PHOTO1_RESULT, SUCCESS);
            }
        } catch (Exception e) {
            log.warn("唯品消金OCR上传异常, uid:{} order_no:{}", uid, orderNo, e);
            return createPausedProcessResult("唯品消金OCR上传异常");
        }
        return createSuccessProcessResult();
    }

    private ProcessResult returnPaused(ProcessContext<LendTransBo> context, String bizSerial, String fileTypeName) {
        log.warn("唯品消金{}上传失败，bizSerial:{}", fileTypeName, bizSerial);
        return createPausedProcessResult("唯品消金" + fileTypeName + "上传失败");
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}