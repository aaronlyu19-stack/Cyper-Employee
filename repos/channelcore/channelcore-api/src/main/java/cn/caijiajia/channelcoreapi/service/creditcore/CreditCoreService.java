package cn.caijiajia.channelcoreapi.service.creditcore;

import cn.caijiajia.channelcoreapi.aspect.tracking.Tracking;
import cn.caijiajia.channelcoreapi.aspect.tracking.TrackingParam;
import cn.caijiajia.channelcoreapi.config.CreditConfig;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.CreditIdcardOcrEnum;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.credit.OcrSceneType;
import cn.caijiajia.channelcoreapi.constants.creditcore.CreditName;
import cn.caijiajia.channelcoreapi.constants.tracking.TrackingNode;
import cn.caijiajia.channelcoreapi.convertor.CreditApplyMapping;
import cn.caijiajia.channelcoreapi.convertor.LendMapping;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.domain.credit.IdentificationInfo;
import cn.caijiajia.channelcoreapi.domain.credit.LbsInfo;
import cn.caijiajia.channelcoreapi.domain.creditcore.CreditDataCollectBO;
import cn.caijiajia.channelcoreapi.domain.creditcore.CreditPushBO;
import cn.caijiajia.channelcoreapi.domain.creditcore.LbsCreditBO;
import cn.caijiajia.channelcoreapi.domain.customer.CustomerMainBO;
import cn.caijiajia.channelcoreapi.domain.imagedata.*;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.creditcore.ICreditCoreDelegator;
import cn.caijiajia.channelcoreapi.repository.FileRecordRepository;
import cn.caijiajia.channelcoreapi.repository.IDCardOcrRecordRepository;
import cn.caijiajia.channelcoreapi.repository.po.FileRecord;
import cn.caijiajia.channelcoreapi.repository.po.IDCardOcrRecord;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.customer.CustomerService;
import cn.caijiajia.channelcoreapi.service.imagedata.ImageDataService;
import cn.caijiajia.channelcoreapi.util.DateUtil;
import cn.caijiajia.channelcoreapi.util.IdentityUtil;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.map.MapUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * <pre>
 * 资信相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/3/1
 */
@Slf4j
@Service("apiCreditCoreService")
public class CreditCoreService {

    @Autowired
    private DelegatorFactory delegatorFactory;

    @Autowired
    private FileRecordRepository fileRecordRepository;
    @Autowired
    private IDCardOcrRecordRepository iDCardOcrRecordRepository;
    @Autowired
    private CustomerService customerService;

    @Autowired
    private ChannelConfigService channelConfigService;

    @Autowired
    private ImageDataService imageDataService;

    /**
     * 推送资信数据到资信平台
     *
     * @param channel        渠道
     * @param uid            用户ID
     * @param bizSerial      业务流水号
     * @param creditCoreData 资信核心数据
     * @throws ApiBizException 如果推送失败
     */
    public void pushCreditData(String channel, String uid, String bizSerial, Map<String, Object> creditCoreData) {
        // 如果没有资信数据，视为成功（无需推送）
        if (MapUtil.isEmpty(creditCoreData)) {
            return;
        }

        final ICreditCoreDelegator creditCoreDelegator = delegatorFactory.getDelegator(ICreditCoreDelegator.class);
        final CreditPushBO pushResult = creditCoreDelegator.pushData(
                channel,
                uid,
                MapUtil.of(CreditName.RONGDAN_RH_MODEL.getOut(), creditCoreData),
                bizSerial,
                CreditName.RONGDAN_RH_MODEL);

        if (Objects.equals(ResponseEnum.SUCCESS, pushResult.getCode())) {
            return;
        }

        throw new ApiBizException(pushResult.getCode(), pushResult.getMsg());
    }

