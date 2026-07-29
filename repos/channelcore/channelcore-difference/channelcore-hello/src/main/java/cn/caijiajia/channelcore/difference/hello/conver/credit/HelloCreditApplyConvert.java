package cn.caijiajia.channelcore.difference.hello.conver.credit;

import java.util.List;
import java.util.Map;

import javax.annotation.Resource;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;

import cn.caijiajia.applycenter.common.constant.ApplyEducationEnum;
import cn.caijiajia.applycenter.common.constant.ApplyMarriageEnum;
import cn.caijiajia.applycenter.common.resp.api.ApplyResp;
import cn.caijiajia.channelcore.difference.hello.constants.HelloSystemConstant;
import cn.caijiajia.channelcore.difference.hello.conver.HelloGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.credit.HelloCreditApplyRequest;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.credit.HelloCreditApplyResponse;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ContactInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.DeviceInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.FaceInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.IdentificationInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.LBSInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.UserBaseInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.FileService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.PhotoTypeEnum;
import cn.caijiajia.channelcore.service.util.ValidateUtil;


/**
 * @author xun.wang
 * @description CreditApplyConvert
 * @date 2020/7/22 1:58 下午
 */
@HttpHandlerConvertor(routeName =HelloSystemConstant.RouteName_Code,routeKey = "creditApply")
public class HelloCreditApplyConvert extends HelloGroovyHttpConvertor {

    @Autowired
    private FileService fileService;
    @Resource
    private ConfigsUtil configsUtil;

    @Override
    public Request convertorToRequest(Object obj) {
        HelloCreditApplyRequest helloCreditApplyRequest=JSON.parseObject(obj.toString(), HelloCreditApplyRequest.class);
        String channel=HttpReqContextLocal.getChannel();
        JSONObject channelParam=configsUtil.getChannelParam(channel);

        if(StringUtils.isBlank(helloCreditApplyRequest.getProductId())){
            helloCreditApplyRequest.setProductId(channelParam.getString("productId"));
        }
        ValidateUtil.validate(helloCreditApplyRequest);
        JSONArray notBlankArray =channelParam.getJSONArray("riskDataNotBlank");
        if(CollectionUtils.isNotEmpty(notBlankArray)){
            JSONObject riskData=helloCreditApplyRequest.getRiskData();
            notBlankArray.toJavaList(String.class).forEach(item->{
                String val=riskData.getString(item);
                if(StringUtils.isBlank(val)){
                    logger.warn("授信提交设备信息:{} 为空..",item);
                    throw new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR);
                }
            });
        }

