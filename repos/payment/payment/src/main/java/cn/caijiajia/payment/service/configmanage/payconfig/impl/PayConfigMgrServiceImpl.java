package cn.caijiajia.payment.service.configmanage.payconfig.impl;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.inner.PayChannelFieldType;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.payment.domain.bo.manage.field.PayChannelField;
import cn.caijiajia.payment.domain.bo.manage.fieldmodule.FileModule;
import cn.caijiajia.payment.domain.bo.manage.mgr.BizCodeConfigDetailBo;
import cn.caijiajia.payment.domain.bo.manage.mgr.BizCodeConfigShortInfoBo;
import cn.caijiajia.payment.domain.bo.manage.mgr.BizTypeAndMerchantIdBo;
import cn.caijiajia.payment.domain.bo.manage.mgr.MerchantIdInfoBo;
import cn.caijiajia.payment.domain.bo.manage.mgr.PayChannelFieldBo;
import cn.caijiajia.payment.domain.bo.manage.mgr.PayChannelInfoBo;
import cn.caijiajia.payment.domain.bo.manage.mgr.PayChannelMerchantIdInfoBo;
import cn.caijiajia.payment.domain.bo.manage.req.SaveBizCodeConfigReq;
import cn.caijiajia.payment.domain.bo.manage.resp.BizCodeConfigListRep;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import cn.caijiajia.payment.domain.dto.manage.MerchantIdInfo;
import cn.caijiajia.payment.domain.dto.manage.PayChannelInfo;
import cn.caijiajia.payment.repository.dto.QueryBizCodeConfigReq;
import cn.caijiajia.payment.repository.manager.master.IBizCodeRepository;
import cn.caijiajia.payment.repository.manager.master.IMerchantIdRepository;
import cn.caijiajia.payment.repository.manager.master.IPayChannelRepository;
import cn.caijiajia.payment.service.common.cache.PayConfigCacheService;
import cn.caijiajia.payment.service.common.kms.KmsService;
import cn.caijiajia.payment.service.configmanage.payconfig.IPayConfigMgrService;
import cn.caijiajia.payment.util.CollectionUtil;
import cn.caijiajia.tradecommon.tradelog.bo.log.TradeLog;
import cn.caijiajia.tradecommon.tradelog.constant.ActionTypes;
import cn.caijiajia.tradecommon.tradelog.service.log.ITradeLogService;
import cn.caijiajia.tradecommon.tradelog.util.GetChangeData;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants.BIZ_CODE_CONFIG_SAVE_CODE;
import static cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants.BIZ_CODE_CONFIG_SPLIT_CHECK_ERROR;
import static cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants.BIZ_CODE_CONFIG_SPLIT_CHECK_MSG;

/**
 * @author zengxiaojie
 * @date 2019/6/20
 */
@Slf4j
@Service
public class PayConfigMgrServiceImpl implements IPayConfigMgrService {

    // 分账
    private static final String SPLIT = "SPLIT";

    @Autowired
    private IPayChannelRepository payChannelRepository;

    @Autowired
    private IMerchantIdRepository merchantIdRepository;

    @Autowired
    private IBizCodeRepository bizCodeRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private ITradeLogService tradeLogService;

    @Autowired
    private PayConfigCacheService payConfigCacheService;

    @Autowired
    private PaymentConfigSmartFunctions configSmartFunctions;

    /**
     * 查询所有渠道信息
     *
     * @param payChannelName 可为空,如果为空,查询所有
     */
    @Override
    public List<PayChannelInfoBo> getPayChannels(String payChannelName) {
        PayChannelEnum payChannel = null;
        if (!Strings.isNullOrEmpty(payChannelName)) {
            payChannel = PayChannelEnum.valueOf(payChannelName);
        }
        List<PayChannelInfo> payChannelInfoList = payChannelRepository.getPayChannelList(payChannel);

        return payChannelInfoList.stream()
                .map(payChannelInfo -> modelMapper.map(payChannelInfo, PayChannelInfoBo.class))
                .sorted(Comparator.comparing(PayChannelInfoBo::getPayChannel))
                .collect(Collectors.toList());
    }

    @Override
    public PayChannelInfoBo getPayChannelDetail(String payChannel) {
        PayChannelInfo payChannelInfo = payChannelRepository.safetyGetOne(PayChannelEnum.valueOf(payChannel));

        if (payChannelInfo != null) {
            return modelMapper.map(payChannelInfo, PayChannelInfoBo.class);
        }

        return null;
    }

    /**
     * 保存商户号
     */
    @Override
    public void addMerchantId(MerchantIdInfo merchantIdInfo) {
        MerchantIdInfo merchantIdFromDB = merchantIdRepository.getOne(merchantIdInfo.getPayChannel(), merchantIdInfo.getMerchantId());
        if (merchantIdFromDB != null) {
            throw new CjjClientException(ErrorResponseConstants.MERCHANTID_SAVE_ERROR, "payChannel[" + merchantIdInfo.getPayChannel() + "] merchantId [" + merchantIdInfo.getMerchantId() + "] 已存在");
        }

        merchantIdRepository.save(merchantIdInfo);

        TradeLog tradeLog = TradeLog.builder()
                .bizType("bizCode商户号配置")
                .bizNo(merchantIdInfo.getMerchantId())
                .action(ActionTypes.ADD)
                .actionDesc("新增商户号")
                .systemCode("payment")
                .createdBy(merchantIdInfo.getCreatedBy())
                .updatedBy(merchantIdInfo.getCreatedBy())
                .remark(JSON.toJSONString(ImmutableMap.of(GetChangeData.AFTER, merchantIdInfo)))
                .build();
        tradeLogService.addLog(tradeLog);
        payConfigCacheService.clearAll();
    }

