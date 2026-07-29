package cn.caijiajia.channelcore.openapi.service.dxm;

import cn.caijiajia.applycenter.common.bo.PersonInfo;
import cn.caijiajia.applycenter.common.bo.SupplementContact;
import cn.caijiajia.applycenter.common.constant.SceneSupplymentTypeEnum;
import cn.caijiajia.applycenter.common.req.supplement.SceneSupplymentReq;
import cn.caijiajia.channelcore.config.service.handle.item.CreditApplyFieldHandleVo;
import cn.caijiajia.channelcore.constants.ChannelParamConstants;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.constants.enums.LendBizActionCode;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.applycenter.ApplyCenterFeignClient;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmContactRelation;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmRelationType;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmCreditExpanding;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmImageInfoRequest;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmImageInfoResponse;
import cn.caijiajia.channelcore.openapi.filedhandle.dxm.DxmCreditApplyFieldHandleServiceImpl;
import cn.caijiajia.channelcore.service.bo.lend.LendParams;
import cn.caijiajia.channelcore.service.common.credit.IBeforeLendSubmitService;
import cn.caijiajia.channelcore.service.common.delegator.CreditcoreDelegator;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.ImageTypeEnum;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.channelcore.service.img.ImageDataService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.utils.AddressUtil;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.credit.OcrSceneType;
import cn.caijiajia.channelcoreapi.domain.credit.IdentificationInfo;
import cn.caijiajia.channelcoreapi.domain.imagedata.IdCardOcrCommonBO;
import cn.caijiajia.channelcoreapi.service.creditcore.CreditCoreService;
import cn.caijiajia.imagedata.common.resp.ImgInfoResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONPath;
import com.google.common.collect.Maps;
import jodd.util.StringPool;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

@Service
@Slf4j
public class DxmBeforeLendSubmitServiceImpl implements IBeforeLendSubmitService {

    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private ApplyCenterFeignClient applyCenterFeignClient;
    @Autowired
    private ImageDataService imageDataService;
    @Autowired
    private DxmCallBackService dxmCallBackService;
    @Autowired
    private DxmCreditApplyFieldHandleServiceImpl dxmCreditApplyFieldHandleService;
    @Autowired
    private CreditcoreDelegator creditcoreDelegator;
    @Autowired
    private LendTrackingService lendTrackingService;
    @Autowired
    private CreditCoreService creditCoreService;
    @Override
    public String getCreditChannel() {
        return SystemConstant.DXM_ROUTENAME;
    }

    @Override
    public Boolean beforeLendSubmit(LendParams lendParams) {

        Object read = JSONPath.read(lendParams.getOriginRequest(), "$.data.bizMsg.expanding");

        if (Objects.nonNull(read)) {
            DxmCreditExpanding creditExpanding = JSON.parseObject(JSON.toJSONString(read), DxmCreditExpanding.class);
            String idCard = JSONPath.read(lendParams.getOriginRequest(), "$.data.bizMsg.basicInfo.prcid", String.class);
            IdCardOcrCommonBO idCardOcrCommonBO = handleOcrIdentificationInfo(lendParams, creditExpanding, idCard);
            if (idCardOcrCommonBO.getValidIdentificationInfo() == Indicator.Y) {
                // 保存影像文件并埋点
                lendTrackingService.tracking(Pair.of(lendParams, creditExpanding),this::saveBatchImg,
                        LendBizActionCode.TRADE_APILEND_LEND_IMAGE,
                        lendParams.getUid(),lendParams.getChannel(),lendParams.getLoanLifeToken());
            }
            //补件并埋点
            lendTrackingService.tracking(Pair.of(lendParams, creditExpanding), idCardOcrCommonBO.getIdentificationInfo(),this::sceneSupplyment,
                    LendBizActionCode.TRADE_APILEND_LEND_SUPPLEMENT,
                    lendParams.getUid(), lendParams.getChannel(),lendParams.getLoanLifeToken());
            return true;
        }
        return false;
    }

