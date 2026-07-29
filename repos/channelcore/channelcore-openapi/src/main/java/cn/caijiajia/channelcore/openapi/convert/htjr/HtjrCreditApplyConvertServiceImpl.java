package cn.caijiajia.channelcore.openapi.convert.htjr;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.*;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.openapi.constant.htjr.HtjrFileTypeEnum;
import cn.caijiajia.channelcore.openapi.constant.htjr.HtjrRelationEnum;
import cn.caijiajia.channelcore.openapi.entity.htjr.HtjrFileInfo;
import cn.caijiajia.channelcore.openapi.entity.htjr.HtjrRelationInfo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;



/**
 * <pre>
 * oppo用户进件
 * </pre>
 *
 * @author xiayu
 */

/**
 *
 */
@Service
@Slf4j
public class HtjrCreditApplyConvertServiceImpl implements IConvertService {

    @Override
    public String scene() {
        return RouteKey.CREDIT_APPLY;
    }

    /**
     * 将内部请求转换为RestFul API请求。
     * 此方法主要用于将内部业务请求转换为符合RestFul风格的API请求对象，特别处理了文件信息和扩展数据的设置。
     *
     * @param req 内部业务请求对象，可能包含各种业务数据。
     * @param requestBody 用于封装API请求体的对象，此处特指信用申请请求。
     * @return 返回转换后的信用申请请求对象，该对象符合RestFul API的请求格式。
     */
    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        CreditApplyRequest creditApplyRequest = (CreditApplyRequest) requestBody;
        //处理活体照片、ocr、联系人信息
        checkAndEnhanceParam(req, creditApplyRequest);
        // 防止文件过大，置空
        JSONObject jsonObject = JSON.parseObject(req.toString());
        JSONPath.set(jsonObject, "$.params.fileInfos", Collections.emptyList());