    /**
     * 更新商户号
     */
    @Override
    public void updateMerchantId(MerchantIdInfo merchantIdInfo) {
        MerchantIdInfo updateBefore = merchantIdRepository.safetyGetOne(merchantIdInfo.getPayChannel(), merchantIdInfo.getMerchantId());

        // 替换调前端带过来的加密信息
        convertDecryptField(merchantIdInfo.getFieldMap(), updateBefore.getFieldMap());
        convertDecryptField(merchantIdInfo.getFieldMapEncrypt(), updateBefore.getFieldMapEncrypt());

        merchantIdRepository.update(merchantIdInfo);

        TradeLog tradeLog = TradeLog.builder()
                .bizType("bizCode商户号配置")
                .bizNo(updateBefore.getMerchantId())
                .action(ActionTypes.UPDATE)
                .actionDesc("修改商户号")
                .systemCode("payment")
                .updatedBy(merchantIdInfo.getCreatedBy())
                .remark(JSON.toJSONString(GetChangeData.compareFields(updateBefore, merchantIdInfo, new String[]{"id", "updatedAt"})))
                .build();
        tradeLogService.addLog(tradeLog);
        payConfigCacheService.clearAll();
    }

    /**
     * 替换调前端带过来的加密信息
     *
     * @param fieldEncrypt
     * @param dbFieldEncrypt
     */
    private void convertDecryptField(Map<String, PayChannelField> fieldEncrypt, Map<String, PayChannelField> dbFieldEncrypt) {
        fieldEncrypt.forEach((k, v) -> {
            if (!MapUtils.isEmpty(dbFieldEncrypt)) {
                if (!PayChannelFieldType.FILE.equals(v.getType())) {
                    if (v.getValue().contains(KmsService.ENCRYPT_STR)) {
                        PayChannelField payChannelField = dbFieldEncrypt.get(k);
                        v.setValue(payChannelField.getValue());
                    }
                }
            }
        });
    }

    /**
     * 根据渠道名称,查询商户号配置
     *
     * @param payChannelName 可为空,如果为空,查所有
     */
    @Override
    public List<PayChannelMerchantIdInfoBo> queryMerchantIdList(String payChannelName) {
        PayChannelEnum payChannel = null;
        if (!Strings.isNullOrEmpty(payChannelName)) {
            payChannel = PayChannelEnum.valueOf(payChannelName);
        }

        List<MerchantIdInfo> merchantIdInfoList = merchantIdRepository.getByPayChannel(payChannel);
        if (CollectionUtils.isEmpty(merchantIdInfoList)) {
            return Lists.newArrayList();
        }

        Map<PayChannelEnum, List<MerchantIdInfo>> payChannelListMap = merchantIdInfoList.stream()
                .collect(Collectors.groupingBy(MerchantIdInfo::getPayChannel));

        List<PayChannelMerchantIdInfoBo> list = new ArrayList<>();

        // 数据规整,封装到bo中
        payChannelListMap.forEach((channel, merchantIdInfos) -> {
            PayChannelMerchantIdInfoBo payChannelMerchantIdInfoBo = new PayChannelMerchantIdInfoBo();
            payChannelMerchantIdInfoBo.setPayChannel(channel.name());
            payChannelMerchantIdInfoBo.setPayChannelName(channel.getCaption());

            List<PayChannelMerchantIdInfoBo.MerchantIdShotInfo> merchantIdShotInfos = merchantIdInfos.stream().map(merchantIdInfo ->
                    modelMapper.map(merchantIdInfo, PayChannelMerchantIdInfoBo.MerchantIdShotInfo.class)
            ).sorted(Comparator.comparing(PayChannelMerchantIdInfoBo.MerchantIdShotInfo::getUpdatedAt).reversed())
                    .collect(Collectors.toList());
            payChannelMerchantIdInfoBo.setMerchantIdShotInfos(merchantIdShotInfos);

            list.add(payChannelMerchantIdInfoBo);

        });

        list.sort(Comparator.comparing(payChannelMerchantIdInfoBo -> payChannelMerchantIdInfoBo.getPayChannel()));
        return list;
    }

    /**
     * 查询商户号详情
     */
    @Override
    public MerchantIdInfoBo getMerchantIdDetail(String payChannelName, String merchantId) {

        MerchantIdInfo merchantIdInfo = merchantIdRepository.safetyGetOne(PayChannelEnum.valueOf(payChannelName), merchantId);
        if (merchantIdInfo == null) {
            return null;
        }

        MerchantIdInfoBo merchantIdInfoBo = modelMapper.map(merchantIdInfo, MerchantIdInfoBo.class);

        // 嵌套字段组装
        Map<String, PayChannelFieldBo> fieldMap = new HashMap<>();
        if (configSmartFunctions.isSwitchOn(FunSwitchCode.USE_KMS_CERT_SWITCH, merchantId)) {
            // 对接kms
            merchantIdInfo.getFieldMapEncrypt().forEach((key, value) -> {
                PayChannelFieldBo payChannelFieldBo = modelMapper.map(value, PayChannelFieldBo.class);
                // type = file,需要设置版本号
                if (PayChannelFieldType.FILE.equals(value.getType()) && value.getModule() != null) {
                    Integer edition = ((FileModule) value.getModule()).getEdition();
                    payChannelFieldBo.setEdition(Optional.ofNullable(edition).orElse(0));
                }

                fieldMap.put(key, payChannelFieldBo);
            });
        } else {
            merchantIdInfo.getFieldMap().forEach((key, value) -> {
                PayChannelFieldBo payChannelFieldBo = modelMapper.map(value, PayChannelFieldBo.class);
                // type = file,需要设置版本号
                if (PayChannelFieldType.FILE.equals(value.getType()) && value.getModule() != null) {
                    Integer edition = ((FileModule) value.getModule()).getEdition();
                    payChannelFieldBo.setEdition(Optional.ofNullable(edition).orElse(0));
                }

                fieldMap.put(key, payChannelFieldBo);
            });
        }
        merchantIdInfoBo.setMerchantConfigArgs(fieldMap);

        return merchantIdInfoBo;
    }


