package cn.caijiajia.channelcore.difference.defaults.conver.credit;

import javax.validation.Validator;

import org.springframework.beans.factory.annotation.Autowired;

import com.alibaba.fastjson.JSON;

import cn.caijiajia.applycenter.common.constant.ApplyEducationEnum;
import cn.caijiajia.applycenter.common.constant.ApplyMarriageEnum;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ContactInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.DebitCardInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.DefaultCreditApplyRequest;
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
import cn.caijiajia.channelcore.module.remoting.GroovyHttpConvertor;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.FileService;
import cn.caijiajia.channelcore.service.consts.PhotoTypeEnum;
import cn.caijiajia.channelcore.service.util.ValidateUtil;


/**
 * @author xun.wang
 * @description CreditApplyConvert
 * @date 2020/7/22 1:58 下午
 */
@HttpHandlerConvertor(routeKey =  "creditApply")
public class CreditApplyConvert extends GroovyHttpConvertor {

    @Autowired
    private Validator validator;
    @Autowired
    private FileService fileService;
    @Override
    public Request convertorToRequest(Object obj) {
        DefaultCreditApplyRequest creditApplyRequest=JSON.parseObject(obj.toString(), DefaultCreditApplyRequest.class);
        ValidateUtil.validate(creditApplyRequest);

        CreditApplyRequest applyRequest=convertCreidtApplyRequest(creditApplyRequest);
        return applyRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        return (Response) obj;
    }
    private CreditApplyRequest convertCreidtApplyRequest(DefaultCreditApplyRequest request){
        String channel=HttpReqContextLocal.getChannel();
        DefaultCreditApplyRequest.UserBaseInfo userBaseInfo =request.getUserBaseInfo();
        //身份证信息
        DefaultCreditApplyRequest.IdentificationInfo identificationInfo=request.getIdentificationInfo();
        //人脸信息
        DefaultCreditApplyRequest.FaceInfo faceInfo=request.getFaceInfo();
        //联系人信息
        DefaultCreditApplyRequest.ContactInfo contactInfo =request.getContactInfo();
        //信用卡
        DefaultCreditApplyRequest.CreditCardInfo credictCardInfo =request.getCredictCardInfo();
        //地址信息
        DefaultCreditApplyRequest.LocationInfo locationInfo =request.getLocationInfo();
        //设备信息
        DefaultCreditApplyRequest.DeviceInfo deviceInfo =request.getDeviceInfo();
        //基本信息构建
        UserBaseInfoReq userBaseInfoReq = UserBaseInfoReq.builder()
                .name(identificationInfo.getName())
                .identificationNo(identificationInfo.getIdentificationNo())
                .mobile(userBaseInfo.getMobile())
                .auditMobile(userBaseInfo.getMobile())
                .educationEnum(convertEdu(userBaseInfo.getEducationEnum()))
                .marriageEnum(convertMarriageEnum(userBaseInfo.getMarriageEnum()))
                .companyName(userBaseInfo.getCompanyName())
                .email(userBaseInfo.getEmail())
                .build();

        ImageInfoReq facePhoto = conventPhoto(faceInfo.getFacePhoto(),channel,PhotoTypeEnum.FACEPHOTO);
        /// 身份证-正面
        ImageInfoReq idCardFront = conventPhoto(identificationInfo.getIdcardFront(),channel,PhotoTypeEnum.IDCARDPHOTO);
        /// 身份证-反面
        ImageInfoReq idCardBack = conventPhoto(identificationInfo.getIdcardBack(),channel,PhotoTypeEnum.IDCARDPHOTO);
        IdentificationInfoReq identificationInfoReq = IdentificationInfoReq.builder()
                .identificationNo(identificationInfo.getIdentificationNo())
                .name(identificationInfo.getName())
                .identificationAddress(identificationInfo.getIdentificationAddress())
                .nation(identificationInfo.getNation())
                .issueGroup(identificationInfo.getIssueGroup())
                .idCardFront(idCardFront)
                .idCardBack(idCardBack)
                .build();
        //人脸识别信息
        FaceInfoReq faceInfoBO = FaceInfoReq.builder()
                .facePhoto(facePhoto)
                .photo1(facePhoto)
                .photo2(facePhoto)
                .photo3(facePhoto)
                .photo4(facePhoto)
                .identifyScore(faceInfo.getIdentifyScore())
                .hackScore(faceInfo.getHackScore())
                .supplier(faceInfo.getSupplier())
                .build();
        //地理位置信息
        LBSInfoReq lbsInfoReq = new LBSInfoReq();
        lbsInfoReq.setMeridian(locationInfo.getMeridian());
        lbsInfoReq.setParallel(locationInfo.getParallel());
        lbsInfoReq.setIp(locationInfo.getIp());
        lbsInfoReq.setDetailAddress(locationInfo.getDetailAddress());

//        DeviceInfoBO deviceInfoBO =null;
        //设备信息
//        if (deviceInfo != null) {
        DeviceInfoReq deviceInfoReq = DeviceInfoReq.builder()
                .brand(deviceInfo.getBrand())
                .osType(deviceInfo.getOsType())
                .model(deviceInfo.getModel())
                .imei(deviceInfo.getImei())
                .imsi(deviceInfo.getImsi())
                .deviceId(deviceInfo.getDeviceId())
                .androidId(deviceInfo.getAndroidId())
                .iccid(deviceInfo.getIccid())
                .clientMac(deviceInfo.getClientMac())
                .idfaUuid(deviceInfo.getIdfaUuid())
                .heightPixels(deviceInfo.getHeight())
                .build();
//        }
        ContactInfoReq contactInfoReq = convertContactInfo(contactInfo) ;
        DebitCardInfoReq debitCardInfoReq = DebitCardInfoReq.builder()
                .cardNo(credictCardInfo.getCardNo())
                .cardType("DEBIT")
                .reservedMobile(credictCardInfo.getUserMobile())
                .build();


        CreditApplyRequest applyRequest= CreditApplyRequest.builder()
                .cuid(request.getUserId())
                .applyNo(request.getApplyNo())
                .userBaseInfoBO(userBaseInfoReq)
                .identificationInfoBO(identificationInfoReq)
                .faceInfoBO(faceInfoBO)
                .contactInfoBO(contactInfoReq)
                .deviceInfoBO(deviceInfoReq)
                .lbsInfoBO(lbsInfoReq)
                .debitCardInfoBo(debitCardInfoReq)
//                .applyTimeLineBOList(applyTimeLineBOList)
//                .operationLogBOList(operationLogBOList)
                .bindCardType("DEBIT")
                .build();

        return applyRequest;
    }

