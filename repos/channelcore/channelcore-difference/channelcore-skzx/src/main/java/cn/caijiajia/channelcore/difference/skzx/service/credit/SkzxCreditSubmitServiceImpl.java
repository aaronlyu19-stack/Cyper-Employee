package cn.caijiajia.channelcore.difference.skzx.service.credit;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.skzx.constants.SkzxConstants;
import cn.caijiajia.channelcore.difference.skzx.constants.credit.QficoAssessResult;
import cn.caijiajia.channelcore.difference.skzx.entity.notify.SkzxQficoQueryResponse;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.credit.SkzxCreditApplyRequest;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.CreditConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.IdentificationInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.OcrSupplierEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.creditcore.CreditCoreDelegator;
import cn.caijiajia.channelcore.integration.http.feign.creditcore.IdCardOcrResp;
import cn.caijiajia.channelcore.service.common.credit.ICreditSubmitService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.imagedata.common.resp.ImgInfoResp;
import cn.hutool.json.JSONUtil;
import cn.sunline.common.StringUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static cn.caijiajia.channelcore.utils.DateUtil.SECOND_DATE_FORMAT;
import static cn.caijiajia.channelcore.utils.DateUtil.THIRD_DATE_FORMAT;


/**
 * 360数科智信授信前置
 *
 * @author wangtaotao
 */
@Slf4j
@Service
public class SkzxCreditSubmitServiceImpl implements ICreditSubmitService, InitializingBean {

    private static final String LONG_TERM_DESC = "长期";
    private static final String LONG_TERM_VALUE = "20991231";

    @Autowired
    private SkzxUserImageService skzxUserImageService;
    @Autowired
    private CreditCoreDelegator creditCoreDelegator;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private SkzxQficoService qficoService;
    @Autowired
    private SkzxUserImageNewService skzxUserImageNewService;

    @Override
    public String getCreditChannel() {
        return SystemConstant.SKZX_ROUTENAME;
    }

    @Override
    public Boolean beforeCreditSubmit(CreditApplyRequest applyRequest) {
        String uid = applyRequest.getUid();
        String channel = applyRequest.getChannel();
        // 身份证信息补件
        Map<String, String> userImagesForOcr = skzxUserImageService.getUserImagesForOcr(applyRequest.getApplyNo(),
                SystemConstant.SKZX_ROUTENAME);
        String positive = userImagesForOcr.get("idCardFront");
        String negative = userImagesForOcr.get("idCardBack");
        ChannelConfig channelConfig = configsUtil.fetchChannelConfig(SystemConstant.SKZX_ROUTENAME, applyRequest.getLawId(), CommonGraySwitch.CREDIT_CONFIG);
        CreditConfig creditConfig = channelConfig.getCreditConfig();
        final String supplier = creditConfig.getSupplier();
        final String creditCoreTokenId = creditConfig.getCreditCoreTokenId();
        final IdCardOcrResp idCardOcrResp = creditCoreDelegator.idCardOcr(applyRequest.getUid(), creditCoreTokenId, OcrSupplierEnum.valueFrom(supplier).name(), positive, negative);
        applyRequest.getUserBaseInfoBO().setSex(idCardOcrResp.getGender());
        applyRequest.getUserBaseInfoBO().setBirthDay(idCardOcrResp.getBirthday());
        IdentificationInfoReq identificationInfoReq = IdentificationInfoReq.builder()
                .identificationNo(idCardOcrResp.getCardId())
                .name(idCardOcrResp.getName())
                .identificationAddress(idCardOcrResp.getAddress())
                .validDate(this.parseOcrValidDate(idCardOcrResp.getValidDate()))
                .nation(idCardOcrResp.getNation())
                .issueGroup(idCardOcrResp.getAgency())
                .build();
        applyRequest.setIdentificationInfoBO(identificationInfoReq);
        // 文件处理
        // 是否灰度内
        boolean isGray = configsUtil.commonInGray(CommonGraySwitch.IMG_DATA, channel, uid);
        // 新流程
        if (isGray) {
            log.info("走新流程imgData服务,channel = {},uid = {}, ext = {}", channel, uid,
                    JSON.toJSONString(applyRequest.getExtendData()));
            newImgDataBeforeCreditSubmit(applyRequest);
        } else {
            // 老流程
            log.info("走老流程上传oss,channel = {},uid = {}", channel, uid);
            oldBeforeCreditSubmit(applyRequest);
        }

        // 信用分结果查询
        Map<String, Object> extendData = applyRequest.getExtendData();
        final JSONObject channelParams = Optional.ofNullable(applyRequest.getChannelParams()).orElse(new JSONObject());
        final String assessResult = channelParams.getString(SkzxConstants.API_APPEN_AUDIT_SKZX_QFICO_CREDIT_APPLY_RESULT);
        if (QficoAssessResult.P.name().equals(assessResult)) {
            SkzxCreditApplyRequest request = JSONObject.parseObject(JSONObject.toJSONString(extendData.get("originRequest")), SkzxCreditApplyRequest.class);
            final SkzxQficoQueryResponse skzxQficoQueryResponse = qficoService.qficoCreditResult(applyRequest.getLawId(), request.getUserInfo());
            channelParams.put(SkzxConstants.API_APPEN_AUDIT_SKZX_QFICO_CREDIT_QUERY_RESULT, JSONUtil.toJsonStr(skzxQficoQueryResponse));
        }
        return true;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        log.info("SkzxCreditSubmitServiceImpl start");
    }