        Map<String, Object> extendData = new HashMap<>();
        extendData.put("originRequest", jsonObject);
        // 将扩展数据设置到信用申请请求中。
        creditApplyRequest.setExtendData(extendData);
        return creditApplyRequest;
    }

    /**
     * 将响应数据转换为DTO（数据传输对象）。
     * 此方法用于处理特定类型的响应转换，其中涉及到将申请编号应用于响应数据的特定字段。
     *
     * @param responseBody 表示响应体的默认结构，可能包含一些通用的响应信息。
     * @param resp 原始响应对象，需要对其进行转换或修改以适应DTO的结构。
     * @param request 表示请求的对象，这里被强制转换为特定类型的请求，以便从中提取必要的信息。
     * @return 返回转换后的响应对象，该对象已准备好被进一步处理或返回给客户端。
     */
    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        CreditApplyRequest creditApplyRequest = (CreditApplyRequest) request;
        JSONPath.set(resp,"$.data.outOrderNo",creditApplyRequest.getApplyNo());
       return resp;
    }

    /**
     * 获取渠道名称
     *
     * @return String 返回渠道名称
     */
    @Override
    public String channel() {
        return SystemConstant.HTJR_ROUTENAME;
    }

    private void checkAndEnhanceParam(Object req, CreditApplyRequest creditApplyRequest) {
        log.warn("applyNo[{}],enhanceCreditInfo", creditApplyRequest.getApplyNo());
        String string = req.toString();
        // 联系人信息
        String fileInfosStr = JSONPath.read(string, "$.params.fileInfos", String.class);
        String relationInfoStr = JSONPath.read(string, "$.params.relationInfos", String.class);
        List<HtjrFileInfo> fileInfos = JSON.parseArray(fileInfosStr, HtjrFileInfo.class);
        List<HtjrRelationInfo> relationInfos = JSON.parseArray(relationInfoStr, HtjrRelationInfo.class);
        // 补充活体照片
        enhanceFaceInfo(fileInfos, creditApplyRequest);
        // 补充ocr信息
        enhanceIdentificationInfo(fileInfos, creditApplyRequest);
        if(CollectionUtils.isNotEmpty(relationInfos)) {
            // 补充联系人信息
            enhanceContactInfo(relationInfos, creditApplyRequest);
        }
    }

    /**
     * 补充联系人信息
     * @param relationInfos fileInfos
     * @param creditApplyRequest creditApplyRequest
     */
    public void enhanceContactInfo(List<HtjrRelationInfo> relationInfos, CreditApplyRequest creditApplyRequest) {
        ContactInfoReq.ContactInfoReqBuilder builder= ContactInfoReq.builder();
        if(CollectionUtils.isNotEmpty(relationInfos)){
            builder.closeName(relationInfos.get(0).getName())
                    .closeMobile(relationInfos.get(0).getMobileNo())
                    .contactRelFst(HtjrRelationEnum.valueFrom(relationInfos.get(0).getRelation()))
                    .commonName(relationInfos.size() > 1 ? relationInfos.get(1).getName() : "")
                    .commonMobile(relationInfos.size() > 1 ? relationInfos.get(1).getMobileNo() : "")
                    .contactRelSec(relationInfos.size() > 1 ? HtjrRelationEnum.valueFrom(relationInfos.get(1).getRelation()) : "");
        }
        ContactInfoReq contactInfoReq = builder.build();
        creditApplyRequest.setContactInfoBO(contactInfoReq);
    }

    /**
     *  补充ocr信息
     * @param fileInfos fileInfos
     * @param creditApplyRequest creditApplyRequest
     */
    public void enhanceIdentificationInfo(List<HtjrFileInfo> fileInfos, CreditApplyRequest creditApplyRequest) {
        IdentificationInfoReq identificationInfoBO = creditApplyRequest.getIdentificationInfoBO();
        HtjrFileInfo cardFrontPhotoFile = getFileInfoByType(fileInfos, HtjrFileTypeEnum.CARD_FRONT_PHOTO);
        HtjrFileInfo cardBackPhotoFile = getFileInfoByType(fileInfos, HtjrFileTypeEnum.CARD_BACK_PHOTO);
        if (cardFrontPhotoFile != null && StringUtils.isNotBlank(cardFrontPhotoFile.getFileUrl())) {
            ImageInfoReq frontPhoto = ImageInfoReq.builder().filePath(cardFrontPhotoFile.getFileUrl()).build();
            identificationInfoBO.setIdCardFront(frontPhoto);
        } else {
            log.warn("applyNo[{}],idCardFront is empty", creditApplyRequest.getApplyNo());
            throw new ParamCheckException("idCardFront is empty");
        }

        if (cardBackPhotoFile != null && StringUtils.isNotBlank(cardBackPhotoFile.getFileUrl())) {
            ImageInfoReq backPhoto = ImageInfoReq.builder().filePath(cardBackPhotoFile.getFileUrl()).build();
            identificationInfoBO.setIdCardBack(backPhoto);
        } else {
            log.warn("applyNo[{}],idCardBack is empty", creditApplyRequest.getApplyNo());
            throw new ParamCheckException("idCardBack is empty");
        }
    }

    /**
     * 补充人脸信息
     * @param fileInfos fileInfos
     * @param creditApplyRequest creditApplyRequest
     */
    public void enhanceFaceInfo(List<HtjrFileInfo> fileInfos, CreditApplyRequest creditApplyRequest) {
        FaceInfoReq faceInfoBo = new FaceInfoReq();
        creditApplyRequest.setFaceInfoBO(faceInfoBo);
        HtjrFileInfo frontPhotoFile = getFileInfoByType(fileInfos, HtjrFileTypeEnum.FRONT_PHOTO);
        if (frontPhotoFile != null && StringUtils.isNotBlank(frontPhotoFile.getFileUrl())) {
            ImageInfoReq frontPhoto = ImageInfoReq.builder().filePath(frontPhotoFile.getFileUrl()).build();
            faceInfoBo.setFacePhoto(frontPhoto);
        } else {
            log.warn("applyNo[{}],人脸照片为空", creditApplyRequest.getApplyNo());
            throw new ParamCheckException("人脸照片为空");
        }
    }

    /**
     * 根据文件类型获取文件
     * @param fileInfos
     * @param htjrFileTypeEnum
     * @return
     */
    private HtjrFileInfo getFileInfoByType(List<HtjrFileInfo> fileInfos, HtjrFileTypeEnum htjrFileTypeEnum) {
        List<HtjrFileInfo> currentFileInfos = fileInfos.stream().filter(htjrFileInfo -> htjrFileTypeEnum == htjrFileInfo.getType()).collect(Collectors.toList());
        return CollectionUtils.isNotEmpty(currentFileInfos) ? currentFileInfos.get(0) : null;
    }
}
