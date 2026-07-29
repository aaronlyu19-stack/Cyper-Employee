package cn.caijiajia.channelcore.openapi.service.ksqb;

import cn.caijiajia.applycenter.common.bo.PersonInfo;
import cn.caijiajia.applycenter.common.bo.SupplementContact;
import cn.caijiajia.applycenter.common.constant.SceneSupplymentTypeEnum;
import cn.caijiajia.applycenter.common.req.supplement.SceneSupplymentReq;
import cn.caijiajia.channelcore.constants.Constants;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.constants.enums.LendBizActionCode;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyFile;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ContactInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.LBSInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.UserBaseInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.FileTypeEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.applycenter.ApplyCenterFeignClient;
import cn.caijiajia.channelcore.openapi.constant.ksqb.KsqbGender;
import cn.caijiajia.channelcore.openapi.constant.ksqb.KsqbNation;
import cn.caijiajia.channelcore.openapi.entity.ksqb.KsqbBasicInfo;
import cn.caijiajia.channelcore.openapi.service.ImgFileTransferService;
import cn.caijiajia.channelcore.service.bo.lend.LendParams;
import cn.caijiajia.channelcore.service.common.credit.IBeforeLendSubmitService;
import cn.caijiajia.channelcore.service.common.delegator.ApplyCenterDelegator;
import cn.caijiajia.channelcore.service.common.delegator.CreditcoreDelegator;
import cn.caijiajia.channelcore.service.common.file.IFileTransferService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.ImageTypeEnum;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.channelcore.service.img.ImageDataService;
import cn.caijiajia.channelcore.service.util.ContactCheckUtil;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.MobileUtil;
import cn.caijiajia.imagedata.common.resp.ImgInfoResp;
import cn.caijiajia.personas.common.req.UserApplyInfoSaveReq;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONPath;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 贷中补件
 */
@Service
@Slf4j
public class KsqbBeforeLendSubmitServiceImpl implements IBeforeLendSubmitService {

    @Autowired
    private ImageDataService imageDataService;

    @Autowired
    private ImgFileTransferService FileTransferService;

    @Resource
    private IFileTransferService fileTransferService;

    @Resource
    private ApplyCenterFeignClient applyCenterFeignClient;

    @Autowired
    private ApplyCenterDelegator applyCenterDelegator;

    @Resource
    private ContactCheckUtil contactCheckUtil;

    @Resource
    private ConfigsUtil configsUtil;

    @Autowired
    private CreditcoreDelegator creditcoreDelegator;

    @Autowired
    private LendTrackingService lendTrackingService;

    // 民族前缀
    private static final String NATION_PREFIX = "NATION_";

    @Override
    public String getCreditChannel() {
        return SystemConstant.KSQB_ROUTENAME;
    }

    /**
     * 在提交借呗申请前执行的前置检查和数据处理。
     * 这个方法主要完成以下功能：
     * 1. 从借呗申请参数中提取基本信息；
     * 2. 保存影像文件；
     * 3. 更新身份证有效期信息；
     * 4. 发送更新用户申请信息的请求。
     *
     * @param lendParams 借呗申请参数，包含原始请求信息和用户标识等。类型为LendParams。
     * @return 返回一个布尔值，如果处理成功返回true，否则返回false。
     */
    @Override
    public Boolean beforeLendSubmit(LendParams lendParams) {
        //贷中补件
        lendTrackingService.tracking(lendParams, this::enhanceApplyCreditInfo,
                LendBizActionCode.TRADE_APILEND_LEND_SUPPLEMENT,
                lendParams.getUid(), lendParams.getChannel(),lendParams.getLoanLifeToken());

        lendTrackingService.tracking(lendParams,this::uploadImg,
                LendBizActionCode.TRADE_APILEND_LEND_IMAGE,
                lendParams.getUid(), lendParams.getChannel(),lendParams.getLoanLifeToken());

        return true;
    }