    /**
     * lbs资信采集
     * 采集异常忽略,不中断流程
     *
     * @param creditApplyBO 进件申请数据
     */
    @Tracking(trackingNode = TrackingNode.API_APPLY_APPLY_LBS)
    public LbsCreditBO lbsCollect(@TrackingParam(method = "fillTrackingByCreditApplyBO") CreditApplyBO creditApplyBO) {
        final LbsInfo lbsInfo = creditApplyBO.getLbsInfo();
        if (lbsInfo == null) {
            return null;
        }

        // 如果经纬度信息完整，则不需要进行地址采集
        if (StringUtils.isNoneBlank(lbsInfo.getMeridian(), lbsInfo.getParallel())) {
            return null;
        }

        // 转换为资信采集对象
        LbsCreditBO lbsCreditBO = CreditApplyMapping.INSTANCE.convertLbsCreditBO(lbsInfo);

        // 归一化地址信息：市辖区场景处理（如"北京市-北京市"）
        normalizeAddressIfNeeded(lbsCreditBO);

        String channel = creditApplyBO.getChannel();
        String uid = creditApplyBO.getUid();
        // 检查地址信息完整性
        if (isAddressInfoEmpty(lbsCreditBO)) {
            log.info("省，市，区，地址全为空，不做LBS采集，uid:{},channel:{},applySerial:{}", uid, channel, creditApplyBO.getApplySerial());
            return null;
        }

        // 执行资信采集
        final ICreditCoreDelegator creditCoreDelegator = delegatorFactory.getDelegator(ICreditCoreDelegator.class);
        return creditCoreDelegator.lbsCollect(channel, uid, lbsCreditBO);
    }

    /**
     * 归一化地址信息：处理市辖区场景（市和区相同时清空，避免冗余）
     * 例如：北京市 - 北京市 -> 只保留省级和详细地址
     *
     * @param lbsCreditBO LBS信息
     */
    private void normalizeAddressIfNeeded(LbsCreditBO lbsCreditBO) {
        if (StringUtils.isNoneBlank(lbsCreditBO.getCountryTown(), lbsCreditBO.getCity())
                && lbsCreditBO.getCountryTown().equals(lbsCreditBO.getCity())) {
            lbsCreditBO.setCountryTown(null);
            lbsCreditBO.setCity(null);
        }
    }

    /**
     * 检查地址信息是否为空
     *
     * @param lbsCreditBO LBS信息
     */
    private boolean isAddressInfoEmpty(LbsCreditBO lbsCreditBO) {
        return StringUtils.isAllBlank(
                lbsCreditBO.getProvince(),
                lbsCreditBO.getCity(),
                lbsCreditBO.getCountryTown(),
                lbsCreditBO.getAddress()
        );
    }

    /**
     * lbs资信采集-贷中补件场景
     * 采集异常忽略,不中断流程
     *
     * @param lendSubmitBO 借款申请数据
     */
    @Tracking(trackingNode = TrackingNode.API_LEND_LEND_LBS)
    public LbsCreditBO lbsCollect(@TrackingParam(method = "fillTrackingByLendSubmitBO") LendSubmitBO lendSubmitBO) {
        CreditApplyBO creditApplyBO = LendMapping.INSTANCE.convertToCreditApplyBO(lendSubmitBO);
        return this.lbsCollect(creditApplyBO);
    }

    /**
     * 身份证OCR
     * @param idCardOcrCommonBO id身份证信息
     */
    public void handleOcrIdentificationInfo(IdCardOcrCommonBO idCardOcrCommonBO) {
        // 判断是否需要OCR
        Indicator needOcr = needOcrIdentificationInfo(idCardOcrCommonBO);
        if (Indicator.isFalse(needOcr)) {
            return;
        }
        // 进行ocr识别
        IdCardOcrBO idCardOcrBO = ocrIdentificationInfo(idCardOcrCommonBO);
        ValidateUtil.checkArgument(idCardOcrBO.getIdNoOcrParseSuccess().isTrue(), ResponseEnum.ID_CARD_OCR_FAIL);
        // ocr信息校验
        Indicator checkOcrInfoResult = checkIdCardOcrInfo(idCardOcrBO, idCardOcrCommonBO);
        iDCardOcrRecordRepository.updateCheckResult(idCardOcrCommonBO.getSerial(), idCardOcrCommonBO.getOcrSceneType(), checkOcrInfoResult);
        ValidateUtil.checkArgument(checkOcrInfoResult.isTrue(), ResponseEnum.ID_CARD_OCR_CHECK_FAIL);
        // 赋值ocr信息
        enhanceIdentificationInfo(idCardOcrCommonBO.getIdentificationInfo(), idCardOcrBO);
    }