    private ApplyEducationEnum convertEdu (String education) {
        ApplyEducationEnum convertResult = null ;
        if (null == education) return convertResult;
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
            case "60":
                convertResult = ApplyEducationEnum.SENIOR_SCHOOL ;
                break;
            case "70":
                convertResult = ApplyEducationEnum.JUNIOR_SCHOOL ;
                break;
            case "80":
                convertResult = ApplyEducationEnum.PRIMARY_SCHOOL ;
                break;
            // TODO
            case "90":
//                convertResult = null ;
                break;
            case "9999":
//                convertResult = null ;
                break;
            default:
                break;
        }
        return convertResult ;
    } ;

    private ApplyMarriageEnum convertMarriageEnum(String value) {
        ApplyMarriageEnum convertResult = null ;
        if (null == value) return convertResult;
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
    private ImageInfoReq conventPhoto(String photoData, String channel, PhotoTypeEnum photoTypeEnum) {
        ImageInfoReq imageInfoReq = null ;
        try {
            imageInfoReq = fileService.uploadFile(photoData,channel, photoTypeEnum);
            return imageInfoReq ;
        } catch (Exception e) {
            logger.error(">>>>what! s3上传失败 . 须要结束.." , e);
            throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO.getCode(),
            		ChannelBusinessErrorEnum.UNKONW_PHOTO.getMsg());
        }
    }
    private ContactInfoReq convertContactInfo (DefaultCreditApplyRequest.ContactInfo contactInfo) {
        if (null == contactInfo) {
            return null;
        }
//        String[] geniality = new String[] {"10","20","30","40"};//亲密关系
//        List<String> genialityList = Lists.newArrayList(geniality);
        ContactInfoReq contactInfoReq=ContactInfoReq.builder()
                .closeName(contactInfo.getCloseName())
                .closeMobile(contactInfo.getCloseMobile())
                .contactRelFst(contactInfo.getCloseRelationship())
                .commonName(contactInfo.getCommonName())
                .commonMobile(contactInfo.getCommonMobile())
                .contactRelSec(contactInfo.getCommonRelationship())
                .build();

        return contactInfoReq;
    } ;
}
