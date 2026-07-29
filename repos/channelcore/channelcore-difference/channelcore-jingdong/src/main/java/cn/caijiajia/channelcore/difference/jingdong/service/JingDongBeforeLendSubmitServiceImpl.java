package cn.caijiajia.channelcore.difference.jingdong.service;

import cn.caijiajia.applycenter.common.bo.PersonInfo;
import cn.caijiajia.applycenter.common.bo.SupplementContact;
import cn.caijiajia.applycenter.common.constant.SceneSupplymentTypeEnum;
import cn.caijiajia.applycenter.common.req.supplement.SceneSupplymentReq;
import cn.caijiajia.channelcore.constants.Constants;
import cn.caijiajia.channelcore.constants.enums.LendBizActionCode;
import cn.caijiajia.channelcore.difference.jingdong.conver.credit.JingdongCreditApplyConvert;
import cn.caijiajia.channelcore.difference.jingdong.conver.lend.JingdongLendSubmitConvert;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.lend.JingdongLendSubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.SceneCodeEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.applycenter.ApplyCenterFeignClient;
import cn.caijiajia.channelcore.service.bo.lend.LendParams;
import cn.caijiajia.channelcore.service.common.credit.IBeforeLendSubmitService;
import cn.caijiajia.channelcore.service.common.delegator.ApplyCenterDelegator;
import cn.caijiajia.channelcore.service.common.delegator.CreditcoreDelegator;
import cn.caijiajia.channelcore.service.common.delegator.FeatureQueryService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.channelcore.service.util.ContactCheckUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.MobileUtil;
import cn.caijiajia.imagedata.common.resp.ImgInfoResp;
import cn.caijiajia.personas.common.req.UserApplyInfoSaveReq;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant.RouteName_Code;

/**
 * <pre>
 * 360数科智信借款提交前置
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/3/30
 */
@Service
@Slf4j
public class JingDongBeforeLendSubmitServiceImpl implements IBeforeLendSubmitService {

    private static final String UID = "uid";
    private static final String R_PERSONAS_R_IDCARD_END_DATE_V3 = "r_personas_r_idcard_end_date_v3";
    private static final String MAGIC_QUERY_DEFAULT = "D#999";

    @Autowired
    private FeatureQueryService featureQueryService;
    @Autowired
    private JingdongUserImageNewService jingdongUserImageNewService;
    @Resource
    private ApplyCenterFeignClient applyCenterFeignClient;
    @Resource
    private JingdongCreditApplyConvert jingdongCreditApplyConvert;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private ContactCheckUtil contactCheckUtil;
    @Autowired
    private ApplyCenterDelegator applyCenterDelegator;
    @Autowired
    private CreditcoreDelegator creditcoreDelegator;
    @Autowired
    private LendTrackingService lendTrackingService;

    @Override
    public String getCreditChannel() {
        return RouteName_Code;
    }

    @Override
    public Boolean beforeLendSubmit(LendParams lendParams) {
        JingdongLendSubmitRequest jingdongLendSubmitRequest = JSON
                .parseObject(lendParams.getOriginRequest(), JingdongLendSubmitRequest.class);

        //补件并埋点
        lendTrackingService.tracking(Pair.of(lendParams,jingdongLendSubmitRequest),this::handleSceneSupplyment,
                LendBizActionCode.TRADE_APILEND_LEND_SUPPLEMENT,
                lendParams.getUid(), lendParams.getChannel(),lendParams.getLoanLifeToken());

        //更新身份证图片
        lendTrackingService.tracking(Pair.of(lendParams,jingdongLendSubmitRequest),this::uploadImg,
                LendBizActionCode.TRADE_APILEND_LEND_IMAGE,
                lendParams.getUid(), lendParams.getChannel(),lendParams.getLoanLifeToken());

        return true;
    }

    private void uploadImg(Pair<LendParams ,JingdongLendSubmitRequest > params){
        LendParams lendParams = params.getLeft();
        JingdongLendSubmitRequest jingdongLendSubmitRequest = params.getRight();

        if (BooleanUtils.isNotTrue(needUpdateIdCardEndDate(lendParams))) {
            return;
        }

        try {
            if (Objects.isNull(jingdongLendSubmitRequest.getOcrInfo())) {
                throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), "ocrInfo不能为空");
            }
            // 更新身份证图片
            newImgDataBeforeCreditSubmit(lendParams, jingdongLendSubmitRequest);

