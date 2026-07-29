package cn.caijiajia.channelcore.difference.skzx.conver.credit;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.skzx.config.SkzxAreaConfig;
import cn.caijiajia.channelcore.difference.skzx.constants.SkzxConstants;
import cn.caijiajia.channelcore.difference.skzx.constants.credit.*;
import cn.caijiajia.channelcore.difference.skzx.conver.SkzxGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.skzx.entity.notify.SkzxQficoApplyResponse;
import cn.caijiajia.channelcore.difference.skzx.entity.vo.SkzxArea;
import cn.caijiajia.channelcore.difference.skzx.entity.vo.SkzxGeoInfo;
import cn.caijiajia.channelcore.difference.skzx.entity.vo.SkzxLinkmanInfo;
import cn.caijiajia.channelcore.difference.skzx.entity.vo.SkzxUserInfo;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.credit.SkzxCreditApplyRequest;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.credit.SkzxCreditApplyResponse;
import cn.caijiajia.channelcore.difference.skzx.exception.ParamConvertException;
import cn.caijiajia.channelcore.difference.skzx.service.credit.SkzxCreditImageSaveService;
import cn.caijiajia.channelcore.difference.skzx.service.credit.SkzxQficoService;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.*;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;


/**
 * <pre>
 * 授信请求参数转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Slf4j
@HttpHandlerConvertor(routeName = SystemConstant.SKZX_ROUTENAME, routeKey = "creditApply")
public class SkzxCreditApplyConvertor extends SkzxGroovyHttpConvertor {

    private static final String CREDIT_APPLY_REQUEST = "creditApplyRequest";

    @Autowired
    private SkzxAreaConfig skzxAreaConfig;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private SkzxCreditImageSaveService creditImageSaveService;
    @Autowired
    private SkzxQficoService qficoService;

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        SkzxCreditApplyRequest creditApplyRequest = JSON.parseObject(requestBody, SkzxCreditApplyRequest.class);
        log.info("skzx creditApply {}", creditApplyRequest.getCreditApplyNo());
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(CREDIT_APPLY_REQUEST, creditApplyRequest);
        ValidateUtil.validate(creditApplyRequest);
        return this.convertCreidtApplyRequest(creditApplyRequest);
    }

    @SneakyThrows
    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof DefaultResponseBody, () -> new ParamConvertException("DefaultResponseBody Illegal"));
        DefaultResponseBody responseBody = (DefaultResponseBody) obj;
        if (RespChannelCoreCode.STATUS_S.getCode().equals(responseBody.getResult())) {
            return this.buildCreditApplyResponse()
                    .status(CreditResult.P.name())
                    .build();
        }
        final String reasonCode = responseBody.getReasonCode();
        if (ChannelBusinessErrorEnum.CREDIT_ERROR.getCode().equals(reasonCode)) {
            return this.buildCreditApplyResponse()
                    .status(CreditResult.R.name())
                    .resultCode(CreditReasonCode.ICE3296.name())
                    .resultMsg(CreditReasonCode.ICE3296.getMsg())
                    .build();
        }
        return this.buildCreditApplyResponse()
                .status(CreditResult.R.name())
                .resultCode(CreditReasonCode.ICE3298.name())
                .resultMsg(CreditReasonCode.ICE3298.getMsg())
                .build();
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        if (throwable instanceof BizException || throwable instanceof ServiceException || throwable instanceof TerminationException) {
            return this.buildCreditApplyResponse()
                    .status(CreditResult.R.name())
                    .resultCode(CreditReasonCode.ICE3298.name())
                    .resultMsg(CreditReasonCode.ICE3298.getMsg())
                    .build();
        }
        return super.exceptionConvert(throwable);
    }

    /**
     * 构建响应对象
     *
     * @return
     */
    private SkzxCreditApplyResponse.SkzxCreditApplyResponseBuilder buildCreditApplyResponse() {
        SkzxCreditApplyRequest creditApplyRequest = (SkzxCreditApplyRequest) HttpReqContextLocal.getArgs().get(CREDIT_APPLY_REQUEST);
        return SkzxCreditApplyResponse.builder()
                .userId(creditApplyRequest.getUserId())
                .creditApplyNo(creditApplyRequest.getCreditApplyNo())
                .partnerCreditNo(creditApplyRequest.getCreditApplyNo())
                .statusTime(DateUtil.formatDate(new Date(), DateUtil.SIMPLE_DATE_TIME_FORMAT_ONE));
    }

    /**
     * 授信对象装换
     *
     * @param request
     * @return
     */
    private CreditApplyRequest convertCreidtApplyRequest(SkzxCreditApplyRequest request) {
        String channel = SystemConstant.SKZX_ROUTENAME;
        String lawId = UuidUtil.randomUUID();
        final SkzxUserInfo userInfo = request.getUserInfo();
        final SkzxLinkmanInfo linkmanInfo = request.getLinkmanInfo();
        final SkzxGeoInfo geoInfo = request.getGeoInfo();
        // 保存图片
        creditImageSaveService.saveCreditImageFile(request);
        request.getIdCardOcrInfo().setPositive(null);
        request.getIdCardOcrInfo().setNegative(null);
        request.getFaceInfo().setBest(null);

        //基本信息构建
        UserBaseInfoReq userBaseInfoReq = UserBaseInfoReq.builder()
                .name(userInfo.getName())
                .identificationNo(userInfo.getIdCardNo())
                .mobile(userInfo.getMobile())
                .auditMobile(userInfo.getMobile())
                .educationEnum(Education.valueFrom(userInfo.getEducation()).getEducationEnum())
                .marriageEnum(Marriage.valueFrom(userInfo.getMarriage()).getApplyMarriageEnum())
                .companyName(userInfo.getWorkUnit())
                .residenceAddress(userInfo.getAddrDetail())
                .workType(Nature.valueFrom(userInfo.getJob()).getWorkTyp())
                .build();


        //人脸识别信息
        ChannelConfig channelConfig = configsUtil.fetchChannelConfig(channel, lawId, CommonGraySwitch.CREDIT_CONFIG);
        FaceInfoReq faceInfoBO = FaceInfoReq.builder()
                .supplier(channelConfig.getCreditConfig().getSupplier())
                .build();

        // 定位信息
        LBSInfoReq lbsInfoReq = LBSInfoReq.builder()
                .province(this.convertArea(userInfo.getProvince()))
                .city(this.convertArea(userInfo.getCity()))
                .countryTown(this.convertArea(userInfo.getDistrict()))
                .detailAddress(userInfo.getAddrDetail())
                .meridian(Objects.isNull(geoInfo) ? null : geoInfo.getLongitude())
                .parallel(Objects.isNull(geoInfo) ? null : geoInfo.getLatitude())
                .build();


        // 联系人
        ContactInfoReq contactInfoReq = ContactInfoReq.builder()
                .closeName(linkmanInfo.getNameA())
                .closeMobile(linkmanInfo.getPhoneA())
                .contactNbrFst(linkmanInfo.getPhoneA())
                .contactNameFst(linkmanInfo.getNameA())
                .contactRelFst(RelationShip.valueFrom(linkmanInfo.getRelationshipA()).getRelation())
                .commonName(linkmanInfo.getNameB())
                .commonMobile(linkmanInfo.getPhoneB())
                .contactNameSec(linkmanInfo.getNameB())
                .contactNbrSec(linkmanInfo.getPhoneB())
                .contactRelSec(RelationShip.valueFrom(linkmanInfo.getRelationshipB()).getRelation())
                .build();

        //扩展信息
        Map<String, Object> extendData = new HashMap<>();
        extendData.put("originRequest", request);
        HttpReqContextLocal.getArgs().put(CREDIT_APPLY_REQUEST, request);

        // 申请查询信用分
        JSONObject channelParams=new JSONObject();
        final SkzxQficoApplyResponse skzxQficoApplyResponse = qficoService.qficoCreditApply(lawId, request.getCreditApplyNo(), userInfo);
        channelParams.put(SkzxConstants.API_APPEN_AUDIT_SKZX_QFICO_CREDIT_APPLY_RESULT,
                Optional.ofNullable(skzxQficoApplyResponse).map(SkzxQficoApplyResponse::getAssessResult).orElse(null));

        channelParams.put(SkzxConstants.R_CHANNELCORE_R_SKZX_CREDIT_FLOWTYPE_MARK,
                StringUtils.isNotBlank(request.getFlowType())?request.getFlowType():"NORMAL");

        return CreditApplyRequest.builder()
                .cuid(request.getUserId())
                .applyNo(request.getCreditApplyNo())
                .userBaseInfoBO(userBaseInfoReq)
                .faceInfoBO(faceInfoBO)
                .lbsInfoBO(lbsInfoReq)
                .contactInfoBO(contactInfoReq)
                .extendData(extendData)
                .userId(request.getUserId())
                .channel(channel)
                .lawId(lawId)
                .channelParams(channelParams)
                .build();
    }

    /**
     * 映射areaCode
     *
     * @param areaCode
     * @return
     */
    private String convertArea(String areaCode) {
        final Map<String, SkzxArea> skzxAreaMap = skzxAreaConfig.getSkzxAreaMap();
        if (skzxAreaMap.containsKey(areaCode)) {
            return skzxAreaMap.get(areaCode).getName();
        }
        return null;
    }

}