    private void uploadImg(LendParams lendParams){
        try {
            // 根据序列号和渠道号查询用户申请的文件列表
            List<UserApplyFile> userApplyFiles = fileTransferService.findBySerialAndChannel(lendParams.getSerial(), lendParams.getChannel());
            if (CollectionUtils.isEmpty(userApplyFiles)) {
                return;
            }
            Map<String, List<UserApplyFile>> userApplyFileMap = userApplyFiles.stream()
                    .filter(userApplyFile -> userApplyFile.getUpdatedAt() != null)
                    .sorted(Comparator.comparing(UserApplyFile::getUpdatedAt).reversed())
                    .collect(Collectors.groupingBy(UserApplyFile::getType));

            if (MapUtils.isNotEmpty(userApplyFileMap)) {
                // 从原始请求中提取基本信息，并转换为KsqbBasicInfo对象
                Object read = JSONPath.read(lendParams.getOriginRequest(), "$.data.basic_info");

                // 将提取的基本信息转换为KsqbBasicInfo对象
                KsqbBasicInfo ksqbBasicInfo = JSON.parseObject(JSON.toJSONString(read), KsqbBasicInfo.class);

                // 保存影像文件
                saveBatchImg(lendParams, userApplyFileMap);

                // 更新身份证有效期
                String cardValidDateBegin = DateUtil.convert2Str(DateUtil.convert2Date(ksqbBasicInfo.getCardValidStart(), DateUtil.STANDARD_DATE_FORMAT), DateUtil.THIRD_DATE_FORMAT);
                String cardValidDateEnd = ksqbBasicInfo.getCardValidEnd().contains(DateUtil.LONG_TERM_DESC) ?
                        DateUtil.LONG_TERM_FORMAT_VALUE :
                        DateUtil.convert2Str(DateUtil.convert2Date(ksqbBasicInfo.getCardValidEnd(), DateUtil.STANDARD_DATE_FORMAT), DateUtil.THIRD_DATE_FORMAT);
                // 构建并发送更新用户申请信息请求
                UserApplyInfoSaveReq userApplyInfoSaveReq = UserApplyInfoSaveReq.builder()
                        .uid(lendParams.getUid())
                        .identificationNo(ksqbBasicInfo.getIdCardNo())
                        .name(ksqbBasicInfo.getLoanPersonName())
                        .cardValidDateBegin(cardValidDateBegin)
                        .cardValidDateEnd(cardValidDateEnd)
                        .nation(nationConvert(ksqbBasicInfo.getNation()))
                        .sex(KsqbGender.MALE.name().equals(ksqbBasicInfo.getGender()) ? "男" : (KsqbGender.FEMALE.name().equals(ksqbBasicInfo.getGender()) ? "女" : null))
                        .cardValidDate(cardValidDateBegin + "-" + cardValidDateEnd)
                        .issueGroup(ksqbBasicInfo.getAuthority())
                        .identAddress(ksqbBasicInfo.getAddress())
                        .build();
                applyCenterDelegator.saveUserApplyInfo(userApplyInfoSaveReq, getCreditChannel());
            }
        } catch (Exception e) {
            // 记录借呗申请过程中的异常
            log.error("{} 贷中补件异常 {}", lendParams.getSerial(), e);
            // 抛出服务异常，提示下载用户照片异常
            String errorMsg = "下载用户照片异常";
            if (e instanceof BizException && ChannelBusinessErrorEnum.PARAM_ERROR.getCode().equals(((BizException) e).getErrorCode())) {
                errorMsg = ((BizException) e).getErrorMessage();
            }
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), errorMsg);
        }
    }

    private void enhanceApplyCreditInfo(LendParams lendParams) {

        //需要补件
        Boolean needSupplyment = false;

        Map<String, Object> userApplyInfo = new HashMap<>();

        // lbs信息
        needSupplyment = lbsInfo(lendParams, userApplyInfo, needSupplyment);

        //用户基本基本信息
        needSupplyment = userBaseInfo(lendParams, userApplyInfo, needSupplyment);

        //联系人
        List<SupplementContact> supplementContacts = new ArrayList<>();
        needSupplyment = supplementContacts(lendParams, userApplyInfo, supplementContacts, needSupplyment);

        if (BooleanUtils.isTrue(needSupplyment)) {
            //补件信息
            SceneSupplymentReq sceneSupplymentReq = new SceneSupplymentReq();
            sceneSupplymentReq.setUid(lendParams.getUid());
            sceneSupplymentReq.setChannel(lendParams.getChannel());
            sceneSupplymentReq.setSupplymentScene("LOAN");
            sceneSupplymentReq.setSupplymentType(SceneSupplymentTypeEnum.PERSONINFO);
            sceneSupplymentReq.setPersonInfo(
                    PersonInfo.builder()
                            .userApplyInfo(userApplyInfo)
                            .supplementContacts(supplementContacts)
                            .build());

            applyCenterFeignClient.sceneSupplyment(sceneSupplymentReq);
        }
    }

    private Boolean supplementContacts(LendParams lendParams, Map<String, Object> userApplyInfo, List<SupplementContact> supplementContacts, Boolean needSupplyment) {

        ContactInfoReq contactInfoBO = lendParams.getContactInfoBO();
        if (Objects.nonNull(contactInfoBO) &&
                !StringUtils.isAnyBlank(contactInfoBO.getCloseName(), contactInfoBO.getCloseMobile(), contactInfoBO.getContactRelFst(),
                        contactInfoBO.getCommonName(), contactInfoBO.getCommonMobile(), contactInfoBO.getContactRelSec())) {

            if (!MobileUtil.checkMobile(contactInfoBO.getCloseMobile()) || !MobileUtil.checkMobile(contactInfoBO.getCommonMobile())) {
                throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), Constants.PARAM_ERROR_MSG_CONTACT_MOBILE_INVALID);
            }
            contactCheckUtil.checkMobileNotEqual(contactInfoBO.getCloseMobile(), lendParams.getMobile());
            contactCheckUtil.checkMobileNotEqual(contactInfoBO.getCommonMobile(), lendParams.getMobile());
            contactCheckUtil.checkMoblieRepeat(Lists.newArrayList(contactInfoBO.getCloseMobile(), contactInfoBO.getCommonMobile()));

            contactCheckUtil.contactNameCheck(contactInfoBO.getCloseName());
            contactCheckUtil.contactNameCheck(contactInfoBO.getCommonName());

            //亲密联系人
            SupplementContact closeContact = SupplementContact.builder()
                    .order(String.valueOf(1))
                    .name(contactInfoBO.getCloseName())
                    .mobile(contactInfoBO.getCloseMobile())
                    .contactRel(contactInfoBO.getContactRelFst())
                    .infoType("O")  //联系人信息获取方式(R:通讯录获取,O:非通讯录)
                    .build();
            supplementContacts.add(closeContact);

            //一般联系人
            SupplementContact commonContact = SupplementContact.builder()
                    .order(String.valueOf(2))
                    .name(contactInfoBO.getCommonName())
                    .mobile(contactInfoBO.getCommonMobile())
                    .contactRel(contactInfoBO.getContactRelSec())
                    .infoType("O")  //联系人信息获取方式(R:通讯录获取,O:非通讯录)
                    .build();

            supplementContacts.add(commonContact);

            // 亲密联系人
            userApplyInfo.put("closeMobile", closeContact.getMobile());
            userApplyInfo.put("closeName", closeContact.getName());
            // 一般联系人
            userApplyInfo.put("commonMobile", commonContact.getMobile());
            userApplyInfo.put("commonName", commonContact.getName());

            needSupplyment = true;
        }

        return needSupplyment;
    }

    private Boolean userBaseInfo(LendParams lendParams, Map<String, Object> userApplyInfo, Boolean needSupplyment) {
        //基本信息构建
        UserBaseInfoReq userBaseInfoBO = lendParams.getUserBaseInfoBO();
        if (Objects.nonNull(userBaseInfoBO) &&
                (!ObjectUtils.allNull(userBaseInfoBO.getMarriageEnum(), userBaseInfoBO.getEducationEnum()) ||
                        !StringUtils.isAllBlank(userBaseInfoBO.getWorkType(), userBaseInfoBO.getMonthlyIncome(), userBaseInfoBO.getCompanyAddress()))) {
            //婚姻状况
            if (Objects.nonNull(userBaseInfoBO.getMarriageEnum()))
                userApplyInfo.put("marriage", userBaseInfoBO.getMarriageEnum().getDesc());

            //学历
            if (Objects.nonNull(userBaseInfoBO.getEducationEnum()))
                userApplyInfo.put("academic", userBaseInfoBO.getEducationEnum().getDesc());

            //职业
            if (StringUtils.isNotBlank(userBaseInfoBO.getWorkType()))
                userApplyInfo.put("workType", userBaseInfoBO.getWorkType());

            //月收入
            if (StringUtils.isNotBlank(userBaseInfoBO.getMonthlyIncome()))
                userApplyInfo.put("monthlyIncome", userBaseInfoBO.getMonthlyIncome());

            // 公司地址
            if (StringUtils.isNotBlank(userBaseInfoBO.getCompanyAddress()))
                userApplyInfo.put("companyAddress", userBaseInfoBO.getCompanyAddress());

            needSupplyment = true;
        }
        return needSupplyment;
    }


    private Boolean lbsInfo(LendParams lendParams, Map<String, Object> userApplyInfo, Boolean needSupplyment) {
        //lbs信息
        LBSInfoReq lbsInfoBO = lendParams.getLbsInfoBO();
        if (Objects.nonNull(lbsInfoBO) && !StringUtils.isAnyBlank(lbsInfoBO.getDetailAddress(), lbsInfoBO.getProvince(), lbsInfoBO.getCity(), lbsInfoBO.getCountryTown())) {
            ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(lendParams.getChannel());
            creditcoreDelegator.dataCollect(lendParams.getUid(), lendParams.getChannel(), lbsInfoBO.getDetailAddress(), lbsInfoBO.getProvince(), lbsInfoBO.getCity(),
                    lbsInfoBO.getCountryTown(), userApplyInfo, channelConfig.getCreditConfig().getCreditCoreTokenId());

            //省、市、区
            userApplyInfo.put("province", lbsInfoBO.getProvince());

            userApplyInfo.put("city", lbsInfoBO.getCity());

            userApplyInfo.put("countryTown", lbsInfoBO.getCountryTown());

            //申请人地址
            userApplyInfo.put("address", lbsInfoBO.getDetailAddress());

            needSupplyment = true;
        }

        return needSupplyment;
    }


    /**
     * 批量保存用户上传的图片资料
     *
     * @param lendParams       包含贷款相关参数的对象，其中含有用户序列号
     * @param userApplyFileMap 上传的文件
     * @throws Exception 抛出异常，用于处理图片保存过程中的任何错误
     */
    private void saveBatchImg(LendParams lendParams, Map<String, List<UserApplyFile>> userApplyFileMap) throws Exception {

        // 处理身份证正面图片，转换为Base64字符串并保存到映射中
        Map<String, String> idCardImages = Maps.newHashMap();
        // 身份证正面
        List<UserApplyFile> idCardFrontFiles = userApplyFileMap.get(FileTypeEnum.idCardFront.name());
        PreconditionUtil.checkArgument(CollectionUtils.isNotEmpty(idCardFrontFiles), () -> new ServiceException("身份证正面照片不能为空"));
        String idCardFront = FileTransferService.conventPhotoBase64(idCardFrontFiles.get(0));
        idCardImages.put(ImageTypeEnum.IDCARD_FRONT.name(), idCardFront);

        // 身份证反面
        List<UserApplyFile> idCardBackFiles = userApplyFileMap.get(FileTypeEnum.idCardBack.name());
        PreconditionUtil.checkArgument(CollectionUtils.isNotEmpty(idCardBackFiles), () -> new ServiceException("身份证反面照片不能为空"));
        String idCardBack = FileTransferService.conventPhotoBase64(idCardBackFiles.get(0));
        idCardImages.put(ImageTypeEnum.IDCARD_BACK.name(), idCardBack);

        // 上传影像件服务
        final List<ImgInfoResp> imgInfoResps = imageDataService.saveBatchImg(lendParams.getUid(), getCreditChannel(), Maps.newHashMap(), idCardImages);
        log.info("{} {} 转换用户图片 = {}", getCreditChannel(), "BeforeLendSubmitService", JSON.toJSONString(imgInfoResps));
    }

    /**
     * 根据传入的处理对象，将其民族字段转换为对应的民族描述。
     *
     * @param channelNation 渠道的民族字段
     * @return 返回转换后的民族描述，如果找不到匹配的民族则返回null。
     */
    public String nationConvert(String channelNation) {
        if (StringUtils.isBlank(channelNation)) {
            return null;
        }
        for (KsqbNation ksqbNation : KsqbNation.values()) {
            if (ksqbNation.name().equals(NATION_PREFIX + channelNation)) {
                // 找到匹配的民族，返回其描述
                return ksqbNation.getDesc();
            }
        }
        //默认返回
        return null;
    }
}