    private IdCardOcrCommonBO handleOcrIdentificationInfo(LendParams lendParams, DxmCreditExpanding creditExpanding, String idCard) {
        try {
            IdCardOcrCommonBO idCardOcrCommonBO = buildIdCardOcrCommonBO(creditExpanding, lendParams, idCard);
            creditCoreService.handleOcrIdentificationInfo(idCardOcrCommonBO);
            log.info("cuid[{}],dxm ocr success, ocr info [{}]", lendParams.getCuid(), JSON.toJSONString(idCardOcrCommonBO));
            return idCardOcrCommonBO;
        } catch (Exception e) {
            log.warn("cuid[{}],dxm ocr error", lendParams.getCuid(), e);
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), e.getMessage());
        }
    }

    private IdCardOcrCommonBO buildIdCardOcrCommonBO(DxmCreditExpanding creditExpanding, LendParams lendParams, String idCard) {
        if(StringUtils.isBlank(creditExpanding.getIdpicture0()) || StringUtils.isBlank(creditExpanding.getIdpicture1())){
            return new IdCardOcrCommonBO();
        }
        // 身份证正面
        ImageInfoReq idCardFrontImg = conventPhoto(creditExpanding.getIdpicture0());
        // 身份证反面
        ImageInfoReq idCardBackImg = conventPhoto(creditExpanding.getIdpicture1());
        IdCardOcrCommonBO idCardOcrCommonBO = new IdCardOcrCommonBO();
        idCardOcrCommonBO.setChannel(SystemConstant.DXM_ROUTENAME);
        idCardOcrCommonBO.setSerial(lendParams.getSerial());
        idCardOcrCommonBO.setUid(lendParams.getUid());
        idCardOcrCommonBO.setCuid(lendParams.getCuid());
        idCardOcrCommonBO.setOcrSceneType(OcrSceneType.LEND);
        IdentificationInfo identificationInfo = new IdentificationInfo();
        identificationInfo.setIdCardFrontBase64(idCardFrontImg.getImgBase64());
        identificationInfo.setIdCardBackBase64(idCardBackImg.getImgBase64());
        identificationInfo.setIdentificationNo(idCard);
        idCardOcrCommonBO.setIdentificationInfo(identificationInfo);
        return idCardOcrCommonBO;
    }

    private void sceneSupplyment(Pair<LendParams,DxmCreditExpanding> pairParams, IdentificationInfo ocrIdentificationInfo){
        LendParams lendParams = pairParams.getKey();
        DxmCreditExpanding creditExpanding = pairParams.getValue();
        //异步流程处理 贷中补件
        SceneSupplymentReq sceneSupplymentReq = buildSceneSupplymentReq(lendParams.getChannel(), lendParams.getUid(), creditExpanding,  lendParams.getExtendInfo(), ocrIdentificationInfo);
        applyCenterFeignClient.sceneSupplyment(sceneSupplymentReq);
    }



    //保存影像文件
    private void saveBatchImg(Pair<LendParams,DxmCreditExpanding> pairParams) {

        LendParams lendParams = pairParams.getKey();
        DxmCreditExpanding creditExpanding = pairParams.getValue();
        String uid = lendParams.getUid();
        String channel = lendParams.getChannel();
        if(StringUtils.isBlank(creditExpanding.getIdpicture0()) || StringUtils.isBlank(creditExpanding.getIdpicture1())){
            return;
        }
        // 身份证正面
        Map<String, String> idCardImages = Maps.newHashMap();
        ImageInfoReq idCardFrontImg = conventPhoto(creditExpanding.getIdpicture0());
        idCardImages.put(ImageTypeEnum.IDCARD_FRONT.name(), idCardFrontImg.getImgBase64());
        // 身份证反面
        ImageInfoReq idCardBackImg = conventPhoto(creditExpanding.getIdpicture1());
        idCardImages.put(ImageTypeEnum.IDCARD_BACK.name(), idCardBackImg.getImgBase64());

        // 上传影像件服务
        final List<ImgInfoResp> imgInfoResps = imageDataService.saveBatchImg(uid, channel, Maps.newHashMap(), idCardImages);
        log.info("转换用户图片 = {}", JSON.toJSONString(imgInfoResps));
    }

    private ImageInfoReq conventPhoto(String url) {
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(url), () -> new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO));
        DxmImageInfoResponse imageInfo = dxmCallBackService.getImageInfo(DxmImageInfoRequest.builder().imageId(url).build());
        return ImageInfoReq.builder().imgBase64(imageInfo.getImageData()).build();
    }

    private SceneSupplymentReq buildSceneSupplymentReq(String channel, String uid, DxmCreditExpanding creditExpanding, Map<String, Object> extendInfo, IdentificationInfo ocrIdentificationInfo) {
        SceneSupplymentReq sceneSupplymentReq = new SceneSupplymentReq();
        sceneSupplymentReq.setUid(uid);
        sceneSupplymentReq.setChannel(channel);
        sceneSupplymentReq.setSupplymentScene("LOAN");
        sceneSupplymentReq.setSupplymentType(SceneSupplymentTypeEnum.PERSONINFO);

        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);

        //申请人城市，包含省、市、区
        String userHomeAddress = StringUtils.isNotBlank(creditExpanding.getUserHomeAddress()) ?
                creditExpanding.getUserHomeAddress().replaceAll(StringPool.DASH, StringPool.EMPTY) : StringPool.EMPTY;
        Map<String, String> addressInfo = AddressUtil.getAddressInfo(userHomeAddress);

        Map<String, Object> userApplyInfo = new HashMap<>();
        creditcoreDelegator.dataCollect(uid,channel,userHomeAddress,addressInfo.get("province"),addressInfo.get("city"),
                addressInfo.get("district"), userApplyInfo,channelConfig.getCreditConfig().getCreditCoreTokenId());

        //省、市、区
        userApplyInfo.put("province", addressInfo.get("province"));

        userApplyInfo.put("city", addressInfo.get("city"));

        userApplyInfo.put("countryTown", addressInfo.get("district"));

        //申请人地址
        userApplyInfo.put("address", userHomeAddress);

        //公司名称
        userApplyInfo.put("companyName", creditExpanding.getCustomerCompanyName());

        //公司地址
        userApplyInfo.put("companyAddress", creditExpanding.getCompanyDetailAddress());

        //婚姻状况
        userApplyInfo.put("marriage", extendInfo.get(ChannelParamConstants.MARRIAGE));

        //职业
        userApplyInfo.put("workType", extendInfo.get(ChannelParamConstants.WORK_TYPE));

        //学历
        userApplyInfo.put("academic", extendInfo.get(ChannelParamConstants.ACADEMIC));


        CreditApplyFieldHandleVo handleVo = new CreditApplyFieldHandleVo();
        handleVo.setStartDate(creditExpanding.getUserOcrSignDateNew());
        handleVo.setEndDate(creditExpanding.getOcrExpdate());
        String validedDateConvert = dxmCreditApplyFieldHandleService.validDateConvert(handleVo);
        if (StringUtils.isBlank(validedDateConvert) && ocrIdentificationInfo != null) {
            validedDateConvert = ocrIdentificationInfo.getValidDate();
        }
        String dcOCREthnicity = creditExpanding.getDcOCREthnicity();
        if (StringUtils.isBlank(dcOCREthnicity) && ocrIdentificationInfo != null) {
            dcOCREthnicity = ocrIdentificationInfo.getNation();
        }
        String userOcrSignOrgNew = creditExpanding.getUserOcrSignOrgNew();
        if (StringUtils.isBlank(userOcrSignOrgNew) && ocrIdentificationInfo != null) {
            userOcrSignOrgNew = ocrIdentificationInfo.getIssueGroup();
        }
        String userOcrAddressNew = creditExpanding.getUserOcrAddressNew();
        if (StringUtils.isBlank(userOcrAddressNew) && ocrIdentificationInfo != null) {
            userOcrAddressNew = ocrIdentificationInfo.getIdentificationAddress();
        }
        userApplyInfo.put("validDate", validedDateConvert);
        userApplyInfo.put("nation", dcOCREthnicity);
        userApplyInfo.put("issueGroup", userOcrSignOrgNew);
        userApplyInfo.put("identificationAddress", userOcrAddressNew);
        handleVo.setGender(creditExpanding.getSexF());
        userApplyInfo.put("sex", dxmCreditApplyFieldHandleService.sexConvert(handleVo));

        //联系人
        List<SupplementContact> supplementContacts = new ArrayList<>();
        supplementContacts.add(
                SupplementContact.builder()
                        .order(String.valueOf(1))
                        .name(creditExpanding.getContactName())
                        .mobile(creditExpanding.getContactPhone())
                        .contactRel(DxmRelationType.relationShipConvert(creditExpanding.getContactRalation()).name())
                        .infoType("O")  //联系人信息获取方式(R:通讯录获取,O:非通讯录)
                        .build()
        );
        supplementContacts.add(
                SupplementContact.builder()
                        .order(String.valueOf(2))
                        .name(creditExpanding.getUserSecondContactName())
                        .mobile(creditExpanding.getUserSecondContactPhone())
                        .contactRel(DxmRelationType.relationShipConvert(creditExpanding.getUserSecondContactRelation()).name())
                        .infoType("O")  //联系人信息获取方式(R:通讯录获取,O:非通讯录)
                        .build()
        );

        // 亲密联系人
        userApplyInfo.put("closeMobile", supplementContacts.get(0).getMobile());
        userApplyInfo.put("closeName", supplementContacts.get(0).getName());
        if (supplementContacts.size() > 1) {
            // 一般联系人
            userApplyInfo.put("commonMobile", supplementContacts.get(1).getMobile());
            userApplyInfo.put("commonName", supplementContacts.get(1).getName());
        }

        sceneSupplymentReq.setPersonInfo(
                PersonInfo.builder()
                        .userApplyInfo(userApplyInfo)
                        .supplementContacts(supplementContacts)
                        .build()
        );

        return sceneSupplymentReq;
    }

    public String getOrDefault(String a, String b) {
        return StringUtils.isNotBlank(a) ? a : b;
    }
}
