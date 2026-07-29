package cn.caijiajia.payment.service.common.impl;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.configuration.entity.PaymentPayConfigFunctions;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.ShareCodeEnum;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.payment.domain.bo.common.TransShareLogBo;
import cn.caijiajia.payment.domain.dto.TransShareLogInfo;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import cn.caijiajia.payment.repository.dto.QueryBizCodeConfigReq;
import cn.caijiajia.payment.repository.dto.TransShareLog;
import cn.caijiajia.payment.repository.manager.master.IBizCodeRepository;
import cn.caijiajia.payment.repository.manager.master.ITransShareLogRepository;
import cn.caijiajia.payment.service.common.ITransShareLogService;
import cn.caijiajia.payment.service.manage.payconfig.IPayConfigCommonGather;
import cn.caijiajia.payment.service.merchpay.collaborativeentity.MulEntityDataShardingTableService;
import cn.caijiajia.payment.util.CollectionUtil;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Enums;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.http.util.Args;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * trans share log 服务
 *
 * @date 2021-09-24 16:52
 */
@Service
public class TransShareLogServiceImpl implements ITransShareLogService {

    @Autowired
    private IBizCodeRepository bizCodeRepository;

    @Autowired
    private PaymentPayConfigFunctions paymentPayConfigFunctions;

    @Autowired
    private IPayConfigCommonGather payConfigCommonGather;

    @Autowired
    private ITransShareLogRepository transShareLogRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private MulEntityDataShardingTableService mulEntityDataShardingTableService;


    @Override
    public void partWithholdAmountShareBizConfigCheck(List<MulShareInfo> mulShareInfoList, Long totalAmount, String bizCode) {

    }

    @Override
    public void allAmountShare4OneChannelCheck(List<MulShareInfo> mulShareInfoList, Long totalAmount, String bizCode, ThirdPartyChannel thirdPartyChannel) {
        Args.notBlank(bizCode, "bizCode");
        Args.notNull(thirdPartyChannel, "thirdPartyChannel");

        if (CollectionUtils.isEmpty(mulShareInfoList)) {
            return;
        }

        boolean illegalShareInfo = mulShareInfoList.stream()
                .anyMatch(shareInfo -> (StringUtils.isBlank(shareInfo.getShareCode())
                        || !Enums.getIfPresent(ShareCodeEnum.class, shareInfo.getShareCode()).isPresent()
                        || shareInfo.getShareAmount() == null
                        || shareInfo.getShareAmount() < 0)
                );
        if (illegalShareInfo) {
            // 多方分账，分账类型 或者 分账金额 不能为null
            throw ExceptionUtils.newClientException(ErrorRspCodeEnum.API_USER_PAY_REQUEST_SHARE_BIZ_TYPE_OR_SHARE_AMOUNT_IS_NULL);
        }

        // 支付宝sdk支付场景中 分账总金额 == 支付总金额
        int shareAmountSum = mulShareInfoList.stream().mapToInt(MulShareInfo::getShareAmount).sum();
        if (shareAmountSum != totalAmount) {
            // 分账总金额 != 总金额(amount)
            throw ExceptionUtils.newClientException(ErrorRspCodeEnum.API_USER_PAY_REQUEST_SHARE_AMOUNT_SUM_NOT_EQUAL_TOTAL_AMOUNT_ERROR);
        }

        // 当前bizCode支持的分账业务类型
        QueryBizCodeConfigReq bizCodeConfigReq = QueryBizCodeConfigReq.builder()
                .bizCode(bizCode)
                .bizTypeEnums(Lists.newArrayList(BizTypeEnum.WITHHOLD, BizTypeEnum.CONTRACT_WITHHOLD))
                .thirdPartyChannel(thirdPartyChannel)
                .enable(true)
                .build();
        List<BizCodeConfig> bizCodeConfigs = bizCodeRepository.queryBizCodeConfigList(bizCodeConfigReq);
        List<String> supportBizType = bizCodeConfigs.stream()
                .map(BizCodeConfig::fetchShareMerchInfos)
                .filter(shareMerchInfos -> !CollectionUtils.isEmpty(shareMerchInfos.getMulShareInfos())
                        && shareMerchInfos.getMulShareInfos().size() == mulShareInfoList.size())
                .flatMap(shareMerchInfos -> shareMerchInfos.getMulShareInfos().stream()
                        .map(MulShareInfo::getShareCode))
                .distinct()
                .collect(Collectors.toList());

        // bizCode支持的分账业务类型 和 请求中分账类型 差异
        HashSet<String> supportBizTypeSet = Sets.newHashSet(supportBizType);
        Set<String> formShareBizType = mulShareInfoList.stream()
                .map(MulShareInfo::getShareCode)
                .collect(Collectors.toSet());
        Sets.SetView<String> diffBizTypes = Sets.difference(supportBizTypeSet, formShareBizType);
        if (supportBizType.size() != mulShareInfoList.size()
                || diffBizTypes.size() > 0) {
            // 分账商户数量 及 业务类型 要和当前bizCode在页面上配置的一致
            throw ExceptionUtils.newClientException(ErrorRspCodeEnum.API_USER_PAY_REQUEST_SHARE_INFO_DIFF_DB_SHARE_INFO);
        }
    }

