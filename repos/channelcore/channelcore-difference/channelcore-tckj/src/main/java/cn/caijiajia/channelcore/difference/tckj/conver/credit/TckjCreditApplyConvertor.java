package cn.caijiajia.channelcore.difference.tckj.conver.credit;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.tckj.constants.credit.*;
import cn.caijiajia.channelcore.difference.tckj.conver.TckjGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.credit.TckjCreditApplyRequest;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.credit.TckjCreditApplyRequest.*;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.credit.TckjCreditApplyResponse;
import cn.caijiajia.channelcore.difference.tckj.exception.ParamConvertException;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.*;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.SneakyThrows;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

import static cn.caijiajia.channelcore.utils.DateUtil.SECOND_DATE_FORMAT;
import static cn.caijiajia.channelcore.utils.DateUtil.THIRD_DATE_FORMAT;


/**
 * <pre>
 * 授信请求参数转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@HttpHandlerConvertor(routeName = SystemConstant.TCKJ_ROUTENAME, routeKey = "creditApply")
public class TckjCreditApplyConvertor extends TckjGroovyHttpConvertor {

    private static final String LONG_TERM_DESC = "长期";
    private static final String LONG_TERM_VALUE = "20991231";

    @Autowired
    private ConfigsUtil configsUtil;

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        TckjCreditApplyRequest creditApplyRequest = JSON.parseObject(requestBody, TckjCreditApplyRequest.class);
        ValidateUtil.validate(creditApplyRequest);
        return this.convertCreidtApplyRequest(creditApplyRequest);
    }

    @SneakyThrows
    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof DefaultResponseBody, () -> new ParamConvertException("DefaultResponseBody Illegal"));
        DefaultResponseBody responseBody = (DefaultResponseBody) obj;
        if (RespChannelCoreCode.STATUS_S.getCode().equals(responseBody.getResult())) {
            return TckjCreditApplyResponse.builder().status(CreditApplyStatus.ALLOW.getCode()).build();
        }
        return TckjCreditApplyResponse.builder().status(CreditApplyStatus.REJECT.getCode()).build();
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        if (throwable instanceof BizException || throwable instanceof ServiceException || throwable instanceof TerminationException) {
            return TckjCreditApplyResponse.builder().status(CreditApplyStatus.REJECT.getCode()).build();
        }
        return super.exceptionConvert(throwable);
    }

    /**
     * 授信对象装换
     *
     * @param request
     * @return
     */
    private CreditApplyRequest convertCreidtApplyRequest(TckjCreditApplyRequest request) {
        String channel = SystemConstant.TCKJ_ROUTENAME;
        String lawId = UuidUtil.randomUUID();
        OrderInfo orderInfo = request.getOrderInfo();
        AddInfo addInfo = request.getAddInfo();
        UserInfo userInfo = addInfo.getUserInfo();
        IdcardInfo idcardInfo = addInfo.getIdcardInfo();
        LivingInfo livingInfo = addInfo.getLivingInfo();
        Device device = addInfo.getDevice();

        //基本信息构建
        UserBaseInfoReq userBaseInfoReq = UserBaseInfoReq.builder()
                .name(orderInfo.getUserName())
                .identificationNo(orderInfo.getIdCard())
                .mobile(orderInfo.getPhone())
                .auditMobile(orderInfo.getPhone())
                .educationEnum(Education.valueFrom(userInfo.getEducation()).getEducationEnum())
                .marriageEnum(Marriage.valueFrom(userInfo.getMarriage()).getApplyMarriageEnum())
                .companyName(userInfo.getCompanyAddress())
                .workType(Nature.valueFrom(userInfo.getNature()).getWorkTyp())
                .residenceAddress(userInfo.getProvince() + userInfo.getCity() + userInfo.getArea() + userInfo.getAddress())
                .birthDay(userInfo.getBirthday())
                .sex(this.fetchOcrResult(idcardInfo.getOcrGender()))
                .build();

        //身份证信息
        String ocrValidDateStart = this.parseOcrValidDate(this.fetchOcrResult(idcardInfo.getOcrValidDateStart()));
        String ocrValidDateEnd = this.parseOcrValidDate(this.fetchOcrResult(idcardInfo.getOcrValidDateEnd()));
        String validDate = null;
        if (StringUtils.isNoneBlank(ocrValidDateStart, ocrValidDateEnd)) {
            validDate = ocrValidDateStart + "-" + ocrValidDateEnd;
        }
        IdentificationInfoReq identificationInfoReq = IdentificationInfoReq.builder()
                .identificationNo(orderInfo.getIdCard())
                .name(orderInfo.getUserName())
                .identificationAddress(this.fetchOcrResult(idcardInfo.getOcrAddress()))
                .validDate(validDate)
                .nation(this.fetchOcrResult(idcardInfo.getOcrNationality()))
                .issueGroup(this.fetchOcrResult(idcardInfo.getOcrIssuedBy()))
                .build();

        //人脸识别信息
        ChannelConfig channelConfig = configsUtil.fetchChannelConfig(channel, lawId, CommonGraySwitch.CREDIT_CONFIG);
        FaceInfoReq faceInfoBO = FaceInfoReq.builder()
                .identifyScore(livingInfo.getLivingScore())
                .supplier(channelConfig.getCreditConfig().getSupplier())
                .build();

        // 定位信息
        String ip = Optional.ofNullable(device).map(Device::getIp).orElse(null);
        LBSInfoReq lbsInfoReq = LBSInfoReq.builder()
                .province(userInfo.getProvince())
                .city(userInfo.getCity())
                .countryTown(userInfo.getAddress())
                .ip(ip)
                .detailAddress(userInfo.getAddress())
                .build();

        // 设备信息
        DeviceInfoReq deviceInfoReq = DeviceInfoReq.builder()
                .brand(Optional.ofNullable(device).map(Device::getBrand).orElse(null))
                .osType(Optional.ofNullable(device).map(Device::getOs).orElse(null))
                .model(Optional.ofNullable(device).map(Device::getModel).orElse(null))
                .imei(Optional.ofNullable(device).map(Device::getImei).orElse(null))
                .deviceId(Optional.ofNullable(device).map(Device::getDeviceId).orElse(null))
                .networkType(Optional.ofNullable(device).map(Device::getNetworkType).orElse(null))
                .osVersion(Optional.ofNullable(device).map(Device::getOsVersion).orElse(null))
                .idfaUuid(Optional.ofNullable(device).map(Device::getIdfa).orElse(null))
                .clientMac(Optional.ofNullable(device).map(Device::getMac).orElse(null))
                .clientIp(ip)
                .channel(channel)
                .build();

        // 联系人
        List<Relation> relations = userInfo.getRelation();
        Optional<Relation> relationClosed = relations.stream().filter(relation -> RelationShip.isClosed(relation.getRelationShip())).findFirst();
        Optional<Relation> relationCommon = relations.stream().filter(relation -> !RelationShip.isClosed(relation.getRelationShip())).findFirst();
        ContactInfoReq contactInfoReq = ContactInfoReq.builder()
                .closeName(relationClosed.map(Relation::getRelationName).orElse(null))
                .closeMobile(relationClosed.map(Relation::getRelationPhone).orElse(null))
                .contactNbrFst(relationClosed.map(Relation::getRelationPhone).orElse(null))
                .contactNameFst(relationClosed.map(Relation::getRelationName).orElse(null))
                .contactRelFst(relationClosed.map(Relation::getRelationShip).map(RelationShip::valueFrom).map(RelationShip::getRelation).orElse(null))
                .commonName(relationCommon.map(Relation::getRelationName).orElse(null))
                .commonMobile(relationCommon.map(Relation::getRelationPhone).orElse(null))
                .contactNameSec(relationCommon.map(Relation::getRelationName).orElse(null))
                .contactNbrSec(relationCommon.map(Relation::getRelationPhone).orElse(null))
                .contactRelSec(relationCommon.map(Relation::getRelationShip).map(RelationShip::valueFrom).map(RelationShip::getRelation).orElse(null))
                .build();

        //扩展信息
        Map<String, Object> extendData = new HashMap<>();
        extendData.put("originRequest", request);

        return CreditApplyRequest.builder()
                .cuid(request.getOpenId())
                .applyNo(String.valueOf(request.getOrderId()))
                .userBaseInfoBO(userBaseInfoReq)
                .identificationInfoBO(identificationInfoReq)
                .faceInfoBO(faceInfoBO)
                .lbsInfoBO(lbsInfoReq)
                .contactInfoBO(contactInfoReq)
                .deviceInfoBO(deviceInfoReq)
                .extendData(extendData)
                .userId(request.getOpenId())
                .channel(channel)
                .lawId(lawId)
                .build();
    }

    /**
     * 解析ocr信息
     *
     * @param ocrInfo
     * @return
     */
    private String fetchOcrResult(String ocrInfo) {
        if (StringUtils.isNotBlank(ocrInfo)) {
            JSONObject jsonObject = JSONObject.parseObject(ocrInfo);
            return jsonObject.getString("result");
        }
        return null;
    }

    /**
     * 将身份证ocr中有效期格式转换
     *
     * @param ocrDate
     * @return
     */
    @SneakyThrows
    private String parseOcrValidDate(String ocrDate) {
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
}
