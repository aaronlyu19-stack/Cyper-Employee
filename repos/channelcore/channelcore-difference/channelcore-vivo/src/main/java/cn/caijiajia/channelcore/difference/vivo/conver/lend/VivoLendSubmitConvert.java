package cn.caijiajia.channelcore.difference.vivo.conver.lend;

import cn.caijiajia.applycenter.common.bo.PersonInfo;
import cn.caijiajia.applycenter.common.bo.SupplementContact;
import cn.caijiajia.applycenter.common.bo.apply.ImageInfoBO;
import cn.caijiajia.applycenter.common.constant.IdCardSourceEnum;
import cn.caijiajia.applycenter.common.constant.SceneSupplymentTypeEnum;
import cn.caijiajia.applycenter.common.constant.SupplementSceneEnum;
import cn.caijiajia.applycenter.common.req.supplement.SaveIDCardInfoReq;
import cn.caijiajia.applycenter.common.req.supplement.SceneSupplymentReq;
import cn.caijiajia.channelcore.constants.enums.LendBizActionCode;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.vivo.constants.VivoSystemConstant;
import cn.caijiajia.channelcore.difference.vivo.conver.VivoGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.vivo.conver.credit.VivoCreditApplyConvert;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoResponseBody;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.lend.VivoLendSubmitRequest;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.lend.VivoLendSubmitResponse;
import cn.caijiajia.channelcore.difference.vivo.enums.RespVivoSysCode;
import cn.caijiajia.channelcore.difference.vivo.enums.VivoLoanPurposeEnum;
import cn.caijiajia.channelcore.difference.vivo.service.VivoUserImageService;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.LBSInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RejectReasonEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.http.feign.applycenter.ApplyCenterFeignClient;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.delegator.CreditcoreDelegator;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.dict.ApiLendPurposeDictService;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.channelcore.service.img.ApplyImageService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.AddressUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.commons.lang3.tuple.Triple;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import javax.validation.Validator;
import java.util.*;

import static cn.caijiajia.channelcore.utils.DateUtil.SECOND_DATE_FORMAT;

@HttpHandlerConvertor(routeName = VivoSystemConstant.RouteName_Code, routeKey = "lendSubmit")
public class VivoLendSubmitConvert extends VivoGroovyHttpConvertor {
    private static final String LEND_SBM_CONTEX_REFNO = "transRefNo";
    @Autowired
    private Validator validator;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Resource
    private ApplyCenterFeignClient applyCenterFeignClient;
    @Autowired
    private VivoUserImageService vivoUserImageService;
    @Autowired
    private ApiLendPurposeDictService apiLendPurposeDictService;
    @Autowired
    private ApplyImageService applyImageService;
    @Autowired
    private CreditcoreDelegator creditcoreDelegator;
    @Autowired
    private LendTrackingService lendTrackingService;
    @Override
    public Request convertorToRequest(Object obj) {
        VivoLendSubmitRequest vivoLendSumit = JSONObject
                .parseObject(obj.toString(), VivoLendSubmitRequest.class);
        ValidateUtil.validate(validator, vivoLendSumit);
        String channel = HttpReqContextLocal.getChannel();
        JSONObject channelParam = configsUtil.getChannelParam(channel);
        //根据授信信息判定是否是高质量后置用户
        UserApplyLog ualog = userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(vivoLendSumit.getCreditRefNo(), channel);

        // 贷中补件
        String loanLifeToken = lendTrackingService.queryLastLoanLifeToken(ualog.getUid(), ualog.getChannel());

        lendTrackingService.tracking(Triple.of(loanLifeToken, ualog, vivoLendSumit),this::getWithdrawInfo,
                LendBizActionCode.TRADE_APILEND_LEND_SUPPLEMENT,ualog.getUid(),ualog.getChannel(),loanLifeToken);

        JSONObject extInfoObj = new JSONObject();
        extInfoObj.put("creditRefNo", vivoLendSumit.getCreditRefNo());
        extInfoObj.put("repaymentMethod", vivoLendSumit.getRepaymentMethod());
        Object blueScore = vivoLendSumit.getExtendInfo() == null ? null : vivoLendSumit.getExtendInfo().getHiveImeiVblueScore();
        extInfoObj.put("api_appen_audit_loan_vivo_blue_score", blueScore);
        extInfoObj.put(VivoSystemConstant.API_APPEN_AUDIT_LOAN_VIVO_BLUE_SCORE_MAP, Optional.ofNullable(vivoLendSumit.getExtendInfo()).map(VivoLendSubmitRequest.ExtendInfo::getHiveImeiVblueScoreMap).orElse(null));
        HttpReqContextLocal.get().refreshArgument(LEND_SBM_CONTEX_REFNO, vivoLendSumit.getTransRefNo());
        LendSubmitRequest lendSubmitRequest = new LendSubmitRequest();
        lendSubmitRequest.setUserId(vivoLendSumit.getOpenId());
        lendSubmitRequest.setThirdOrderNo(vivoLendSumit.getTransRefNo());
        lendSubmitRequest.setProductId(channelParam.getString("productId"));
        lendSubmitRequest.setAmount(vivoLendSumit.getTransAmt());
        lendSubmitRequest.setStage(vivoLendSumit.getInstallTotalCnt());
        lendSubmitRequest.setTermUnit(2);
        lendSubmitRequest.setLoanPurpose(
                apiLendPurposeDictService.apiLendPurpose(VivoSystemConstant.RouteName_Code,
                        vivoLendSumit.getLoanUse(),
                        VivoLoanPurposeEnum.valueOf("CODE_" + vivoLendSumit.getLoanUse()).getDesc()));
        lendSubmitRequest.setBankCard(vivoLendSumit.getBankCardInfo().getCardNo());
        lendSubmitRequest.setExtInfo(extInfoObj.toJSONString());
        // 新增地域限制扩展参数
        Optional.ofNullable(vivoLendSumit.getExtendInfo()).map(VivoLendSubmitRequest.ExtendInfo::getLoanAreaInfo)
                .ifPresent(loanAreaInfo -> lendSubmitRequest.setBankArea(loanAreaInfo.getProvince() + "/" + loanAreaInfo.getCity()));
        // 新增借款优惠券
        lendSubmitRequest.setCouponId(vivoLendSumit.getCouponNo());
        return lendSubmitRequest;
    }