        //设备信息仅仅支持iOS或Android，否则会导致风控卡件
        JSONObject riskData = helloCreditApplyRequest.getRiskData();
        if (!"ios".equals(riskData.getString("os").toLowerCase()) && !"android".equals(riskData.getString("os").toLowerCase())) {
            logger.warn("设备信息中OS仅支持iOS或Android");
            throw new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR);
        }


        CreditApplyRequest applyRequest=convertCreidtApplyRequest(helloCreditApplyRequest);
        return applyRequest;
    }
    static final ImmutableMap<String,Integer> codeMap=ImmutableMap.of("S",0, "F",2);

    @Override
    public Response convertToDto(Object obj) {
        ApplyResp applyResp=(ApplyResp)HttpReqContextLocal.getArgs().get("applyResp");

        DefaultResponseBody responseBody=(DefaultResponseBody)obj;

        HelloCreditApplyResponse creditApplyResponse=new HelloCreditApplyResponse();
        creditApplyResponse.setResult(codeMap.get(responseBody.getResult()));
        creditApplyResponse.setErrMsg(responseBody.getReasonMsg());
        creditApplyResponse.setCreditId(null!=applyResp?applyResp.getLawId():null);

        return creditApplyResponse;
    }

    private CreditApplyRequest convertCreidtApplyRequest(HelloCreditApplyRequest request){
        String channel=HttpReqContextLocal.getChannel();
        CreditApplyRequest applyRequest=CreditApplyRequest.builder()
                .cuid(request.getOpenId())
                .applyNo(request.getCreditApplyId())
                .build();


        UserBaseInfoReq userBaseInfo =UserBaseInfoReq.builder()
                .mobile(request.getMobileNo())
                .auditMobile(request.getMobileNo())
                .identificationNo(request.getIdno())
                .name(request.getCustName())
                .sex(request.getCertGender())
                .educationEnum(convertEducationEnum(request.getEducation()))
                .residenceAddress(request.getAddress())
                .build();

        HelloCreditApplyRequest.CreditApplyImages applyImages =request.getImages();

        /// 身份证-正面
        ImageInfoReq idCardFront = conventPhoto(applyImages.getIdCardFrontInfo(),channel,PhotoTypeEnum.IDCARDPHOTO);
        /// 身份证-反面
        ImageInfoReq idCardBack = conventPhoto(applyImages.getIdCardBackInfo(),channel,PhotoTypeEnum.IDCARDPHOTO);
        String certSignDate=request.getCertSignDate().replace("-","");
        String certValidate=request.getCertValidate().replace("-","");

        //身份证信息
        IdentificationInfoReq identificationInfo=IdentificationInfoReq.builder()
                .identificationNo(request.getIdno())
                .name(request.getCustName())
                .identificationAddress(request.getCertAddress())
                .validDate(certSignDate+"-"+certValidate)
                .nation(request.getCertEthnic())
                .issueGroup(request.getCertIssueAuthority())
                .idCardBack(idCardBack)
                .idCardFront(idCardFront)
                .build();

        ImageInfoReq facePhoto =conventPhoto(applyImages.getLivingImageInfos(),channel,PhotoTypeEnum.FACEPHOTO);

        //人脸识别信息
        FaceInfoReq faceInfoBO = FaceInfoReq.builder()
                .facePhoto(facePhoto)
                .photo1(facePhoto)
                .photo2(facePhoto)
                .photo3(facePhoto)
                .photo4(facePhoto)
                .identifyScore(request.getFacePoint())
                .hackScore(request.getFacePoint())
//                .supplier(request.getFaceSource())
                .supplier("TC")//腾讯云传TC
                .build();

        //联系人信息
        ContactInfoReq contactInfoReq = convertContactInfo(request.getContacts()) ;

        JSONObject riskData=request.getRiskData();
        //地理位置信息
        LBSInfoReq lbsInfoReq=LBSInfoReq.builder()
//                .type(riskData.getString("type"))
                .meridian(riskData.getString("longitude"))
                .parallel(riskData.getString("latitude"))
//                .country(riskData.getString("country"))
                .province(riskData.getString("province"))
                .city(riskData.getString("city"))
//                .district(riskData.getString("district"))
                .countryTown(riskData.getString("district"))
                .detailAddress(riskData.getString("streetNumber"))
                .ip(riskData.getString("realIP"))
//                riskData.getString("isProxy")
                .build();

        //设备信息
        DeviceInfoReq deviceInfoReq = DeviceInfoReq.builder()
                .imei(riskData.getString("imei"))
                .clientMac(riskData.getString("mac"))
                .androidId(riskData.getString("AndroidID"))
//                .osType(riskData.getString("deviceType"))
                .osVersion(riskData.getString("deviceVersion"))
                .imsi(riskData.getString("imsi"))
//                .networkType(riskData.getString("networkType"))
                .isRoot(riskData.getString("hasRoot"))
                .osName(riskData.getString("os"))
                .iccid(riskData.getString("iccid"))
                .idfaUuid(riskData.getString("idfa"))
                .isJailBreak(riskData.getString("isJailBreak"))
                .ssid(riskData.getString("ssid"))
                .bssi(riskData.getString("bssid"))

                //2020-10-29加
                .brand(riskData.getString("manufacturer"))
                .model(riskData.getString("deviceModel"))
                .networkType(riskData.getString("network"))
                .osType(riskData.getString("os"))
                .networkType(riskData.getString("network"))
                .channel(HttpReqContextLocal.getChannel())


//                .manufacturer(riskData.getString("deviceBuildVersion"))
//                .manufacturer(riskData.getString("handsetMarker"))
//                .brand(riskData.getString("handsetBrand"))
//                .innerAppVersion(riskData.getString("handsetVersion"))
//                .imsi(riskData.getString("imsi"))
//                .networkType(riskData.getString("networkType"))
//                .isRoot(riskData.getString("hasRoot"))
//                .osType(riskData.getString("os"))
//                .iccid(riskData.getString("iccid"))
                //.boottime(riskData.getString("boottime))
//                .isEmulator(riskData.getString("isEmulator"))
//                .idfv(riskData.getString("idfv"))
//                .deviceType(riskData.getString("deviceType"))
//                .deviceVersion(riskData.getString("deviceVersion"))
//                .handsetVersion(riskData.getString("handsetVersion"))
//                .isJailBreak(riskData.getString("isJailBreak"))
//                .isOpenGPS(riskData.getString("isOpenGPS"))

                .build();


        applyRequest.setExtendData(riskData);//扩展字段
        applyRequest.setUserBaseInfoBO(userBaseInfo);
        applyRequest.setIdentificationInfoBO(identificationInfo);
        applyRequest.setFaceInfoBO(faceInfoBO);
        applyRequest.setContactInfoBO(contactInfoReq);
        applyRequest.setLbsInfoBO(lbsInfoReq);
        applyRequest.setDeviceInfoBO(deviceInfoReq);

        return applyRequest;
    }

    private ApplyEducationEnum convertEducationEnum (String education) {
        ApplyEducationEnum convertResult = null ;
        if (StringUtils.isBlank(education)){
            return convertResult;
        }
        switch (education) {
            case "10":
                convertResult = ApplyEducationEnum.POSTGRADUATE ;
                break;
            case "20":
                convertResult = ApplyEducationEnum.UNDERGRADUATE ;
                break;
            case "30":
                convertResult = ApplyEducationEnum.JUNIOR_COLLEGE ;
                break;
            case "40":
                convertResult = ApplyEducationEnum.SECONDARY ;
                break;
            case "50":
                convertResult = ApplyEducationEnum.SECONDARY ;
                break;
            case "60":
                convertResult = ApplyEducationEnum.SENIOR_SCHOOL ;
                break;
            case "70":
                convertResult = ApplyEducationEnum.JUNIOR_SCHOOL ;
                break;
            case "80":
            case "90":
            case "99":
                convertResult = ApplyEducationEnum.PRIMARY_SCHOOL ;
                break;
            default:
                logger.error("错误学历值:{}",education);
                break;
        }
        return convertResult ;
    } ;

    private ApplyMarriageEnum convertMarriageEnum(String value) {
        ApplyMarriageEnum convertResult = null ;
        if (StringUtils.isBlank(value)) {
            return convertResult;
        }
        switch (value) {
            case "10":
                convertResult = ApplyMarriageEnum.UN_MARRIAGED;
                break;
            case "20":
                convertResult = ApplyMarriageEnum.MARRIAGED ;
                break;
            default:
                convertResult = ApplyMarriageEnum.OTHERS;
                break;
        }
        return convertResult;
    }
    private ImageInfoReq conventPhoto(String photoUrl, String channel, PhotoTypeEnum photoTypeEnum) {
        ImageInfoReq imageInfoReq = null ;
        try {
            imageInfoReq = fileService.convertToOss(photoUrl,channel, photoTypeEnum);
            return imageInfoReq ;
        } catch (Exception e) {
            logger.error("下载文件上传到oss失败.." , e);
            throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO);
        }
    }

    static final Map<String,String> CONTACT_REL_MAP=Maps.newHashMap();
    static {
        CONTACT_REL_MAP.put("1","配偶");
        CONTACT_REL_MAP.put("2","父母");
        CONTACT_REL_MAP.put("3","子女");
        CONTACT_REL_MAP.put("4","兄弟");
        CONTACT_REL_MAP.put("5","姐妹");
        CONTACT_REL_MAP.put("6","朋友");
        CONTACT_REL_MAP.put("7","其他");

    }

    private ContactInfoReq convertContactInfo (List<HelloCreditApplyRequest.ContactInfo> contactInfoList) {
        if (CollectionUtils.isEmpty(contactInfoList)) {
            return null;
        }
        ContactInfoReq contactInfoReq=ContactInfoReq.builder().build();
        for(int i=0;i<contactInfoList.size();i++){
            HelloCreditApplyRequest.ContactInfo contactInfo=contactInfoList.get(i);
            String contactName=contactInfo.getName();
            String contactMobile=contactInfo.getMobile();
            String contactRel=CONTACT_REL_MAP.get(contactInfo.getKind());
            if(i==0){
                contactInfoReq.setCommonName(contactName);
                contactInfoReq.setCommonMobile(contactMobile);
                contactInfoReq.setContactNameFst(contactName);
                contactInfoReq.setContactNbrFst(contactMobile);
                contactInfoReq.setContactRelFst(contactRel);
            }else if(i==1){
                contactInfoReq.setCloseName(contactName);
                contactInfoReq.setCloseMobile(contactMobile);
                contactInfoReq.setContactNameSec(contactName);
                contactInfoReq.setContactNbrSec(contactMobile);
                contactInfoReq.setContactRelSec(contactRel);
            }else if(i==2){
                contactInfoReq.setContactNameThd(contactName);
                contactInfoReq.setContactNbrThd(contactMobile);
                contactInfoReq.setContactRelThd(contactRel);

            }else if(i==3){
                contactInfoReq.setContactNbrFor(contactMobile);
                contactInfoReq.setContactNameFor(contactName);
                contactInfoReq.setContactRelFor(contactRel);
            }
        }
        return contactInfoReq;
    }

}