    private Indicator needOcrIdentificationInfo(IdCardOcrCommonBO idCardOcrCommonBO) {
        if (idCardOcrCommonBO == null || idCardOcrCommonBO.getIdentificationInfo() == null) {
            return Indicator.N;
        }
        Indicator idCardOcrSwitch = getIdCardOcrSwitch(idCardOcrCommonBO);
        return needOcrIdentificationInfo(idCardOcrCommonBO.getIdentificationInfo(), idCardOcrSwitch.name());
    }

    private Indicator getIdCardOcrSwitch(IdCardOcrCommonBO idCardOcrCommonBO) {
        OcrSceneType ocrSceneType = idCardOcrCommonBO.getOcrSceneType();
        Indicator idCardOcrSwitch = null;
        if (ocrSceneType == OcrSceneType.APPLY) {
            final CreditConfig creditConf = channelConfigService.getCreditConfig(idCardOcrCommonBO.getChannel());
            idCardOcrSwitch = Indicator.valueOf(creditConf.getCreditIdcardOcrSwitch());
        } else if (ocrSceneType == OcrSceneType.LEND) {
            LendConfig lendConfig = channelConfigService.getLendConfig(idCardOcrCommonBO.getChannel());
            idCardOcrSwitch = Indicator.valueOf(lendConfig.getLoanIdcardOcrSwitch());
        }
        return idCardOcrSwitch == null ? Indicator.N : idCardOcrSwitch;
    }

    private IdCardOcrBO ocrIdentificationInfo(IdCardOcrCommonBO idCardOcrCommonBO) {
        final CreditConfig creditConf = channelConfigService.getCreditConfig(idCardOcrCommonBO.getChannel());
        final ICreditCoreDelegator creditCoreDelegator = delegatorFactory.getDelegator(ICreditCoreDelegator.class);
        String idCardFrontBase64 = Optional.ofNullable(idCardOcrCommonBO.getIdentificationInfo()).map(IdentificationInfo::getIdCardFrontBase64).orElse(null);
        String idCardBackBase64 = Optional.ofNullable(idCardOcrCommonBO.getIdentificationInfo()).map(IdentificationInfo::getIdCardBackBase64).orElse(null);
        IdCardFrontOcr idCardFrontOcr = getIdCardFrontOcr(idCardOcrCommonBO.getChannel(), idCardOcrCommonBO.getUid(), creditCoreDelegator, idCardFrontBase64, creditConf);
        IdCardBackOcr idCardBackOcr = getIdCardBackOcr(idCardOcrCommonBO.getChannel(), idCardOcrCommonBO.getUid(), creditCoreDelegator, idCardBackBase64, creditConf);
        IdCardOcrBO idCardOcrBO = mergeIdCardOcrBO(idCardFrontOcr, idCardBackOcr);
        // 落表
        IDCardOcrRecord idCardOcrRecord = buildIDCardOcrRecord(idCardOcrBO, idCardFrontOcr, idCardBackOcr, idCardOcrCommonBO.getUid(), idCardOcrCommonBO.getChannel(), creditConf.getSupplier(), idCardOcrCommonBO.getCuid(), idCardOcrCommonBO.getSerial(), idCardOcrCommonBO.getOcrSceneType());
        iDCardOcrRecordRepository.save(idCardOcrRecord);
        return idCardOcrBO;
    }