    /**
     * 查询所支持的业务类型 ,并 根据渠道,查询渠道对应的商户号,用于页面下拉框取值
     */
    @Override
    public BizTypeAndMerchantIdBo getBizTypeAndMerchantId(String payChannelName) {
        // 通过枚举值获取业务类型,过滤 USER_PAY 和 CERTIFICATIONCREDIT

        BizTypeEnum[] values = BizTypeEnum.values();
        List<BizTypeAndMerchantIdBo.BizTypes> bizTypes = Arrays.stream(values)
                .filter(bizTypeEnum -> !bizTypeEnum.equals(BizTypeEnum.USER_PAY) && !bizTypeEnum.equals(BizTypeEnum.CERTIFICATIONCREDIT))
                .map(bizTypeEnum ->
                        BizTypeAndMerchantIdBo.BizTypes.builder()
                                .bizType(bizTypeEnum.name())
                                .bizTypeName(bizTypeEnum.getMessage())
                                .build()
                )
                .collect(Collectors.toList());

        // 增加分账类型 比较特殊,不能从枚举中取值
        BizTypeAndMerchantIdBo.BizTypes splitType = BizTypeAndMerchantIdBo.BizTypes.builder()
                .bizType(SPLIT)
                .bizTypeName("分账")
                .build();

        bizTypes.add(splitType);


        // 查询渠道对应的商户号
        List<MerchantIdInfo> merchantIdInfoList = merchantIdRepository.getByPayChannel(PayChannelEnum.valueOf(payChannelName));
        List<BizTypeAndMerchantIdBo.MerchantId> merchantIds = merchantIdInfoList.stream().map(merchantIdInfo ->
                BizTypeAndMerchantIdBo.MerchantId.builder()
                        .merchantId(merchantIdInfo.getMerchantId())
                        .merchantName(merchantIdInfo.getMerchantName())
                        .build()
        ).collect(Collectors.toList());

        return BizTypeAndMerchantIdBo.builder()
                .bizTypes(bizTypes)
                .merchantIds(merchantIds)
                .build();
    }

    private List<MulShareInfo> getMulShareInfo(List<SaveBizCodeConfigReq.BizTypeAndMerchant> bizTypeAndMerchants) {
        // 预处理,把类型为分账的先提取出来
        Optional<List<MulShareInfo>> mulShareInfoOpt = bizTypeAndMerchants.stream()
                .filter(bizTypeAndMerchant -> SPLIT.equals(bizTypeAndMerchant.getChannelBizType())
                        && CollectionUtils.isNotEmpty(bizTypeAndMerchant.getMulShareInfos()))
                .map(SaveBizCodeConfigReq.BizTypeAndMerchant::getMulShareInfos)
                .findFirst();
        List<MulShareInfo> mulShareInfos = mulShareInfoOpt.orElse(Lists.newArrayList());

        // 如果勾选了分账,则必须有 代扣或协议支付
        boolean match = bizTypeAndMerchants.stream()
                .anyMatch(bizTypeAndMerchant -> BizTypeEnum.WITHHOLD.name().equals(bizTypeAndMerchant.getChannelBizType())
                        || BizTypeEnum.CONTRACT_WITHHOLD.name().equals(bizTypeAndMerchant.getChannelBizType()));
        if (!CollectionUtils.isEmpty(mulShareInfos)
                && !match) {
            throw new CjjClientException(BIZ_CODE_CONFIG_SPLIT_CHECK_ERROR, BIZ_CODE_CONFIG_SPLIT_CHECK_MSG);
        }

        if (!CollectionUtil.isEmpty(mulShareInfos)) {
            // 分账信息中分账商户号或者对应业务类型不能为空
            long count = mulShareInfos.stream()
                    .filter(shareInfo -> Strings.isNullOrEmpty(shareInfo.getMerchantId()) || Strings.isNullOrEmpty(shareInfo.getShareCode()))
                    .count();
            if (count > 0) {
                throw new CjjClientException(BIZ_CODE_CONFIG_SPLIT_CHECK_ERROR, "分账商户号或者分账业务类型不能为空");
            }
        }

        return mulShareInfos;
    }

    private void checkBizCodeInfo(SaveBizCodeConfigReq saveBizCodeConfigReq) {

        saveBizCodeConfigReq.getPayChannelAndBizTypeAndMerchants().forEach(payChannelAndBizTypeAndMerchant -> {

            List<SaveBizCodeConfigReq.BizTypeAndMerchant> bizTypeAndMerchants = payChannelAndBizTypeAndMerchant.getBizTypeAndMerchants();

            // 商户号非空校验
            bizTypeAndMerchants.forEach(bizTypeAndMerchant -> {
                if (Strings.isNullOrEmpty(bizTypeAndMerchant.getChannelBizType())) {
                    throw new CjjClientException(BIZ_CODE_CONFIG_SAVE_CODE, "业务类型不能为空");
                }

                if (SPLIT.equals(bizTypeAndMerchant.getChannelBizType())) {
                    // 分账类型商户信息校验
                    if (CollectionUtils.isEmpty(bizTypeAndMerchant.getMulShareInfos())) {
                        throw new CjjClientException(BIZ_CODE_CONFIG_SAVE_CODE, "分账商户信息不能为空");
                    }
                    if (bizTypeAndMerchant.getMulShareInfos().stream()
                            .anyMatch(mulShareInfo -> StringUtils.isBlank(mulShareInfo.getShareCode()) || StringUtils.isBlank(mulShareInfo.getMerchantId()))) {
                        throw new CjjClientException(BIZ_CODE_CONFIG_SAVE_CODE, "分账商户对应业务场景和商户号不能为空");
                    }

                } else {
                    // 非分账类型商户信息校验
                    if (Strings.isNullOrEmpty(bizTypeAndMerchant.getMerchantId())) {
                        throw new CjjClientException(BIZ_CODE_CONFIG_SAVE_CODE, "商户号不能为空");
                    }
                }
            });

            // 如果勾选了分账,则必须有 代扣或协议支付
            boolean split = bizTypeAndMerchants.stream().anyMatch(bizTypeAndMerchant -> SPLIT.equals(bizTypeAndMerchant.getChannelBizType()));
            boolean match = bizTypeAndMerchants.stream()
                    .anyMatch(bizTypeAndMerchant -> BizTypeEnum.WITHHOLD.name().equals(bizTypeAndMerchant.getChannelBizType())
                            || BizTypeEnum.CONTRACT_WITHHOLD.name().equals(bizTypeAndMerchant.getChannelBizType()));

            if (split && !match) {
                throw new CjjClientException(BIZ_CODE_CONFIG_SPLIT_CHECK_ERROR, "分账必须勾选代扣或协议支付");
            }

        });

    }