    /**
     * 贷中补件信息处理
     */
    private void getWithdrawInfo(Triple<String,UserApplyLog,VivoLendSubmitRequest> params) {
        String loanLifeToken = params.getLeft();
        VivoLendSubmitRequest vivoLendSubmitRequest = params.getRight();
        UserApplyLog ualog = params.getMiddle();
        String channel = ualog.getChannel();
        VivoLendSubmitRequest.ExtendInfo extendInfo = vivoLendSubmitRequest.getExtendInfo();
        if (extendInfo == null) {
            return;
        }
        if (StringUtils.isBlank(extendInfo.getDateOfBirth()) || StringUtils.isBlank(extendInfo.getValidThrough()) || StringUtils.isBlank(extendInfo.getValidThroughStart())
                || StringUtils.isBlank(extendInfo.getNation()) || extendInfo.getDwellingPlace() == null || StringUtils.isBlank(extendInfo.getAuthority())
                || StringUtils.isBlank(extendInfo.getContactMobile()) || StringUtils.isBlank(extendInfo.getEmergencyContactPhone())
                || StringUtils.isBlank(extendInfo.getUserName()) || StringUtils.isBlank(extendInfo.getIdNo()) || extendInfo.getHomeAddress() == null) {
            return;
        }
        String applyinfo = ualog.getApplyInfo();
        CreditApplyRequest creditApplyRequest = JSON.parseObject(applyinfo, CreditApplyRequest.class);
        if (!extendInfo.getUserName().equals(creditApplyRequest.getUserBaseInfoBO().getName()) || !extendInfo.getIdNo().equals(creditApplyRequest.getUserBaseInfoBO().getIdentificationNo())) {
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NAME_IDNO_ERROR.getCode(), ChannelBusinessErrorEnum.CREDIT_NAME_IDNO_ERROR.getMsg());
        }
        SceneSupplymentReq sceneSupplymentReq = new SceneSupplymentReq();
        sceneSupplymentReq.setUid(ualog.getUid());
        sceneSupplymentReq.setChannel(channel);
        sceneSupplymentReq.setSupplymentScene("LOAN");
        sceneSupplymentReq.setSupplymentType(SceneSupplymentTypeEnum.PERSONINFO);
        //补件信息
        JSONObject channelParam = configsUtil.getChannelParam(channel);
        //补件资信信息
        LBSInfoReq lbsInfoReq = new LBSInfoReq();
        lbsInfoReq.setProvince(extendInfo.getHomeAddress().getProvince());
        lbsInfoReq.setCity(extendInfo.getHomeAddress().getCity());
        lbsInfoReq.setCountryTown(extendInfo.getHomeAddress().getDistrict());
        //获取经纬度必须生成uid，所以再推送风控之前调用资信推送位置信息并且获取经纬度
        lbsInfoReq.setDetailAddress(extendInfo.getHomeAddress().getDetailedAddress());
        //格式化地址
        AddressUtil.formatAddress(lbsInfoReq);

        Map<String, Object> userApplyInfo = new HashMap<>();