    private IdCardFrontOcr getIdCardFrontOcr(String channel, String uid, ICreditCoreDelegator creditCoreDelegator, String imgBase64, CreditConfig creditConf) {
        IdCardFrontOcr cardFrontOcr = new IdCardFrontOcr();
        CreditDataCollectBO idCardFrontOcr = creditCoreDelegator.dataCollectIDnoOCR(channel
                , uid, imgBase64
                , creditConf.getSupplier(), creditConf.getCreditDataToket(), CreditName.ID_CARD_FRONT_OCR);
        if (ResponseEnum.SUCCESS == idCardFrontOcr.getCode()) {
            IdCardOcrBO cardFrontBO = BeanUtil.fillBeanWithMap(idCardFrontOcr.getData(), new IdCardOcrBO(), true);
            cardFrontOcr = Optional.ofNullable(cardFrontBO.getIdCardFrontOcr()).orElse(new IdCardFrontOcr());
            cardFrontOcr.setIdNoOcrParseSuccess(Indicator.Y);
        } else {
            cardFrontOcr.setIdNoOcrParseSuccess(Indicator.N);
            cardFrontOcr.setMsg(idCardFrontOcr.getMsg());
        }
        return cardFrontOcr;
    }

    private IdCardBackOcr getIdCardBackOcr(String channel, String uid, ICreditCoreDelegator creditCoreDelegator, String imgBase64, CreditConfig creditConf) {
        IdCardBackOcr idCardBackOcr = new IdCardBackOcr();
        CreditDataCollectBO creditDataCollectBO = creditCoreDelegator.dataCollectIDnoOCR(channel
                , uid, imgBase64
                , creditConf.getSupplier(), creditConf.getCreditDataToket(), CreditName.ID_CARD_BACK_OCR);
        if (ResponseEnum.SUCCESS == creditDataCollectBO.getCode()) {
            IdCardOcrBO cardBackBO = BeanUtil.fillBeanWithMap(creditDataCollectBO.getData(), new IdCardOcrBO(), true);
            idCardBackOcr = Optional.ofNullable(cardBackBO.getIdCardBackOcr()).orElse(new IdCardBackOcr());
            String validConvert = idNoOcrValidConvert(idCardBackOcr);
            idCardBackOcr.setValidDate(validConvert);
            idCardBackOcr.setIdNoOcrParseSuccess(Indicator.Y);
        } else {
            idCardBackOcr.setIdNoOcrParseSuccess(Indicator.N);
            idCardBackOcr.setMsg(idCardBackOcr.getMsg());
        }
        return idCardBackOcr;
    }

    private Indicator checkIdCardOcrInfo(IdCardOcrBO idCardOcrBO, IdCardOcrCommonBO idCardOcrCommonBO) {
        if (idCardOcrBO.getIdNoOcrParseSuccess().isFalse()) {
            log.error("身份证识别失败，uid:{} serial:{}",idCardOcrCommonBO.getUid(),idCardOcrCommonBO.getSerial());
            return Indicator.N;
        }
        IdCardFrontOcr idCardFrontOcr = idCardOcrBO.getIdCardFrontOcr();
        IdCardBackOcr idCardBackOcr = idCardOcrBO.getIdCardBackOcr();
        String cardIdOcr = idCardFrontOcr.getCardId();
        // 比较渠道传递的身份证号和识别的是否一致
        Indicator checkIdCardNoResult = checkIdCardNo(idCardOcrCommonBO, cardIdOcr);
        if (checkIdCardNoResult.isFalse()) {
            return Indicator.N;
        }
        // 检查身份证有效期
        Indicator checkIdCarValidateResult = checkIdCarValidate(idCardOcrCommonBO.getUid(),idCardOcrCommonBO.getSerial(), idCardBackOcr.getValidDate());
        if (checkIdCarValidateResult.isFalse()) {
            log.error("身份证有效期过期 uid:{} serial:{}, date[{}]",idCardOcrCommonBO.getUid(),idCardOcrCommonBO.getSerial(), idCardBackOcr.getValidDate());
            idCardOcrCommonBO.setIdentificationInfo(null);
            idCardOcrCommonBO.setValidIdentificationInfo(Indicator.N);
            if (idCardOcrCommonBO.getOcrSceneType() == OcrSceneType.APPLY) {
                return Indicator.N;
            }
        } else {
            idCardOcrCommonBO.setValidIdentificationInfo(Indicator.Y);
        }
        return Indicator.Y;
    }

