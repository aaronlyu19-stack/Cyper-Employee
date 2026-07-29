package cn.caijiajia.channelcore.service.img;

import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.IdentificationInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.utils.BeanFieldUtils;
import cn.caijiajia.channelcoreapi.constants.credit.OcrSceneType;
import cn.caijiajia.channelcoreapi.domain.credit.IdentificationInfo;
import cn.caijiajia.channelcoreapi.domain.imagedata.IdCardOcrCommonBO;
import cn.caijiajia.channelcoreapi.service.creditcore.CreditCoreService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 身份证OCR
 *
 * @author liuchenglong
 * @date 2025-11-25 16:13
 */
@Slf4j
@Service
public class IdentificationOcrService {

    @Autowired
    private CreditCoreService creditCoreService;

    /**
     * 身份证OCR（授信）
     *
     * @param channel        渠道
     * @param applyRequest   授信申请参数
     * @param idCardFrontImg 身份证正面图片
     * @param idCardBackImg  身份证反面图片
     * @throws TerminationException 当OCR处理失败时抛出
     */
    public void handleCreditIdentificationOcr(String channel,
                                              CreditApplyRequest applyRequest,
                                              ImageInfoReq idCardFrontImg,
                                              ImageInfoReq idCardBackImg) {
        if (StringUtils.isBlank(channel) || applyRequest == null || idCardFrontImg == null || idCardBackImg == null) {
            log.info("不满足身份证OCR条件，不作处理");
            return;
        }

        String cuid = applyRequest.getCuid();
        try {
            IdCardOcrCommonBO idCardOcrCommonBO = buildCreditIdCardOcrCommonBO(channel, applyRequest, idCardFrontImg, idCardBackImg);
            creditCoreService.handleOcrIdentificationInfo(idCardOcrCommonBO);
            IdentificationInfo ocrIdentificationInfo = idCardOcrCommonBO.getIdentificationInfo();
            // 补充身份证信息到申请对象中
            supplementIdentificationInfo(applyRequest, ocrIdentificationInfo);
            log.info("身份证OCR识别成功, channel:{}, cuid:{}", channel, cuid);
        } catch (TerminationException e) {
            // 业务异常直接抛出
            throw e;
        } catch (Exception e) {
            log.error("身份证OCR识别失败, channel:{}, cuid:{}, error: {}", channel, cuid, e.getMessage(), e);
            throw new TerminationException(e, "身份证OCR识别失败");
        }
    }

    /**
     * 补充身份证信息到申请对象中
     * 仅在申请对象中对应字段为空时，才使用OCR识别的结果进行补充
     *
     * @param applyRequest          授信申请参数
     * @param ocrIdentificationInfo OCR识别的身份证信息
     */
    private void supplementIdentificationInfo(CreditApplyRequest applyRequest, IdentificationInfo ocrIdentificationInfo) {
        // OCR结果为空则无需补充
        if (ocrIdentificationInfo == null) {
            return;
        }

        // 获取或创建身份证信息对象
        IdentificationInfoReq identificationInfoBO = applyRequest.getIdentificationInfoBO();
        if (identificationInfoBO == null) {
            identificationInfoBO = new IdentificationInfoReq();
        }

        // 使用工具类补充各字段信息（仅当目标字段为空且源字段有值时）
        BeanFieldUtils.supplementFieldIfBlank(identificationInfoBO::getValidDate, identificationInfoBO::setValidDate,
                ocrIdentificationInfo.getValidDate());
        BeanFieldUtils.supplementFieldIfBlank(identificationInfoBO::getNation, identificationInfoBO::setNation,
                ocrIdentificationInfo.getNation());
        BeanFieldUtils.supplementFieldIfBlank(identificationInfoBO::getIssueGroup, identificationInfoBO::setIssueGroup,
                ocrIdentificationInfo.getIssueGroup());
        BeanFieldUtils.supplementFieldIfBlank(identificationInfoBO::getIdentificationAddress, identificationInfoBO::setIdentificationAddress,
                ocrIdentificationInfo.getIdentificationAddress());

        applyRequest.setIdentificationInfoBO(identificationInfoBO);
    }

    /**
     * 构建授信身份证OCR参数
     *
     * @param channel        渠道
     * @param applyRequest   授信申请参数
     * @param idCardFrontImg 身份证正面图片
     * @param idCardBackImg  身份证反面图片
     * @return 身份证OCR参数
     * @throws TerminationException 当参数不合法时抛出
     */
    private IdCardOcrCommonBO buildCreditIdCardOcrCommonBO(String channel,
                                                           CreditApplyRequest applyRequest,
                                                           ImageInfoReq idCardFrontImg,
                                                           ImageInfoReq idCardBackImg) {
        // 参数校验
        if (idCardFrontImg == null || idCardBackImg == null) {
            throw new TerminationException("身份证图片不能为空");
        }
        if (StringUtils.isBlank(idCardFrontImg.getImgBase64())
                || StringUtils.isBlank(idCardBackImg.getImgBase64())) {
            throw new TerminationException("身份证图片Base64不能为空");
        }

        IdCardOcrCommonBO idCardOcrCommonBO = new IdCardOcrCommonBO();
        idCardOcrCommonBO.setChannel(channel);
        idCardOcrCommonBO.setSerial(applyRequest.getApplyNo());
        idCardOcrCommonBO.setUid(applyRequest.getUid());
        idCardOcrCommonBO.setCuid(applyRequest.getCuid());
        idCardOcrCommonBO.setOcrSceneType(OcrSceneType.APPLY);
        IdentificationInfo identificationInfo = new IdentificationInfo();
        IdentificationInfoReq identificationInfoBO = applyRequest.getIdentificationInfoBO();
        if (identificationInfoBO != null && StringUtils.isNotBlank(identificationInfoBO.getIdentificationNo())) {
            identificationInfo.setIdentificationNo(identificationInfoBO.getIdentificationNo());
        }
        identificationInfo.setIdCardFrontBase64(idCardFrontImg.getImgBase64());
        identificationInfo.setIdCardBackBase64(idCardBackImg.getImgBase64());
        idCardOcrCommonBO.setIdentificationInfo(identificationInfo);
        return idCardOcrCommonBO;
    }
}