        creditcoreDelegator.dataCollect(ualog.getUid(),channel,lbsInfoReq.getDetailAddress(),lbsInfoReq.getProvince(),lbsInfoReq.getCity(),
                lbsInfoReq.getCountryTown(), userApplyInfo,channelParam.getString("creditCoreTokenId"));

        //省、市、区
        userApplyInfo.put("province", lbsInfoReq.getProvince());
        userApplyInfo.put("city", lbsInfoReq.getCity());
        userApplyInfo.put("countryTown", lbsInfoReq.getCountryTown());
        //申请人地址
        userApplyInfo.put("address", lbsInfoReq.getDetailAddress());
        //婚姻状况
        userApplyInfo.put("marriage", VivoCreditApplyConvert.marryStatus.get(extendInfo.getMarryStatus()).getDesc());
        //学历
        userApplyInfo.put("academic", VivoCreditApplyConvert.educations.get(extendInfo.getDegree()).getDesc());
        //联系人
        List<SupplementContact> supplementContacts = new ArrayList<>();
        supplementContacts.add(
                SupplementContact.builder()
                        .order("1")
                        .name(extendInfo.getContactName())
                        .mobile(extendInfo.getContactMobile())
                        .contactRel("家人")
                        .infoType("O")  //联系人信息获取方式(R:通讯录获取,O:非通讯录)
                        .build()
        );
        supplementContacts.add(
                SupplementContact.builder()
                        .order("2")
                        .name(extendInfo.getEmergencyContactName())
                        .mobile(extendInfo.getEmergencyContactPhone())
                        .contactRel("其他")
                        .infoType("O")  //联系人信息获取方式(R:通讯录获取,O:非通讯录)
                        .build()
        );
        if (CollectionUtils.isNotEmpty(supplementContacts)) {
            // 亲密联系人
            userApplyInfo.put("closeMobile", supplementContacts.get(0).getMobile());
            userApplyInfo.put("closeName", supplementContacts.get(0).getName());
            if (supplementContacts.size() > 1) {
                // 一般联系人
                userApplyInfo.put("commonMobile", supplementContacts.get(1).getMobile());
                userApplyInfo.put("commonName", supplementContacts.get(1).getName());
            }
        }
        sceneSupplymentReq.setPersonInfo(
                PersonInfo.builder()
                        .userApplyInfo(userApplyInfo)
                        .supplementContacts(supplementContacts)
                        .build()
        );
        logger.info("VIVO贷中补充信息推送：{}", JSON.toJSON(sceneSupplymentReq));
        applyCenterFeignClient.sceneSupplyment(sceneSupplymentReq);

        //OCR贷中单独调用ocr补件接口
        // 身份证地址ocr处理
        final String identificationAddress = lendTrackingService.tracking(Pair.of(ualog,extendInfo),this::ocrIdentificationAddress,
                LendBizActionCode.TRADE_APILEND_LEND_OCR,ualog.getUid(),ualog.getChannel(),loanLifeToken);

        SaveIDCardInfoReq idCardInfoReq = new SaveIDCardInfoReq();
        idCardInfoReq.setUid(ualog.getUid());
        idCardInfoReq.setAddress(identificationAddress);
        idCardInfoReq.setIdentificationNo(extendInfo.getIdNo());
        idCardInfoReq.setName(extendInfo.getUserName());
        idCardInfoReq.setNameOrigin(extendInfo.getUserName());
        idCardInfoReq.setSex(creditApplyRequest.getUserBaseInfoBO().getSex());
        idCardInfoReq.setNation(extendInfo.getNation());
        idCardInfoReq.setCardValidDate(DateUtil.formatIdCardDate(extendInfo.getValidThroughStart(), SECOND_DATE_FORMAT) + "-" + DateUtil.formatIdCardDate(Integer.parseInt(extendInfo.getValidThrough()) > 20990101 ? "长期" : extendInfo.getValidThrough(), SECOND_DATE_FORMAT));
        idCardInfoReq.setIssueGroup(extendInfo.getAuthority());