    private Indicator checkIdCardNo(IdCardOcrCommonBO idCardOcrCommonBO, String cardIdOcr) {
        String idCard = Optional.ofNullable(idCardOcrCommonBO.getIdentificationInfo()).map(IdentificationInfo::getIdentificationNo).orElse(null);
        if (StringUtils.isNotBlank(idCard) && StringUtils.isNotBlank(cardIdOcr) && !StringUtils.equals(idCard, cardIdOcr)) {
            log.error(" 外部身份证不一致 uid:{} serial:{}， idCard[{}], cardIdOcr[{}]",idCardOcrCommonBO.getUid(),idCardOcrCommonBO.getSerial(), idCard, cardIdOcr);
            return Indicator.N;
        }
        if (idCardOcrCommonBO.getOcrSceneType() == OcrSceneType.LEND) {
            // 和客户中心比较身份证号是否一致
            Indicator checkIdCardNoResult = checkIdCardNo(idCardOcrCommonBO.getUid(), idCardOcrCommonBO.getChannel(), cardIdOcr);
            if (checkIdCardNoResult.isFalse()) {
                log.error(" 身份证不一致 uid:{} serial:{}",idCardOcrCommonBO.getUid(),idCardOcrCommonBO.getSerial());
                return Indicator.N;
            }
        }
        return Indicator.Y;
    }


    /**
     * 判断是否需要OCR
     * @param identificationInfo 身份证信息
     * @param loanIdcardOcrSwitch 借款配置
     * @return 是否需要OCR
     */
    public Indicator needOcrIdentificationInfo(IdentificationInfo identificationInfo, String loanIdcardOcrSwitch) {
        if (identificationInfo == null ||StringUtils.isAllBlank(identificationInfo.getIdCardBack(), identificationInfo.getIdCardFront(), identificationInfo.getIdCardFrontBase64())) {
            return Indicator.N;
        }
        //判断是否开启ocr识别开关
        if (StringUtils.isEmpty(loanIdcardOcrSwitch) || Indicator.N.name().equals(loanIdcardOcrSwitch)) {
            return Indicator.N;
        }
        return Indicator.Y;
    }

    /**
     * 身份证OCR识别结果转换
     * @param cardBacktOcr
     * @return
     */
    public String idNoOcrValidConvert(IdCardBackOcr cardBacktOcr) {
        String validata = cardBacktOcr.getValidDate();
        try {
            final Pair<String, String> validDatePair = IdentityUtil.getValidDatePair(validata);
            if (validDatePair != null) {
                String start = DateUtil.parseDate2fromt(validDatePair.getLeft(), DateUtil.ID_CARD_VALID_DATE_FORMAT_OCR
                        , DateUtil.ID_CARD_VALID_DATE_FORMAT);
                if (start == null) return StringUtils.EMPTY;
                String right = validDatePair.getRight();
                if (!DateUtil.ID_CARD_LONG_TERM .equals(right)) {
                    right = DateUtil.parseDate2fromt(right, DateUtil.ID_CARD_VALID_DATE_FORMAT_OCR
                            , DateUtil.ID_CARD_VALID_DATE_FORMAT);
                }
                // 长期转 2999
                right = DateUtil.parseIdCardValidDateEnd(right).format(DateTimeFormatter.ofPattern(DateUtil.ID_CARD_VALID_DATE_FORMAT));
                return start+"-"+right;
            }
        } catch (Exception e) {
            log.error("ocr解析有效时间失败",e);
        }
        return null;
    }