    @Override
    public void fullShareInfo4OneChannel(List<MulShareInfo> mulShareInfoList, Long totalAmount, String bizCode, ThirdPartyChannel thirdPartyChannel) {
        // 分账商户校验
        allAmountShare4OneChannelCheck(mulShareInfoList, totalAmount, bizCode, thirdPartyChannel);

        // 当前bizCode支持的分账业务类型
        QueryBizCodeConfigReq bizCodeConfigReq = QueryBizCodeConfigReq.builder()
                .bizCode(bizCode)
                .bizTypeEnums(Lists.newArrayList(BizTypeEnum.WITHHOLD, BizTypeEnum.CONTRACT_WITHHOLD))
                .thirdPartyChannel(thirdPartyChannel)
                .enable(true)
                .build();
        List<BizCodeConfig> bizCodeConfigs = bizCodeRepository.queryBizCodeConfigList(bizCodeConfigReq);
        BizCodeConfig bizCodeConfig = bizCodeConfigs.get(0);

        // 分账信息非空判断
        BizCodeConfig.ShareMerchInfos shareMerchInfo = bizCodeConfig.getShareMerchInfos();
        if (Objects.isNull(shareMerchInfo) || CollectionUtils.isEmpty(shareMerchInfo.getMulShareInfos())){
            return;
        }
        List<MulShareInfo> dbMulShareInfoList = shareMerchInfo.getMulShareInfos();
        // key:value  --> shareCode:shareMerchId
        Map<String, String> shareCodeMerchIdMap = dbMulShareInfoList.stream().collect(Collectors.toMap(MulShareInfo::getShareCode, MulShareInfo::getMerchantId));

        // 分账商户号
        mulShareInfoList.forEach(mulShareInfo -> mulShareInfo.setMerchantId(shareCodeMerchIdMap.get(mulShareInfo.getShareCode())));
    }

    @Override
    public List<TransShareLogInfo> listByTransLogTransSerial(String transSerial) {

        List<TransShareLog> transShareLogList = transShareLogRepository.listByTransLogTransSerial(transSerial);

        if (CollectionUtils.isEmpty(transShareLogList)) {
            return null;
        }

        return transShareLogList.stream()
                .map(transShareLog -> modelMapper.map(transShareLog, TransShareLogInfo.class))
                .collect(Collectors.toList());

    }

    @Override
    public List<TransShareLogInfo> listTransSerial(String transSerial, String merchSerial, TransResultStatus transResultStatus) {
        List<TransShareLog> transShareLogList = transShareLogRepository.listTransSerial(transSerial, merchSerial, transResultStatus);

        if (CollectionUtils.isEmpty(transShareLogList)) {
            return null;
        }

        List<TransShareLogInfo> transShareLogInfoList = transShareLogList.stream()
                .map(transShareLog -> mapTransShareLog2TransShareLogInfo(transShareLog))
                .collect(Collectors.toList());
        return transShareLogInfoList;
    }