        //转换用户图片
        lendTrackingService.tracking(Pair.of(idCardInfoReq,ualog),this::saveIdCardInfo,
                LendBizActionCode.TRADE_APILEND_LEND_IMAGE,ualog.getUid(),ualog.getChannel(),loanLifeToken);
    }

    private void saveIdCardInfo(Pair<SaveIDCardInfoReq,UserApplyLog> params){
        SaveIDCardInfoReq idCardInfoReq = params.getLeft();
        UserApplyLog ualog = params.getRight();
        //调用下载图片方法
        //转换用户图片
        Map<String, ImageInfoReq> userImages = vivoUserImageService.getUserImages(ualog.getSerial(), ualog.getChannel());
        ImageInfoBO idCardFront = new ImageInfoBO();
        BeanUtils.copyProperties(userImages.get("idCardFront"), idCardFront);
        idCardInfoReq.setIdFrontPhoto(idCardFront);
        ImageInfoBO idCardBack = new ImageInfoBO();
        BeanUtils.copyProperties(userImages.get("idCardBack"), idCardBack);
        idCardInfoReq.setIdBackPhoto(idCardBack);
        idCardInfoReq.setFrontImageType(IdCardSourceEnum.NORMAL.getId());
        idCardInfoReq.setBackImageType(IdCardSourceEnum.NORMAL.getId());
        idCardInfoReq.setSupplementScene(SupplementSceneEnum.COMMON_SUPPLEMENT_DATA_PAGE.name());
        idCardInfoReq.setSupplier("TC");
        logger.info("VIVO贷中补充OCR信息推送：{}", JSON.toJSON(idCardInfoReq));
        applyCenterFeignClient.saveIdCardInfo(idCardInfoReq);
    }

    private String ocrIdentificationAddress(Pair<UserApplyLog,VivoLendSubmitRequest.ExtendInfo> params){
        UserApplyLog ualog = params.getLeft();
        VivoLendSubmitRequest.ExtendInfo extendInfo = params.getRight();
        return applyImageService.ocrIdentificationAddress(ualog.getUid(), ualog.getSerial(), ualog.getChannel(), extendInfo.getDwellingPlace().getProvince() + extendInfo.getDwellingPlace().getCity() + extendInfo.getDwellingPlace().getDistrict() + extendInfo.getDwellingPlace().getDetailedAddress());
    }


    @Override
    public Response convertToDto(Object obj) {
        String refno = (String) HttpReqContextLocal.getArgs().get(LEND_SBM_CONTEX_REFNO);
        //借款异步处理，不再同步返回合作方借据号
        //String orderNo = (String) HttpReqContextLocal.getArgs().get("serviceData");
        VivoResponseBody vivoResponse = VivoResponseBody.builder().build();
        vivoResponse.setData(VivoLendSubmitResponse.builder()
                .transRefNo(refno)
                //.partnerTransRefNo(orderNo)
                .partnerBusinessTime(DateUtil.format(new Date(), "yyyyMMdd HHmmss"))
                .build());
        return vivoResponse;
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        if (throwable instanceof ServiceException) {
            ServiceException e = (ServiceException) throwable;
            if (e.getErrorCode().equals(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()))
                return VivoResponseBody.failure(RespVivoSysCode.S00015);
            if (e.getErrorCode().equals(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode()))
                return VivoResponseBody.failure(RespVivoSysCode.USER_NOT_EXIST);
            if (e.getErrorCode().equals(ChannelBusinessErrorEnum.CARD_NOT_BIND.getCode()))
                return VivoResponseBody.failure(RespVivoSysCode.S00002);
            if (e.getErrorCode().equals(ChannelBusinessErrorEnum.EXCEED_EXIST.getCode()) ||
                    e.getErrorCode().equals(RejectReasonEnum.BLOCKED.getCode().toString()) ||
                    e.getErrorCode().equals(ChannelBusinessErrorEnum.LIMIT_LESS.getCode()))
                return VivoResponseBody.failure(RespVivoSysCode.S00016.getCode(), e.getErrorMessage());
            if (e.getErrorCode().equals(ChannelBusinessErrorEnum.LEND_SUBMIT_FAIL.getCode())) {
                return VivoResponseBody.failure(RespVivoSysCode.SERVICE_ERROR);
            }
            if (e.getErrorCode().equals(ChannelBusinessErrorEnum.CARD_NOT_SIGN.getCode())) {
                return VivoResponseBody.failure(RespVivoSysCode.SERVICE_ERROR);
            }
            if (e.getErrorCode().equals(ChannelBusinessErrorEnum.REPEAT_ORDER.getCode()) || e.getErrorCode().equals(ChannelBusinessErrorEnum.REPEAT_SUBMIT_ERROR.getCode())) {
                return VivoResponseBody.failure(RespVivoSysCode.REPEAT_ORDER);
            }
            if (e.getErrorCode().equals(ChannelBusinessErrorEnum.REPEAT_SUBMIT_ERROR.getCode())) {
                return VivoResponseBody.failure(RespVivoSysCode.SERVICE_ERROR);
            }
            if (e.getErrorCode().equals(ChannelBusinessErrorEnum.CREDIT_NAME_IDNO_ERROR.getCode())) {
                return VivoResponseBody.failure(RespVivoSysCode.NAME_IDNO_ERROR);
            }
            logger.error("业务异常,未匹配到vivo code", e);
            return VivoResponseBody.failure(RespVivoSysCode.SERVICE_ERROR.getCode(), e.getErrorMessage());
        } else {
            return VivoResponseBody.failure(RespVivoSysCode.SERVICE_ERROR.getCode(), throwable.toString());
        }
    }
}