    /**
     * 构建ocr识别记录
     */
    private IDCardOcrRecord buildIDCardOcrRecord(IdCardOcrBO idCardOcrBO, IdCardFrontOcr cardFrontOcr, IdCardBackOcr cardBackOcr, String uid, String channel, String supplier, String cuid, String serial, OcrSceneType ocrSceneType) {
        IDCardOcrRecord iDCardOcrRecord = new IDCardOcrRecord();
        CreditIdcardOcrEnum creditIdcardOcrEnum = idCardOcrBO.getIdNoOcrParseSuccess().isTrue() ? CreditIdcardOcrEnum.CREDIT_OCR_SUCCESS : CreditIdcardOcrEnum.CREDIT_OCR_FAIL;
        iDCardOcrRecord
                .setCuid(cuid)
                .setUid(uid)
                .setBizSerial(serial)
                .setScene_type(ocrSceneType)
                .setChannel(channel)
                .setSupplierName(supplier)
                .setAddress(cardFrontOcr.getAddress())
                .setBirthday(cardFrontOcr.getBirthday())
                .setIdCardNo(cardFrontOcr.getCardId())
                .setGender(cardFrontOcr.getGender())
                .setName(cardFrontOcr.getName())
                .setNation(cardFrontOcr.getNation())
                .setAgency(cardBackOcr.getAgency())
                .setValidDate(cardBackOcr.getValidDate())
                .setResCode(creditIdcardOcrEnum.getCode());
        return iDCardOcrRecord;
    }

    /**
     * 完善身份证信息
     * @param identificationInfo 身份验证信息
     * @param idCardOcrBO 身份证OCR识别信息
     */
    public void enhanceIdentificationInfo(IdentificationInfo identificationInfo, IdCardOcrBO idCardOcrBO) {
        IdCardFrontOcr idCardFrontOcr = idCardOcrBO.getIdCardFrontOcr();
        IdCardBackOcr idCardBackOcr = idCardOcrBO.getIdCardBackOcr();
        identificationInfo.setIdentificationNo(idCardFrontOcr.getCardId());
        if (StringUtils.isBlank(identificationInfo.getName())) {
            identificationInfo.setName(idCardFrontOcr.getName());
        }
        if (StringUtils.isBlank(identificationInfo.getIdentificationAddress())) {
            identificationInfo.setIdentificationAddress(idCardFrontOcr.getAddress());
        }
        if (StringUtils.isBlank(identificationInfo.getNation())) {
            identificationInfo.setNation(idCardFrontOcr.getNation());
        }
        identificationInfo.setIssueGroup(idCardBackOcr.getAgency());
        identificationInfo.setValidDate(idCardBackOcr.getValidDate());
    }

    /**
     * 身份证OCR识别信息校验
     * @param idCardOcrBO id识别信息
     * @param lendSubmitBO 放款信息
     * @return 是否通过
     */
    public Indicator checkIdCardOcrInfo(IdCardOcrBO idCardOcrBO, LendSubmitBO lendSubmitBO) {
        if (idCardOcrBO.getIdNoOcrParseSuccess().isFalse()) {
            log.error("身份证识别失败，uid:{} serial:{}",lendSubmitBO.getUid(),lendSubmitBO.getChannelLendSerial());
            return Indicator.N;
        }
        IdCardFrontOcr idCardFrontOcr = idCardOcrBO.getIdCardFrontOcr();
        IdCardBackOcr idCardBackOcr = idCardOcrBO.getIdCardBackOcr();
        String cardIdOcr = idCardFrontOcr.getCardId();
        // 和客户中心比较身份证号是否一致
        Indicator checkIdCardNoResult = checkIdCardNo(lendSubmitBO.getUid(), lendSubmitBO.getChannel(), cardIdOcr);
        if (checkIdCardNoResult.isFalse()) {
            log.error(" 身份证不一致 uid:{} serial:{}",lendSubmitBO.getUid(),lendSubmitBO.getChannelLendSerial());
            return Indicator.N;
        }
        Indicator checkIdCarValidateResult = checkIdCarValidate(lendSubmitBO.getUid(),lendSubmitBO.getChannelLendSerial(), idCardBackOcr.getValidDate());
        if (checkIdCarValidateResult.isFalse()) {
            log.error("身份证有效期过期 uid:{} serial:{}",lendSubmitBO.getUid(),lendSubmitBO.getChannelLendSerial());
            lendSubmitBO.setIdentificationInfo(null);
        }
        return Indicator.Y;
    }