    @Override
    public int initShareInfo(TransShareLogBo transShareLogBo) {

        List<MulShareInfo> mulShareInfoList = transShareLogBo.getMulShareInfoList();
        String bizCode = transShareLogBo.getBizCode();
        ThirdPartyChannel thirdPartyChannel = transShareLogBo.getThirdPartyChannel();

        if (CollectionUtil.isEmpty(mulShareInfoList)) {
            // 不需要分账
            return 0;
        }

        // 1.根据渠道code 获取渠道真实code码及业务类型（payChannel + 业务类型）
        Optional<Pair<PayChannelEnum, BizTypeEnum>> pairOptional = paymentPayConfigFunctions.parseChannelForUserPay(thirdPartyChannel);
        if (!pairOptional.isPresent()) {
            // 渠道配置错误
            throw new CjjServerException(ErrorRspCodeEnum.INNER_ERROR_FOR_CONFIG.getCode(), ErrorRspCodeEnum.INNER_ERROR_FOR_CONFIG.getMsg());
        }

        //  2.payChannel + 业务类型 -> 获取分账商户配置信息(业务类型,商户号)
        Pair<PayChannelEnum, BizTypeEnum> pair = pairOptional.get();
        List<MulShareInfo> shareMerchantInfosConfig = payConfigCommonGather.shareMerchantInfos(bizCode, pair.getLeft(), pair.getRight());
        // 业务类型 - 商户号
        Map<String, String> merchantBizIdConfig = shareMerchantInfosConfig
                .stream()
                .filter(mulShareInfo -> !StringUtils.isBlank(mulShareInfo.getMerchantId()))
                .collect(Collectors.toMap(MulShareInfo::getShareCode, MulShareInfo::getMerchantId));
        if (CollectionUtil.isEmpty(shareMerchantInfosConfig)) {
            // 分账商户信息不存在
            throw new CjjServerException(ErrorRspCodeEnum.SHARE_MERCHANT_ID_ERROR.getCode(), ErrorRspCodeEnum.SHARE_MERCHANT_ID_ERROR.getMsg());
        }

        // 3.需要分账信息
        List<MulShareInfo> needMulShareInfoList = Lists.newArrayList();
        for (int i = 0; i < mulShareInfoList.size(); i++) {
            MulShareInfo mulShareInfoForm = mulShareInfoList.get(i);
            if (mulShareInfoForm.getShareAmount() <= 0) {
                continue;
            }

            // 分账商户号
            String shareMerchantId = merchantBizIdConfig.get(mulShareInfoForm.getShareCode());
            mulShareInfoList.get(i).setMerchantId(shareMerchantId);

            // 需要分账
            needMulShareInfoList.add(mulShareInfoList.get(i));
        }
        transShareLogBo.setMulShareInfoList(needMulShareInfoList);

        if (CollectionUtils.isEmpty(needMulShareInfoList)) {
            return 0;
        }

        // 落trans_share_log
        return mulEntityDataShardingTableService.batchInsert(transShareLogBo.getEntityTypeEnum(), transShareLogBo);

    }

    private List<TransShareLog> buildTransShareLog(TransShareLogBo transShareLogBo) {
        return transShareLogBo.getMulShareInfoList().stream()
                .map(mulShareInfo -> {
                    TransShareLog transShareLog = modelMapper.map(transShareLogBo, TransShareLog.class);
                    if (transShareLogBo.getRealChannel() != null) {
                        transShareLog.setRealChannel(transShareLogBo.getRealChannel().name());
                    }
                    transShareLog.setShareAmount(mulShareInfo.getShareAmount());
                    transShareLog.setShareMemberId(mulShareInfo.getMerchantId());

                    return transShareLog;
                })
                .collect(Collectors.toList());
    }

    @Override
    public void updateShareLogStatusByTransSerial(TransResultStatus transResultStatus, String transSerial) {
        transShareLogRepository.updateShareLogStatusByTransSerial(transResultStatus, transSerial);
    }

    @Override
    public int updateTransSerialMerchSerial(TransShareLogInfo transShareLogInfo, String transSerial, String merchSerial) {
        return transShareLogRepository.updateTransSerialMerchSerial(transShareLogInfo, transSerial, merchSerial);
    }

    @Override
    public int batchInsert(TransShareLogBo transShareLogBo) {
        List<MulShareInfo> mulShareInfoList = transShareLogBo.getMulShareInfoList();
        if (CollectionUtil.isEmpty(mulShareInfoList)) {
            // 不需要分账
            return 0;
        }

        // TransShareLogBo to List<TransShareInof>
        List<TransShareLog> transShareLogList = buildTransShareLog(transShareLogBo);

        // 落trans_share_log
        return transShareLogRepository.batchInsert(transShareLogList);
    }

    private TransShareLogInfo mapTransShareLog2TransShareLogInfo(TransShareLog transShareLog) {

        TransShareLogInfo transShareLogInfo = modelMapper.map(transShareLog, TransShareLogInfo.class);
        if (!StringUtils.isBlank(transShareLog.getThirdPartyResult())) {
            TransShareLogInfo.ThirdPartyResult thirdPartyResult = JSONObject.parseObject(transShareLog.getThirdPartyResult(), TransShareLogInfo.ThirdPartyResult.class);
            transShareLogInfo.setThirdPartyResultJson(thirdPartyResult);
        }
        return transShareLogInfo;
    }
}