    /**
     * 新增业务编码
     */
    @Override
    public void addBizCodeConfig(SaveBizCodeConfigReq req) {
        List<BizCodeConfig> bizCodeConfigs = bizCodeRepository.queryBizCodeByCode(req.getBizCode(), null);
        if (CollectionUtils.isNotEmpty(bizCodeConfigs)) {
            throw new CjjClientException(BIZ_CODE_CONFIG_SAVE_CODE, "bizCode已存在");
        }

        if (CollectionUtil.isEmpty(req.getPayChannelAndBizTypeAndMerchants())) {
            throw new CjjClientException(BIZ_CODE_CONFIG_SAVE_CODE, "业务类型不能为空");
        }

        // 新增的时候增加渠道非空判断
        long notSelectChannelTypeCnt = req.getPayChannelAndBizTypeAndMerchants().stream().filter(payChannelAndBizTypeAndMerchant -> CollectionUtil.isEmpty(payChannelAndBizTypeAndMerchant.getBizTypeAndMerchants())).count();
        if (notSelectChannelTypeCnt > 0) {
            throw new CjjClientException(BIZ_CODE_CONFIG_SAVE_CODE, "请勾选需要的业务类型");
        }

        checkBizCodeInfo(req);

        req.getPayChannelAndBizTypeAndMerchants().forEach(payChannelAndBizTypeAndMerchant -> {

            // 预处理,把类型为分账的先提取出来
            List<MulShareInfo> shareInfos = getMulShareInfo(payChannelAndBizTypeAndMerchant.getBizTypeAndMerchants());

            BizCodeConfig bizCodeConfig = modelMapper.map(req, BizCodeConfig.class);
            bizCodeConfig.setEnabled(true);
            bizCodeConfig.setExtend(new BizCodeConfig.Extend());
            bizCodeConfig.setShareMerchInfos(new BizCodeConfig.ShareMerchInfos());
            bizCodeConfig.setUpdatedBy(bizCodeConfig.getCreatedBy());

            try {
                String channel = payChannelAndBizTypeAndMerchant.getPayChannel();
                bizCodeConfig.setPayChannel(PayChannelEnum.valueOf(channel));
                payChannelAndBizTypeAndMerchant.getBizTypeAndMerchants().stream()
                        .filter(bizTypeAndMerchant -> !SPLIT.equals(bizTypeAndMerchant.getChannelBizType()))
                        .forEach(bizTypeAndMerchant -> {

                            MerchantIdInfo merchantIdInfo = merchantIdRepository.safetyGetOne(PayChannelEnum.valueOf(channel), bizTypeAndMerchant.getMerchantId());
                            bizCodeConfig.setChannelBizType(BizTypeEnum.valueOf(bizTypeAndMerchant.getChannelBizType()));
                            bizCodeConfig.setMerchantId(merchantIdInfo.getMerchantId());
                            bizCodeConfig.setMerchantName(merchantIdInfo.getMerchantName());

                            // 代扣，协议支付 设置分账到扩展字段
                            if ((BizTypeEnum.WITHHOLD.equals(BizTypeEnum.valueOf(bizTypeAndMerchant.getChannelBizType()))
                                    || BizTypeEnum.CONTRACT_WITHHOLD.equals(BizTypeEnum.valueOf(bizTypeAndMerchant.getChannelBizType())))
                                    && !CollectionUtils.isEmpty(shareInfos)) {
                                BizCodeConfig.ShareMerchInfos shareMerchInfos = bizCodeConfig.getShareMerchInfos();
                                shareMerchInfos.setMulShareInfos(shareInfos);
                            }

                            bizCodeRepository.save(bizCodeConfig);

                        });
            } catch (Exception e) {
                log.warn("add bizCode config error. req is {}", JSON.toJSONString(req), e);
                throw new CjjServerException(BIZ_CODE_CONFIG_SAVE_CODE, ErrorResponseConstants.BIZ_CODE_CONFIG_SAVE_MSG);
            }
        });
        payConfigCacheService.clearAll();

        // insert log
        saveUpdateBizCodeLog(req.getBizCode(), req.getCreatedBy(), ActionTypes.ADD, null);
    }