    private Indicator checkIdCarValidate(String uid, String channel, String validDate) {
        if(StringUtils.isNotBlank(validDate)){
            String[] validDateArr = StringUtils.split(validDate, "-");
            if (validDateArr.length < 2) {
                return Indicator.N;
            }
            String startDate = validDateArr[0];
            String endDate = validDateArr[1];
            final LocalDate validDateStart = DateUtil.parseIdCardValidDateStart(startDate);
            final LocalDate validDateEnd = DateUtil.parseIdCardValidDateEnd(endDate);
            if (validDateStart.isAfter(LocalDate.now()) || validDateEnd.isBefore(LocalDate.now())) {
                return Indicator.N;
            }
        }
        return Indicator.Y;
    }

    private Indicator checkIdCardNo(String uid, String channel, String cardIdOcr) {
        final CustomerMainBO customerMainBO = customerService.queryMainInfo(uid);
        String idCardNo = Optional.ofNullable(customerMainBO).map(CustomerMainBO::getCertificateNo).orElse(null);
        return StringUtils.equals(idCardNo, cardIdOcr) ? Indicator.Y : Indicator.N;
    }

    /**
     * 获取身份证信息
     * @param channel channel
     * @param serial  serial
     * @param uid uid
     * @param cuid cuid
     * @param ocrSceneType ocrSceneType
     * @return 身份证信息
     */
    public IdCardOcrBO ocrIdentificationInfo(String channel, String serial, String uid, String cuid, OcrSceneType ocrSceneType) {
        final CreditConfig creditConf = channelConfigService.getCreditConfig(channel);
        ImageDataBO imageDataBO = getImageDataBO(channel, serial);
        ValidateUtil.checkArgument(imageDataBO != null, ResponseEnum.SYS_ERROR, "文件转存失败，找不到文件记录");
        final ICreditCoreDelegator creditCoreDelegator = delegatorFactory.getDelegator(ICreditCoreDelegator.class);
        IdCardFrontOcr idCardFrontOcr = getIdCardFrontOcr(channel, uid, creditCoreDelegator, imageDataBO, creditConf);
        IdCardBackOcr idCardBackOcr = getIdCardBackOcr(channel, uid, creditCoreDelegator, imageDataBO, creditConf);
        IdCardOcrBO idCardOcrBO = mergeIdCardOcrBO(idCardFrontOcr, idCardBackOcr);
        // 落表
        IDCardOcrRecord idCardOcrRecord = buildIDCardOcrRecord(idCardOcrBO, idCardFrontOcr, idCardBackOcr, uid, channel, creditConf.getSupplier(), cuid, serial, ocrSceneType);
        iDCardOcrRecordRepository.save(idCardOcrRecord);
        return idCardOcrBO;
    }

    /**
     * 合并身份证OCR信息
     *
     * @param idCardFrontOcr 身份证正面OCR信息
     * @param idCardBackOcr  身份证反面OCR信息
     * @return 合并后的身份证OCR信息
     */
    public IdCardOcrBO mergeIdCardOcrBO(IdCardFrontOcr idCardFrontOcr, IdCardBackOcr idCardBackOcr) {
        IdCardOcrBO idCardOcrBO = new IdCardOcrBO();
        idCardOcrBO.setIdCardBackOcr(idCardBackOcr);
        idCardOcrBO.setIdCardFrontOcr(idCardFrontOcr);
        if (idCardFrontOcr != null && idCardBackOcr != null &&
                idCardFrontOcr.getIdNoOcrParseSuccess() == Indicator.Y && idCardBackOcr.getIdNoOcrParseSuccess() == Indicator.Y) {
            idCardOcrBO.setIdNoOcrParseSuccess(Indicator.Y);
        } else {
            String msg1 = Optional.ofNullable(idCardFrontOcr).map(IdCardFrontOcr::getMsg).orElse("身份证正面OCR解析失败");
            String msg2 = Optional.ofNullable(idCardBackOcr).map(IdCardBackOcr::getMsg).orElse("身份证反面OCR解析失败");
            idCardOcrBO.setIdNoOcrParseSuccess(Indicator.N);
            idCardOcrBO.setMsg(String.format("身份证OCR解析失败:[ %s],[ %s]", msg1, msg2));
        }
        return idCardOcrBO;
    }