            // 更新实名信息
            updateUserApplyInfo(lendParams.getUid(), jingdongLendSubmitRequest.getOcrInfo());
        } catch (Exception e) {
            log.error("借款serial:{},uid:{},更新身份证失败:{}", lendParams.getSerial(), lendParams.getUid(), e.getMessage());
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), "身份证过期");
        }
    }

    /**
     * 贷中补件
     */
    private void handleSceneSupplyment(Pair<LendParams ,JingdongLendSubmitRequest > params) {
        LendParams lendParams = params.getLeft();
        JingdongLendSubmitRequest jingdongLendSubmitRequest = params.getRight();
        // 是否需要贷中进件
        boolean needEnhanceContactInfoFlag = JingdongLendSubmitConvert.needEnhanceContactInfo(jingdongLendSubmitRequest);
        if (!needEnhanceContactInfoFlag) {
            log.info("JDJQ dont need enhance info，userId[{}], applyNo[{}], jingdongLendSubmitRequest[{}]", jingdongLendSubmitRequest.getUserId(), jingdongLendSubmitRequest.getApplyNo(), jingdongLendSubmitRequest);
            return;
        }
        SceneSupplymentReq sceneSupplymentReq = this.getWithdrawContactInfo(lendParams.getMobile(),lendParams.getChannel(), lendParams.getUid(), jingdongLendSubmitRequest);
        applyCenterFeignClient.sceneSupplyment(sceneSupplymentReq);
    }

    /**
     * 贷中补件信息处理
     * @param registerMobile 注册手机号
     * @param channel 渠道
     * @param uid uid
     * @param jingdongLendSubmitRequest jingdongLendSubmitRequest
     * @return sceneSupplymentReq
     */
    public SceneSupplymentReq getWithdrawContactInfo(String registerMobile,String channel, String uid, JingdongLendSubmitRequest jingdongLendSubmitRequest) {
        SceneSupplymentReq sceneSupplymentReq = new SceneSupplymentReq();
        sceneSupplymentReq.setUid(uid);
        sceneSupplymentReq.setChannel(channel);
        sceneSupplymentReq.setSupplymentScene("LOAN");
        sceneSupplymentReq.setSupplymentType(SceneSupplymentTypeEnum.PERSONINFO);
        //补件信息
        JingdongLendSubmitRequest.UserInfo userInfo = jingdongLendSubmitRequest.getUserInfo();

        JSONObject channelParam = configsUtil.getChannelParam(channel);

        Map<String, Object> userApplyInfo = new HashMap<>();

        creditcoreDelegator.dataCollect(uid,channel,userInfo.getHomeAddressDetail(),userInfo.getHomeAddressProvince(),userInfo.getHomeAddressCity(),
                userInfo.getHomeAddressArea(), userApplyInfo,channelParam.getString("creditCoreTokenId"));

        //省、市、区
        userApplyInfo.put("province", userInfo.getHomeAddressProvince());

        userApplyInfo.put("city", userInfo.getHomeAddressCity());

        userApplyInfo.put("countryTown", userInfo.getHomeAddressArea());

        //申请人地址
        userApplyInfo.put("address", userInfo.getHomeAddressDetail());

        //基本信息构建

        //婚姻状况
        userApplyInfo.put("marriage",jingdongCreditApplyConvert.getMarriage(userInfo.getMarriage()).getDesc());

        //职业
        userApplyInfo.put("workType", jingdongCreditApplyConvert.getWokeType(userInfo.getProfession()));

        //学历
        userApplyInfo.put("academic", jingdongCreditApplyConvert.getEducation(userInfo.getEducation()).getDesc());

        //公司名称
        userApplyInfo.put("companyName",userInfo.getUnitName());

        //联系人
        List<SupplementContact> supplementContacts = new ArrayList<>();
        List<JingdongLendSubmitRequest.EmergInfo> emergList = userInfo.getEmergList();
        if (CollectionUtils.isNotEmpty(emergList)) {
            int order = 1;
            List<String> contactMobileList = emergList.stream().map(JingdongLendSubmitRequest.EmergInfo::getEmergTel).collect(Collectors.toList());
            contactCheckUtil.checkMoblieRepeat(contactMobileList);
            for (JingdongLendSubmitRequest.EmergInfo contactInfo : emergList) {
                if (!MobileUtil.checkMobile(contactInfo.getEmergTel())) {
                    throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), Constants.PARAM_ERROR_MSG_CONTACT_MOBILE_INVALID);
                }
                contactCheckUtil.checkMobileNotEqual(contactInfo.getEmergTel(),registerMobile);
                contactCheckUtil.contactNameCheck(contactInfo.getEmergName());
                supplementContacts.add(
                        SupplementContact.builder()
                                .order(String.valueOf(order))
                                .name(contactInfo.getEmergName())
                                .mobile(contactInfo.getEmergTel())
                                .contactRel(jingdongCreditApplyConvert.getContactRel(contactInfo.getEmergRelation()))
                                .infoType("O")  //联系人信息获取方式(R:通讯录获取,O:非通讯录)
                                .build()
                );
                order++;
            }
        }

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

        return sceneSupplymentReq;
    }

    /**
     * 更新实名信息
     *
     * @param uid
     * @param ocrInfo
     */
    public void updateUserApplyInfo(String uid, JingdongLendSubmitRequest.OcrInfo ocrInfo) {
        List<String> validDate = (StringUtils.isNotBlank(ocrInfo.getValidDate()) && ocrInfo.getValidDate().contains("_"))
                ? Arrays.asList(ocrInfo.getValidDate().split("_")) : Lists.newArrayList();
        UserApplyInfoSaveReq userApplyInfoSaveReq = UserApplyInfoSaveReq.builder()
                .uid(uid)
                .identificationNo(ocrInfo.getIdNumber())
                .name(ocrInfo.getName())
                .nation(ocrInfo.getEthnicGroups())
                .sex(ocrInfo.getSex())
                .identAddress(ocrInfo.getAddress())
                .build();
        if (validDate.size() >= 2) {
            userApplyInfoSaveReq.setCardValidDateBegin(validDate.get(0));
            userApplyInfoSaveReq.setCardValidDateEnd(validDate.get(1));
            userApplyInfoSaveReq.setCardValidDate(validDate.get(0) + "-" + validDate.get(1));
        }

        applyCenterDelegator.saveUserApplyInfo(userApplyInfoSaveReq, RouteName_Code);
    }

    /**
     * 新逻辑-图片上传到imgData服务
     */
    private void newImgDataBeforeCreditSubmit(LendParams lendParams, JingdongLendSubmitRequest jingdongLendSubmitRequest) {
        List<ImgInfoResp> userImages = jingdongUserImageNewService.getUserImages(jingdongLendSubmitRequest.getUserId(),
                jingdongLendSubmitRequest.getPaymentTime().substring(0, 8), RouteName_Code, lendParams.getUid(), SceneCodeEnum.LOAN_STEP);
        log.info("转换用户图片 = {}", JSON.toJSONString(userImages));
    }

    /**
     * 是否需要更新身份证有效期
     *
     * @param lendParams
     */
    private Boolean needUpdateIdCardEndDate(LendParams lendParams) {
        String idCardEndDate = getValueByFeatureKey(lendParams);
        boolean needUpdate = true;

        List<String> longTermList = Lists.newArrayList(DateUtil.LONG_TERM_DESC, DateUtil.LONG_TERM_VALUE, DateUtil.LONG_TERM_FORMAT_VALUE);

        // 身份证有效期为空或魔方默认值则更新
        if (StringUtils.isNotBlank(idCardEndDate) && !MAGIC_QUERY_DEFAULT.equals(idCardEndDate)) {
            // 长期有效不更新
            if (longTermList.contains(idCardEndDate)) {
                needUpdate = false;
            } else {
                // 过期则更新
                Date date = DateUtil.fromStr(idCardEndDate, DateUtil.NYR);
                needUpdate = date.before(new Date());
            }
        }

        return needUpdate;
    }

    /**
     * 获取魔方输入项 身份证截止日期
     *
     * @param lendParams
     * @return
     */
    private String getValueByFeatureKey(LendParams lendParams) {
        return featureQueryService.featureQuery(lendParams.getUid(),lendParams.getChannel(),R_PERSONAS_R_IDCARD_END_DATE_V3);
    }
}