    private String parseOcrValidDate(String ocrDate) {
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(ocrDate), () -> new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), "ocrDate Illegal"));
        String[] split = ocrDate.split("-");
        PreconditionUtil.checkArgument(split.length == 2, () -> new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), "ocrDate Illegal"));
        String ocrValidDateStart = this.formatOcrValidDate(split[0]);
        String ocrValidDateEnd = this.formatOcrValidDate(split[1]);
        return ocrValidDateStart + "-" + ocrValidDateEnd;
    }

    @SneakyThrows
    private String formatOcrValidDate(String ocrDate) {
        if (StringUtils.isBlank(ocrDate)) {
            return null;
        }
        Date date;
        if (LONG_TERM_DESC.equals(ocrDate)) {
            date = DateUtil.parseDate(SECOND_DATE_FORMAT, LONG_TERM_VALUE);
        } else {
            date = DateUtil.parseDate(SECOND_DATE_FORMAT, ocrDate);
        }
        return DateUtil.formatDate(date, THIRD_DATE_FORMAT);
    }


    /**
     * 老逻辑-上传OSS
     */
    private void oldBeforeCreditSubmit(CreditApplyRequest applyRequest) {
        Map<String, ImageInfoReq> userImages = skzxUserImageService.getUserImages(applyRequest.getApplyNo(),
                SystemConstant.SKZX_ROUTENAME);
        //身份证正反面
        ImageInfoReq certFrontImageId = userImages.get("idCardFront");
        ImageInfoReq certBackImageId = userImages.get("idCardBack");
        applyRequest.getIdentificationInfoBO().setIdCardFront(certFrontImageId);
        applyRequest.getIdentificationInfoBO().setIdCardBack(certBackImageId);
        // 人脸
        applyRequest.getFaceInfoBO().setFacePhoto(userImages.get("facePhoto"));
        applyRequest.getFaceInfoBO().setPhoto1(userImages.get("facePhoto"));
        applyRequest.getFaceInfoBO().setPhoto2(userImages.get("facePhoto"));
        applyRequest.getFaceInfoBO().setPhoto3(userImages.get("facePhoto"));
        applyRequest.getFaceInfoBO().setPhoto4(userImages.get("facePhoto"));
    }


    /**
     * 新逻辑-图片上传到imgData服务
     *
     * @param applyRequest
     */
    private void newImgDataBeforeCreditSubmit(CreditApplyRequest applyRequest) {
        List<ImgInfoResp> userImages = skzxUserImageNewService.getUserImages(applyRequest.getApplyNo(),
                SystemConstant.SKZX_ROUTENAME, applyRequest.getUid());
        log.info("转换用户图片 = {}", JSON.toJSONString(userImages));
        // 置空，不需要传给AC
        applyRequest.getIdentificationInfoBO().setIdCardFront(null);
        applyRequest.getIdentificationInfoBO().setIdCardBack(null);
        applyRequest.setFaceInfoBO(null);
    }

}