    /**
     * 修改业务编码
     * 存在的场景比较多，修改可能数据库之前存在，现在反选就是禁用；还是之前没有，现在勾选；还有之前有，现在也有，但是数据修改
     * 三种场景，维度先以DB数据为维度，判断传入的数据中，是否存在之前有，本次提交没有，那全部禁用；
     * 然后在以传入数据为维度，判断DB是否存在
     */
    @Override
    public void updateBizCodeConfig(SaveBizCodeConfigReq req) {
        List<BizCodeConfig> bizCodeConfigsOriginalFromDB = bizCodeRepository.queryBizCodeByCode(req.getBizCode(), null);
        if (CollectionUtil.isEmpty(bizCodeConfigsOriginalFromDB)) {
            throw new CjjClientException(BIZ_CODE_CONFIG_SAVE_CODE, "bizCode 不存在");
        }

        // 重新查一遍，主要是为了记录日志，操作前
        List<BizCodeConfig> originalBizCodeConfig = bizCodeRepository.queryBizCodeByCode(req.getBizCode(), null);

        checkBizCodeInfo(req);

        List<BizCodeConfig> enabledBizCodeConfigsFromDB = bizCodeConfigsOriginalFromDB.stream().filter(BizCodeConfig::getEnabled).collect(Collectors.toList());

        // DB中以前存在的渠道记录
        Map<PayChannelEnum, List<BizCodeConfig>> payChannelListMapFromDB = enabledBizCodeConfigsFromDB.stream().collect(Collectors.groupingBy(BizCodeConfig::getPayChannel));

        List<BizCodeConfig> insertList = Lists.newArrayList();
        List<BizCodeConfig> updateList = Lists.newArrayList();
        List<BizCodeConfig> disableList = Lists.newArrayList();

        // 传入的以渠道分组，汇总的数据
        Map<String, List<SaveBizCodeConfigReq.BizTypeAndMerchant>> inputChannelMap = req.getPayChannelAndBizTypeAndMerchants().stream()
                .filter(e -> CollectionUtils.isNotEmpty(e.getBizTypeAndMerchants()))
                .collect(Collectors.groupingBy(
                        SaveBizCodeConfigReq.PayChannelAndBizTypeAndMerchant::getPayChannel,
                        Collectors.collectingAndThen(Collectors.toList(), this::flatMapBizTypeAndMerchant))
                );

        // 以数据库中的数据为维度，对传入的进行分类，修改、新增
        payChannelListMapFromDB.forEach((payChannel, bizCodeConfigListFromDB) -> {

            // 判断传入的是否包含该渠道，如果包含，进行逻辑，否则，表示之前有，提交的数据没有，则禁用
            if (inputChannelMap.containsKey(payChannel.name())) {
                // db和req中同时存在，对原有bizCode信息进行修改
                List<SaveBizCodeConfigReq.BizTypeAndMerchant> inputBizTypeAndMerchants = inputChannelMap.get(payChannel.name());

                // 查看DB中的业务类型是否存在传入的业务类型中，筛选出需要禁用的bizCode
                List<String> inputBizTypes = inputBizTypeAndMerchants.stream().map(SaveBizCodeConfigReq.BizTypeAndMerchant::getChannelBizType).collect(Collectors.toList());
                List<BizCodeConfig> bizCodeConfigs = bizCodeConfigListFromDB.stream().filter(bizCodeConfig -> !inputBizTypes.contains(bizCodeConfig.getChannelBizType().name())).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(bizCodeConfigs)) {
                    disableList.addAll(bizCodeConfigs);
                }

                // 分账商户信息
                List<MulShareInfo> shareInfos = getMulShareInfo(inputBizTypeAndMerchants);

                // 根据传入的业务类型，进行判断，有可能新增、修改
                inputBizTypeAndMerchants.forEach(bizTypeAndMerchant -> {

                    if (SPLIT.equals(bizTypeAndMerchant.getChannelBizType())) {
                        return;
                    }

                    BizCodeConfig.ShareMerchInfos shareMerchInfos = null;
                    // 代扣，协议支付 设置分账到扩展字段
                    if ((BizTypeEnum.WITHHOLD.equals(BizTypeEnum.valueOf(bizTypeAndMerchant.getChannelBizType())) ||
                            BizTypeEnum.CONTRACT_WITHHOLD.equals(BizTypeEnum.valueOf(bizTypeAndMerchant.getChannelBizType())))
                            && !CollectionUtils.isEmpty(shareInfos)) {
                        shareMerchInfos = new BizCodeConfig.ShareMerchInfos();
                        shareMerchInfos.setMulShareInfos(shareInfos);
                    }

                    Optional<BizCodeConfig> bizCodeConfigOptional = bizCodeRepository.getOne(
                            req.getBizCode(), payChannel, BizTypeEnum.valueOf(bizTypeAndMerchant.getChannelBizType()),
                            null);
                    // 根据传入的业务类型，查询是否已经存在
                    if (bizCodeConfigOptional.isPresent()) {
                        // 如果存在DB中，前端又传入了，如果状态是禁用，则启用
                        BizCodeConfig bizCodeConfig = bizCodeConfigOptional.get();
                        modelMapper.map(req, bizCodeConfig);

                        if (!bizCodeConfig.getEnabled()) {
                            bizCodeConfig.setEnabled(true);
                        }
                        bizCodeConfig.setShareMerchInfos(new BizCodeConfig.ShareMerchInfos());
                        if (shareMerchInfos != null) {
                            bizCodeConfig.setShareMerchInfos(shareMerchInfos);
                        }
                        bizCodeConfig.setMerchantId(bizTypeAndMerchant.getMerchantId());
                        MerchantIdInfo merchantIdInfo = merchantIdRepository.safetyGetOne(payChannel, bizTypeAndMerchant.getMerchantId());
                        bizCodeConfig.setMerchantName(merchantIdInfo.getMerchantName());
                        updateList.add(bizCodeConfig);
                    } else {
                        // 渠道下新增某种业务类型
                        BizCodeConfig bizCodeConfig = modelMapper.map(req, BizCodeConfig.class);
                        bizCodeConfig.setEnabled(true);
                        bizCodeConfig.setShareMerchInfos(new BizCodeConfig.ShareMerchInfos());
                        if (shareMerchInfos != null) {
                            bizCodeConfig.setShareMerchInfos(shareMerchInfos);
                        }
                        bizCodeConfig.setChannelBizType(BizTypeEnum.valueOf(bizTypeAndMerchant.getChannelBizType()));
                        MerchantIdInfo merchantIdInfo = merchantIdRepository.safetyGetOne(payChannel, bizTypeAndMerchant.getMerchantId());
                        bizCodeConfig.setMerchantId(merchantIdInfo.getMerchantId());
                        bizCodeConfig.setMerchantName(merchantIdInfo.getMerchantName());
                        bizCodeConfig.setPayChannel(payChannel);

                        insertList.add(bizCodeConfig);
                    }
                });
            } else {
                // 该渠道下的业务都需要禁用
                disableList.addAll(bizCodeConfigListFromDB);
            }
        });