    private IdCardFrontOcr getIdCardFrontOcr(String channel, String uid, ICreditCoreDelegator creditCoreDelegator, ImageDataBO imageDataBO, CreditConfig creditConf) {
        IdCardFrontOcr cardFrontOcr = new IdCardFrontOcr();
        CreditDataCollectBO idCardFrontOcr = creditCoreDelegator.dataCollectIDnoOCR(channel
                , uid, imageDataService.getImageBase64(imageDataBO.getIdCardFront())
                , creditConf.getSupplier(), creditConf.getCreditDataToket(), CreditName.ID_CARD_FRONT_OCR);
        if (ResponseEnum.SUCCESS == idCardFrontOcr.getCode()) {
            IdCardOcrBO cardFrontBO = BeanUtil.fillBeanWithMap(idCardFrontOcr.getData(), new IdCardOcrBO(), true);
            cardFrontOcr = Optional.ofNullable(cardFrontBO.getIdCardFrontOcr()).orElse(new IdCardFrontOcr());
            cardFrontOcr.setIdNoOcrParseSuccess(Indicator.Y);
        } else {
            cardFrontOcr.setIdNoOcrParseSuccess(Indicator.N);
            cardFrontOcr.setMsg(idCardFrontOcr.getMsg());
        }
        return cardFrontOcr;
    }

    private IdCardBackOcr getIdCardBackOcr(String channel, String uid, ICreditCoreDelegator creditCoreDelegator, ImageDataBO imageDataBO, CreditConfig creditConf) {
        IdCardBackOcr idCardBackOcr = new IdCardBackOcr();
        CreditDataCollectBO creditDataCollectBO = creditCoreDelegator.dataCollectIDnoOCR(channel
                , uid, imageDataService.getImageBase64(imageDataBO.getIdCardBack())
                , creditConf.getSupplier(), creditConf.getCreditDataToket(), CreditName.ID_CARD_BACK_OCR);
        if (ResponseEnum.SUCCESS == creditDataCollectBO.getCode()) {
            IdCardOcrBO cardBackBO = BeanUtil.fillBeanWithMap(creditDataCollectBO.getData(), new IdCardOcrBO(), true);
            idCardBackOcr = Optional.ofNullable(cardBackBO.getIdCardBackOcr()).orElse(new IdCardBackOcr());
            String validConvert = idNoOcrValidConvert(idCardBackOcr);
            idCardBackOcr.setValidDate(validConvert);
            idCardBackOcr.setIdNoOcrParseSuccess(Indicator.Y);
        } else {
            idCardBackOcr.setIdNoOcrParseSuccess(Indicator.N);
            idCardBackOcr.setMsg(idCardBackOcr.getMsg());
        }
        return idCardBackOcr;
    }

    private ImageDataBO getImageDataBO(String channel, String channelLendSerial) {
        List<FileRecord> fileRecordList = fileRecordRepository.findByChannelAndRequestSerial(channel, channelLendSerial);
        ImageDataBO imageDataBO = null;
        if (CollectionUtils.isNotEmpty(fileRecordList)) {
            imageDataBO = new ImageDataBO();
            imageDataService.addIdCardFront(fileRecordList, imageDataBO);
            imageDataService.addIdCardBack(fileRecordList, imageDataBO);
        }
        return imageDataBO;
    }

}
