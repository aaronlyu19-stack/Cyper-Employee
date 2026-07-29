package cn.caijiajia.channelcore.difference.yzf.conver.credit;

import cn.caijiajia.applycenter.common.constant.ApplyEducationEnum;
import cn.caijiajia.applycenter.common.constant.ApplyMarriageEnum;
import cn.caijiajia.channelcore.difference.yzf.constants.YzfSystemConstant;
import cn.caijiajia.channelcore.difference.yzf.conver.YzfGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.yzf.entity.webvo.credit.YzfCreditApplyRequest;
import cn.caijiajia.channelcore.difference.yzf.enums.ContactRelationEnum;
import cn.caijiajia.channelcore.difference.yzf.enums.WorkTypeEnum;
import cn.caijiajia.channelcore.difference.yzf.service.YzfUserImageService;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.*;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utilities.encrptor.des.MD5Util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Optional;


@HttpHandlerConvertor(routeName = YzfSystemConstant.RouteName_Code,routeKey = "creditApply")
public class YzfCreditApplyConvert extends YzfGroovyHttpConvertor {

    @Autowired
    private YzfUserImageService yzfUserImageService;

    @Resource
    private ConfigsUtil configsUtil;

    private static final String SWITCH_APPLY_ROUTE="Y";

    @Override
    public Request convertorToRequest(Object obj) {
        YzfCreditApplyRequest creditApplyRequest = JSON.parseObject(obj.toString(), YzfCreditApplyRequest.class);
        ValidateUtil.validate(creditApplyRequest);
        CreditApplyRequest applyRequest = convertCreidtApplyRequest(creditApplyRequest);
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		MD5Util.md5Hex(Optional.ofNullable(applyRequest).map(CreditApplyRequest::getIdentificationInfoBO)
        				.map(IdentificationInfoReq::getIdentificationNo).orElse("")));
        return applyRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        DefaultResponseBody responseBody = (DefaultResponseBody) obj;
        return responseBody;
    }

    private CreditApplyRequest convertCreidtApplyRequest(YzfCreditApplyRequest request) {
        String channel = HttpReqContextLocal.getChannel();
        JSONObject channelParam=configsUtil.getChannelParam(channel);
        YzfCreditApplyRequest.UserBaseInfo userBaseInfo = request.getUserBaseInfo();
        //身份证信息
        YzfCreditApplyRequest.IdentificationInfo identificationInfo = request.getIdentificationInfo();
        //人脸信息
        YzfCreditApplyRequest.FaceInfo faceInfo = request.getFaceInfo();
        //联系人信息
        YzfCreditApplyRequest.ContactInfo contactInfo = request.getContactInfo();
        //信用卡
        YzfCreditApplyRequest.CreditCardInfo credictCardInfo = request.getCredictCardInfo();
        //地址信息
        YzfCreditApplyRequest.LocationInfo locationInfo = request.getLocationInfo();
        //设备信息
        YzfCreditApplyRequest.DeviceInfo deviceInfo = request.getDeviceInfo();
        //基本信息构建
        UserBaseInfoReq userBaseInfoReq = UserBaseInfoReq.builder()
                .name(identificationInfo.getName())
                .identificationNo(identificationInfo.getIdentificationNo())
                .mobile(userBaseInfo.getMobile())
                .auditMobile(userBaseInfo.getMobile())
                .educationEnum(ApplyEducationEnum.valueOf(userBaseInfo.getEducationEnum()))
                .marriageEnum(ApplyMarriageEnum.valueOf(userBaseInfo.getMarriageEnum()))
                .companyName(userBaseInfo.getCompanyName())
                .email(userBaseInfo.getEmail())
                .workType(WorkTypeEnum.valueOf("WORK" + userBaseInfo.getOccupation()).getDesc())
                .build();

        //转换用户图片
        ImageInfoReq certFrontImageId=null;
        ImageInfoReq certBackImageId=null;
        ImageInfoReq faceReconImageId=null;
        if(!SWITCH_APPLY_ROUTE.equals(channelParam.getString("switchApplyRoute"))){
            //转换用户图片
            Map<String, ImageInfoReq> userImages = yzfUserImageService.getUserImages(
                    faceInfo.getFacePhoto(), identificationInfo.getIdcardFront(), identificationInfo.getIdcardBack()
            );
            certFrontImageId=userImages.get("certFrontImageId");
            certBackImageId=userImages.get("certBackImageId");
            faceReconImageId=userImages.get("faceReconImageId");
        }

        IdentificationInfoReq identificationInfoReq = IdentificationInfoReq.builder()
                .identificationNo(identificationInfo.getIdentificationNo())
                .name(identificationInfo.getName())
                .identificationAddress(identificationInfo.getIdentificationAddress())
                .validDate(identificationInfo.getValidDate())
                .nation(identificationInfo.getNation())
                .issueGroup(identificationInfo.getIssueGroup())
                .idCardFront(certFrontImageId)
                .idCardBack(certBackImageId)
                .build();
        //人脸识别信息
        FaceInfoReq faceInfoBO = FaceInfoReq.builder()
                .facePhoto(faceReconImageId)
                .photo1(faceReconImageId)
                .photo2(faceReconImageId)
                .photo3(faceReconImageId)
                .photo4(faceReconImageId)
                .identifyScore(faceInfo.getIdentifyScore())
                .hackScore(faceInfo.getHackScore())
                .supplier(channelParam.getString("supplier"))
                .build();
        //地理位置信息
        LBSInfoReq lbsInfoReq = new LBSInfoReq();
        lbsInfoReq.setProvince(locationInfo.getLiveProvince());
        lbsInfoReq.setCity(locationInfo.getLiveCity());
        lbsInfoReq.setCountryTown(locationInfo.getLiveArea());
        //获取经纬度必须生成uid，所以再推送风控之前调用资信推送位置信息并且获取经纬度
//        lbsInfoReq.setMeridian(locationInfo.getMeridian());
//        lbsInfoReq.setParallel(locationInfo.getParallel());
        lbsInfoReq.setIp(locationInfo.getIp());
        lbsInfoReq.setDetailAddress(locationInfo.getLiveDetailAddress());

        // 创建一个DeviceInfoReq对象，如果deviceInfo不为空，则使用其信息填充
        DeviceInfoReq deviceInfoReq = new DeviceInfoReq();
        if (deviceInfo != null) {
            // 使用Builder模式构建DeviceInfoReq对象
            deviceInfoReq = DeviceInfoReq.builder()
                    // 对品牌名称进行截取，最多保留39个字符
                    .brand(subDeviceInfo(deviceInfo.getBrand(), 39))
                    // 直接使用设备的OS类型
                    .osType(deviceInfo.getOsType())
                    // 使用设备型号
                    .model(deviceInfo.getModel())
                    // 对IMEI号进行截取，最多保留29个字符
                    .imei(subDeviceInfo(deviceInfo.getImei(), 29))
                    // 使用Android ID
                    .androidId(deviceInfo.getAndroidId())
                    // 使用设备ID
                    .deviceId(deviceInfo.getDeviceId())
                    // 使用IDFA UUID
                    .idfaUuid(deviceInfo.getIdfaUuid())
                    // 使用网络状态作为网络类型
                    .networkType(deviceInfo.getNetworkStatus())
                    // 添加渠道信息
                    .channel(channel)
                    // 结束构建
                    .build();
        }
        ContactInfoReq contactInfoReq = convertContactInfo(contactInfo);

        DebitCardInfoReq debitCardInfoReq = null;
        if (credictCardInfo != null) {
            debitCardInfoReq = DebitCardInfoReq.builder()
                    .cardNo(credictCardInfo.getCardNo())
                    .cardType("DEBIT")
                    .reservedMobile(credictCardInfo.getUserMobile())
                    .build();
        }

        JSONObject extendData=new JSONObject();
        extendData.put("originRequest",request);

        CreditApplyRequest applyRequest = CreditApplyRequest.builder()
                .cuid(request.getUserId())
                .applyNo(request.getApplyNo())
                .userBaseInfoBO(userBaseInfoReq)
                .identificationInfoBO(identificationInfoReq)
                .faceInfoBO(faceInfoBO)
                .contactInfoBO(contactInfoReq)
                .deviceInfoBO(deviceInfoReq)
                .lbsInfoBO(lbsInfoReq)
                .debitCardInfoBo(debitCardInfoReq)
                //.bindCardType("DEBIT")
                .extendData(extendData)
                .build();

        return applyRequest;
    }


    private ContactInfoReq convertContactInfo(YzfCreditApplyRequest.ContactInfo contactInfo) {
        if (null == contactInfo) {
            return null;
        }
        ContactInfoReq contactInfoReq = ContactInfoReq.builder()
                .closeName(contactInfo.getCloseName())
                .closeMobile(contactInfo.getCloseMobile())
                .contactRelFst(StringUtils.isNotBlank(contactInfo.getCloseRelationship())?ContactRelationEnum.valueOf("RELATION" + contactInfo.getCloseRelationship()).getDesc():null)
                .commonName(contactInfo.getCommonName())
                .commonMobile(contactInfo.getCommonMobile())
                .contactRelSec(StringUtils.isNotBlank(contactInfo.getCommonRelationship())?ContactRelationEnum.valueOf("RELATION" + contactInfo.getCommonRelationship()).getDesc():null)
                .build();

        return contactInfoReq;
    }

    private String subDeviceInfo(String info, int length) {
        if (StringUtils.isNotBlank(info) && info.length() > length) {
            return info.substring(info.length() - length);
        } else {
            return info;
        }
    }
}