        // 前端传入，但DB没有（可能是禁用）
        inputChannelMap.forEach((payChannel, bizTypeAndMerchants) -> {
            if (!payChannelListMapFromDB.containsKey(PayChannelEnum.valueOf(payChannel))) {

                List<MulShareInfo> shareInfos = getMulShareInfo(bizTypeAndMerchants);

                bizTypeAndMerchants.forEach(bizTypeAndMerchant -> {

                    if (SPLIT.equals(bizTypeAndMerchant.getChannelBizType())) {
                        return;
                    }

                    BizCodeConfig bizCodeConfig = modelMapper.map(req, BizCodeConfig.class);

                    // 代扣，协议支付 设置分账到扩展字段
                    if ((BizTypeEnum.WITHHOLD.equals(BizTypeEnum.valueOf(bizTypeAndMerchant.getChannelBizType())) ||
                            BizTypeEnum.CONTRACT_WITHHOLD.equals(BizTypeEnum.valueOf(bizTypeAndMerchant.getChannelBizType())))
                            && !CollectionUtils.isEmpty(shareInfos)) {
                        BizCodeConfig.ShareMerchInfos shareMerchInfos = new BizCodeConfig.ShareMerchInfos();
                        shareMerchInfos.setMulShareInfos(shareInfos);
                        bizCodeConfig.setShareMerchInfos(shareMerchInfos);
                    }

                    // 判断是否是禁用状态
                    Optional<BizCodeConfig> optional = bizCodeRepository.getOne(
                            req.getBizCode(), PayChannelEnum.valueOf(payChannel),
                            BizTypeEnum.valueOf(bizTypeAndMerchant.getChannelBizType()),
                            null);
                    if (optional.isPresent()) {
                        // 修改为启用
                        BizCodeConfig bizCode = optional.get();
                        modelMapper.map(bizCode, bizCodeConfig);
                        bizCodeConfig.setEnabled(true);
                        updateList.add(bizCodeConfig);
                        return;
                    }

                    // 新增
                    bizCodeConfig.setEnabled(true);
                    if (bizCodeConfig.getShareMerchInfos() == null) {
                        bizCodeConfig.setShareMerchInfos(new BizCodeConfig.ShareMerchInfos());
                    }
                    bizCodeConfig.setChannelBizType(BizTypeEnum.valueOf(bizTypeAndMerchant.getChannelBizType()));
                    MerchantIdInfo merchantIdInfo = merchantIdRepository.safetyGetOne(PayChannelEnum.valueOf(payChannel), bizTypeAndMerchant.getMerchantId());
                    bizCodeConfig.setMerchantId(merchantIdInfo.getMerchantId());
                    bizCodeConfig.setPayChannel(PayChannelEnum.valueOf(payChannel));
                    bizCodeConfig.setMerchantName(merchantIdInfo.getMerchantName());

                    insertList.add(bizCodeConfig);
                });

            }
        });

        insertList.forEach(bizCodeConfig -> bizCodeRepository.save(bizCodeConfig));

        updateList.forEach(bizCodeConfig -> bizCodeRepository.updateByBizCode(bizCodeConfig));

        disableList.forEach(bizCodeConfig -> {
            bizCodeConfig.setEnabled(false);
            bizCodeRepository.updateByBizCode(bizCodeConfig);
        });

        payConfigCacheService.clearAll();

        // 记录日志
        saveUpdateBizCodeLog(req.getBizCode(), req.getUpdatedBy(), ActionTypes.UPDATE, originalBizCodeConfig);
    }

    private List<SaveBizCodeConfigReq.BizTypeAndMerchant> flatMapBizTypeAndMerchant(
            List<SaveBizCodeConfigReq.PayChannelAndBizTypeAndMerchant> list) {
        return list.stream()
                .flatMap(e -> e.getBizTypeAndMerchants().stream())
                .collect(Collectors.toList());
    }

    private void saveUpdateBizCodeLog(String bizCode, String operator, String actionType, List<BizCodeConfig> beforeConfigs) {

        // 根据bizCode查询，所有配置
        List<BizCodeConfig> afterConfigs = bizCodeRepository.queryBizCodeByCode(bizCode, null);

        if (ActionTypes.ADD.equals(actionType)) {
            TradeLog tradeLog = TradeLog.builder()
                    .bizType("bizCode配置")
                    .bizNo(bizCode)
                    .action(ActionTypes.ADD)
                    .actionDesc("新增bizCode")
                    .systemCode("payment")
                    .createdBy(operator)
                    .updatedBy(operator)
                    .remark(JSON.toJSONString(ImmutableMap.of(GetChangeData.AFTER, getSaveBizCodeConfigReqForLog(bizCode, afterConfigs))))
                    .build();
            tradeLogService.addLog(tradeLog);
            return;
        }

        SaveBizCodeConfigReq afterBizCodeConfigReq = getSaveBizCodeConfigReqForLog(bizCode, afterConfigs);
        SaveBizCodeConfigReq beforeBizCodeConfigReq = getSaveBizCodeConfigReqForLog(bizCode, beforeConfigs);

        TradeLog tradeLog = TradeLog.builder()
                .bizType("bizCode配置")
                .bizNo(bizCode)
                .action(ActionTypes.UPDATE)
                .actionDesc("修改bizCode")
                .systemCode("payment")
                .createdBy(operator)
                .updatedBy(operator)
                .remark(JSON.toJSONString(GetChangeData.compareFields(beforeBizCodeConfigReq, afterBizCodeConfigReq, null)))
                .build();
        tradeLogService.addLog(tradeLog);
    }

    private SaveBizCodeConfigReq getSaveBizCodeConfigReqForLog(String bizCode, List<BizCodeConfig> afterConfigs) {
        if (CollectionUtil.isEmpty(afterConfigs)) {
            return SaveBizCodeConfigReq.builder()
                    .bizCode(bizCode)
                    .build();
        }

        List<BizCodeConfig> enableList = afterConfigs.stream().filter(BizCodeConfig::getEnabled).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(enableList)) {
            return SaveBizCodeConfigReq.builder()
                    .bizCode(bizCode)
                    .bizName(afterConfigs.get(0).getBizName())
                    .bizDesc(afterConfigs.get(0).getBizDesc())
                    .build();
        }

        List<SaveBizCodeConfigReq.PayChannelAndBizTypeAndMerchant> list = Lists.newArrayList();
        Map<PayChannelEnum, List<BizCodeConfig>> payChannelListMap = enableList.stream().collect(Collectors.groupingBy(BizCodeConfig::getPayChannel));
        payChannelListMap.forEach((payChannel, bizCodeConfigs) -> {

            List<SaveBizCodeConfigReq.BizTypeAndMerchant> bizTypeAndMerchants = Lists.newArrayList();
            // SPLIT, 分账商户信息
            Map<String, SaveBizCodeConfigReq.BizTypeAndMerchant> mulShareInfo = new HashMap<>();

            bizCodeConfigs.stream().forEach(bizCodeConfig -> {
                SaveBizCodeConfigReq.BizTypeAndMerchant bizTypeAndMerchant = SaveBizCodeConfigReq.BizTypeAndMerchant.builder()
                        .channelBizType(bizCodeConfig.getChannelBizType().name())
                        .merchantId(bizCodeConfig.getMerchantId())
                        .build();

                if (BizTypeEnum.WITHHOLD.equals(bizCodeConfig.getChannelBizType())
                        || BizTypeEnum.CONTRACT_WITHHOLD.equals(bizCodeConfig.getChannelBizType())
                        && bizCodeConfig.getShareMerchInfos() != null
                        && !CollectionUtils.isEmpty(bizCodeConfig.getShareMerchInfos().getMulShareInfos())) {
                    // 代扣 或者 协议支付 需要记录分账商户信息，代扣或者协议支付对应的分账商户信息是同一个

                    SaveBizCodeConfigReq.BizTypeAndMerchant splitMerchant = mulShareInfo.get(SPLIT);
                    if (splitMerchant == null) {
                        SaveBizCodeConfigReq.BizTypeAndMerchant shareBizTypeAndMerchant = SaveBizCodeConfigReq.BizTypeAndMerchant.builder()
                                .channelBizType(SPLIT)
                                .mulShareInfos(bizCodeConfig.fetchShareMerchInfos().getMulShareInfos())
                                .build();
                        mulShareInfo.put(SPLIT, shareBizTypeAndMerchant);
                    }
                }
                bizTypeAndMerchants.add(bizTypeAndMerchant);
            });

            if (mulShareInfo.get(SPLIT) != null && !CollectionUtils.isEmpty(mulShareInfo.get(SPLIT).getMulShareInfos())) {
                // 分账商户信息
                bizTypeAndMerchants.add(mulShareInfo.get(SPLIT));
            }

            SaveBizCodeConfigReq.PayChannelAndBizTypeAndMerchant payChannelAndBizTypeAndMerchant = SaveBizCodeConfigReq.PayChannelAndBizTypeAndMerchant.builder()
                    .payChannel(payChannel.name())
                    .bizTypeAndMerchants(bizTypeAndMerchants)
                    .build();
            list.add(payChannelAndBizTypeAndMerchant);
        });

        return SaveBizCodeConfigReq.builder()
                .bizCode(bizCode)
                .bizName(enableList.get(0).getBizName())
                .bizDesc(enableList.get(0).getBizDesc())
                .payChannelAndBizTypeAndMerchants(list)
                .build();
    }

    @Override
    public BizCodeConfigListRep getBizCodeConfigList(QueryBizCodeConfigReq req) {
        req.setBizCode(StringUtils.trimToNull(req.getBizCode()));
        req.setBizName(StringUtils.trimToNull(req.getBizName()));
        List<BizCodeConfigShortInfoBo> bizCodeConfigShortInfoBos = new ArrayList<>();
        int totalCount = bizCodeRepository.queryBizCodeCnt(req);

        // 先查询bizCode,然后再根据code查询其他信息
        Map<String, List<String>> bizCodeListMap = bizCodeRepository.queryBizCodeListByInput(req);
        bizCodeListMap.forEach((key, list) -> {
            // 这里特殊设置下，清空输入的参数，只根据bizCodeList查询
            req.setBizCode(null);
            req.setBizName(null);
            // 查询出来的bizCode 既在code表,又存在快照表
            if ("bothHave".equals(key) && !CollectionUtils.isEmpty(list)) {
                req.setBizCodeList(list);
                req.setHaveSnapshotFlag(true);
                getBizCodeListInfo(req, bizCodeConfigShortInfoBos);
            } else if ("existsBizCode".equals(key) && !CollectionUtils.isEmpty(list)) {
                // 只存在bizCode表中
                req.setBizCodeList(list);
                req.setHaveSnapshotFlag(false);
                getBizCodeListInfo(req, bizCodeConfigShortInfoBos);
            }
        });

        return BizCodeConfigListRep.builder()
                .list(bizCodeConfigShortInfoBos)
                .totalCount(totalCount)
                .pageNum(req.getPageNum())
                .build();
    }

    /**
     * 将数据库对象PO封装前端数据结构,由于数据库保存的是扁平化最小维度,该方法把数据进行规整
     * 页面显示对于禁用状态的记录，比如bizCode = A的记录，只有一条，但是禁用状态，仍然需要返回A记录，但其渠道不需要
     */
    private void getBizCodeListInfo(QueryBizCodeConfigReq req, List<BizCodeConfigShortInfoBo> bizCodeConfigShortInfoBos) {
        List<BizCodeConfig> bizCodeConfigs = bizCodeRepository.queryBizCodeConfigList(req);

        // 将bizCode 信息分组汇总
        Map<String, List<BizCodeConfig>> stringListMap = bizCodeConfigs.stream()
                .collect(Collectors.groupingBy(PayConfigMgrServiceImpl::fetchGroupKey));

        // key:bizCode  value:支持的渠道集合
        Map<String, List<String>> bizCodePayChannelMap = new HashMap<>();

        // key:bizCode value:bizCodeName
        Map<String, String> bizCodeAndNameMap = new HashMap<>();

        stringListMap.forEach((bizCodeAndPayChannel, bizCodeList) -> {
            // 每个元素格式 bizCode#bizCodeName#payChannel
            List<PayChannelEnum> payChannelList = bizCodeList.stream().filter(BizCodeConfig::getEnabled).map(BizCodeConfig::getPayChannel).collect(Collectors.toList());
            String[] split = bizCodeAndPayChannel.split("#");
            String bizCode = split[0];
            String bizCodeName = split[1];

            String payChannelName = null;
            if (payChannelList.contains(PayChannelEnum.valueOf(split[2]))) {
                payChannelName = PayChannelEnum.valueOf(split[2]).getCaption();
            }

            if (bizCodePayChannelMap.containsKey(bizCode)) {
                List<String> payChannels = bizCodePayChannelMap.get(bizCode);
                if (payChannelName != null) {
                    payChannels.add(payChannelName);
                }
            } else {
                if (payChannelName != null) {
                    bizCodePayChannelMap.put(bizCode, Lists.newArrayList(payChannelName));
                }
                bizCodeAndNameMap.put(bizCode, bizCodeName);
            }
        });

        bizCodeAndNameMap.forEach((bizCode, bizCodeName) -> {
            List<String> payChannelNames = bizCodePayChannelMap.get(bizCode);
            if (CollectionUtils.isNotEmpty(payChannelNames)) {
                payChannelNames.sort(Collator.getInstance(Locale.CHINA));
            }

            BizCodeConfigShortInfoBo bo = BizCodeConfigShortInfoBo.builder()
                    .bizCode(bizCode)
                    .bizName(bizCodeName)
                    .payChannels(payChannelNames)
                    .build();

            if (req.isHaveSnapshotFlag()) {
                bo.setSnapshotNo(bizCode);
            }
            bizCodeConfigShortInfoBos.add(bo);
        });
    }

    /**
     * 多字段分组
     */
    private static String fetchGroupKey(BizCodeConfig bizCodeConfig) {
        return bizCodeConfig.getBizCode() + "#" + bizCodeConfig.getBizName() + "#" + bizCodeConfig.getPayChannel();
    }

    /**
     * 多字段分组
     */
    private static String groupKey(BizCodeConfig bizCodeConfig) {
        return bizCodeConfig.getPayChannel() + "#" + bizCodeConfig.getChannelBizType().name();
    }

    /**
     * 查询bizCode详情
     */
    @Override
    public BizCodeConfigDetailBo getBizCodeConfigDetail(String bizCode) {
        List<BizCodeConfig> bizCodeConfigs = bizCodeRepository.queryBizCodeByCode(bizCode, null);
        if (CollectionUtils.isEmpty(bizCodeConfigs)) {
            return null;
        }

        BizCodeConfigDetailBo configDetailBo = new BizCodeConfigDetailBo();

        Map<String, List<BizCodeConfig>> codeAndConfigInfoMap = bizCodeConfigs.stream()
                .collect(Collectors.groupingBy(PayConfigMgrServiceImpl::groupKey));

        // payChannel, List<BizCodeConfigDetailBo.ChannelBizType>
        Map<String, List<BizCodeConfigDetailBo.ChannelBizType>> map = new HashMap<>();
        // payChannel, 老的分账商户信息
        Map<String, BizCodeConfig.Extend> extendMap = new HashMap<>();
        // payChannel, 新的分账商户信息
        Map<String, BizCodeConfig.ShareMerchInfos> mulShareInfoMap = new HashMap<>();

        codeAndConfigInfoMap.forEach((groupByFields, configs) -> {
            String[] split = groupByFields.split("#");
            String bizType = split[1];
            BizCodeConfig config = configs.get(0);

            BizCodeConfigDetailBo.ChannelBizType channelBizType = BizCodeConfigDetailBo.ChannelBizType
                    .builder()
                    .channelBizType(bizType)
                    .merchantId(config.getMerchantId())
                    .build();

            List<BizCodeConfig> enableCodeList = configs.stream().filter(BizCodeConfig::getEnabled).collect(Collectors.toList());
            enableCodeList.forEach(bizCodeConfig -> {
                // 老的分账商户信息
                if (bizCodeConfig.getExtend() != null && bizCodeConfig.getExtend().getShareInfo() != null) {
                    extendMap.put(bizCodeConfig.getPayChannel().name(), bizCodeConfig.getExtend());
                }
                if (bizCodeConfig.getShareMerchInfos() != null
                        && !CollectionUtils.isEmpty(bizCodeConfig.getShareMerchInfos().getMulShareInfos())) {
                    mulShareInfoMap.put(bizCodeConfig.getPayChannel().name(), bizCodeConfig.getShareMerchInfos());
                }

                if (map.containsKey(bizCodeConfig.getPayChannel().name())) {
                    List<BizCodeConfigDetailBo.ChannelBizType> channelBizTypes = map.get(config.getPayChannel().name());
                    channelBizTypes.add(channelBizType);
                } else {
                    map.put(bizCodeConfig.getPayChannel().name(), Lists.newArrayList(channelBizType));
                }
            });

            configDetailBo.setBizCode(config.getBizCode());
            configDetailBo.setBizName(config.getBizName());
            configDetailBo.setBizDesc(config.getBizDesc());

        });

        // 遍历渠道商户信息
        map.forEach((payChannel, bizTypes) -> {
            if (extendMap != null && extendMap.get(payChannel) != null && extendMap.get(payChannel).getShareInfo() != null) {
                bizTypes.add(BizCodeConfigDetailBo.ChannelBizType.builder().channelBizType(SPLIT).merchantId(extendMap.get(payChannel).getShareInfo().getMerchantId()).build());
            }

            if (!MapUtils.isEmpty(mulShareInfoMap)
                    && mulShareInfoMap.get(payChannel) != null
                    && !CollectionUtils.isEmpty(mulShareInfoMap.get(payChannel).getMulShareInfos())) {
                bizTypes.add(BizCodeConfigDetailBo.ChannelBizType.builder().channelBizType(SPLIT).mulShareInfos(mulShareInfoMap.get(payChannel).getMulShareInfos()).build());
            }

            BizCodeConfigDetailBo.PayChannelAndBizType payChannelAndBizType = BizCodeConfigDetailBo.PayChannelAndBizType
                    .builder()
                    .payChannel(payChannel)
                    .channelBizTypes(bizTypes)
                    .build();

            List<BizCodeConfigDetailBo.PayChannelAndBizType> payChannelAndBizTypes = configDetailBo.getPayChannelAndBizTypes();
            if (CollectionUtils.isNotEmpty(payChannelAndBizTypes)) {
                payChannelAndBizTypes.add(payChannelAndBizType);
            } else {
                payChannelAndBizTypes = Lists.newArrayList(payChannelAndBizType);
            }
            configDetailBo.setPayChannelAndBizTypes(payChannelAndBizTypes);
        });

        return configDetailBo;
    }

}
