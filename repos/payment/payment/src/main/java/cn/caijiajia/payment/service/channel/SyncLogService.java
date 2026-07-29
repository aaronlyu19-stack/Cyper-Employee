package cn.caijiajia.payment.service.channel;

import cn.caijiajia.payment.common.configuration.entity.MerchTransSerialMapBo;
import cn.caijiajia.payment.common.configuration.entity.SearchLogReturnMsgKeyword;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.TransLogSpecialStatus;
import cn.caijiajia.payment.common.constant.TransResultExtendKeys;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.payment.common.req.SearchLogForm;
import cn.caijiajia.payment.common.resp.BpmInfoResp;
import cn.caijiajia.payment.common.resp.MerchInfoResp;
import cn.caijiajia.payment.common.resp.TransLogResp;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.bo.common.card.CardBinBo;
import cn.caijiajia.payment.domain.bo.common.proxy.DynamicViewTrackingCommonInput;
import cn.caijiajia.payment.domain.dto.BpmTransDo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.domain.dto.TransShareLogInfo;
import cn.caijiajia.payment.domain.dto.manage.MerchantIdInfo;
import cn.caijiajia.payment.global.TransOperateConstants;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.dto.TradeOperateLog;
import cn.caijiajia.payment.repository.dto.TradeOperateLogExample;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.dto.TransLogExample;
import cn.caijiajia.payment.repository.manager.master.BpmRepository;
import cn.caijiajia.payment.repository.manager.master.IMerchantIdRepository;
import cn.caijiajia.payment.repository.master.TradeOperateLogMapper;
import cn.caijiajia.payment.repository.master.TransLogMapper;
import cn.caijiajia.payment.service.common.ITransShareLogService;
import cn.caijiajia.payment.service.common.PaymentTransService;
import cn.caijiajia.payment.service.common.paychannel.AppPayService;
import cn.caijiajia.payment.service.common.proxy.DynamicViewTrackingProxy;
import cn.caijiajia.payment.service.configuration.Configs;
import cn.caijiajia.payment.service.function.PaymentFunctions;
import cn.caijiajia.payment.service.merchpay.collaborativeentity.MulEntityDataShardingTableService;
import cn.caijiajia.payment.util.PayUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Enums;
import com.google.common.base.Optional;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.Args;
import org.joda.time.DateTime;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Created by roderickWang on 1/19/16.
 */
@Service
@Slf4j
public class SyncLogService {

    @Autowired
    private TransLogMapper transLogMapper;

    @Autowired
    private Configs configs;

    @Autowired
    private TradeOperateLogMapper tradeOperateLogMapper;

    @Autowired
    private AppPayService appPayService;

    @Autowired
    private PaymentFunctions functions;

    @Autowired
    private PaymentTransService paymentTransService;

    @Autowired
    private ITransShareLogService transShareLogService;

    @Autowired
    private IMerchantIdRepository merchantIdRepository;

    @Autowired
    private PaymentConfigSmartFunctions paymentConfigSmartFunctions;

    @Autowired
    private BpmRepository bpmRepository;

    @Autowired
    private DynamicViewTrackingProxy dynamicViewTrackingProxy;

    @Autowired
    private MulEntityDataShardingTableService merchPayMulEntityDataShardingTableService;

    /**
     * 该接口订单表逻辑目前用于同步 USER_PAY、及MERCH_PAY 类型交易
     *
     * @param form
     * @return
     */
    public Map<String, Object> searchLog(SearchLogForm form) {
        Args.notBlank(form.getBizSerial(), "bizSerial");
        Map<String, Object> rtnMap = new HashMap<>();

        PaymentTrans dbPaymentTrans;
        if (!Objects.isNull(form.getTransType())) {
            dbPaymentTrans = paymentTransService.queryPaymentTransByBizSerial(form.getBizSerial(), form.getTransType());
        } else {
            // todo-gzz: searchLog 接口目前只支持查询 trans_type 是 USER_PAY 及 MERCH_PAY 类型交易
            dbPaymentTrans = paymentTransService.queryUserMerchPaymentTransByBizSerial(form.getBizSerial());
        }

        paymentTransService.freshPaymentTransHbCode(dbPaymentTrans);
        if (dbPaymentTrans != null) {
            TransLogExample example = new TransLogExample();
            example.setOrderByClause("id desc");
            example.createCriteria()
                    .andOrderNoEqualTo(dbPaymentTrans.getOrderNo());
            List<TransLog> transLogs = transLogMapper.selectByExample(example);

            if (!PayUtils.isFinalStatus(TransResultStatus.valueOf(dbPaymentTrans.getResult()))) {
                rtnMap.put("result", TransResultStatus.UNKNOWN.toString());
            } else {
                rtnMap.put("result", dbPaymentTrans.getResult());
                // 终态时 查询最后一个渠道交易信息
                JSONObject extend = new JSONObject();
                if (!CollectionUtils.isEmpty(transLogs)) {
                    TransLog transLogDb = transLogs.get(0);

                    CardBinBo cardBinBo = parseTransLogBankInfo(transLogDb);
                    if (!Objects.isNull(cardBinBo)) {
                        rtnMap.put("bankName", cardBinBo.getBankName());
                    }

                    extend.put(TransResultExtendKeys.TRANS_CHANNEL_APPLY_TIME, transLogDb.getCreatedAt());
                    extend.put(TransResultExtendKeys.TRANS_CHANNEL_FINAL_TIME, transLogDb.getFinishAt());

                    if (paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.SEARCH_LOG_ADD_SHARE_MERCH_INFO)) {
                        // 分账商户号信息
                        List<TransShareLogInfo> transShareLogInfoDbList = transShareLogService.listByTransLogTransSerial(transLogDb.getTransSerial());
                        if (CollectionUtils.isNotEmpty(transShareLogInfoDbList)) {
                            String thirdPartyChannel = transLogDb.getThirdPartyChannel();
                            MerchInfoResp merchInfoResp = buildMerchInfo(thirdPartyChannel, dbPaymentTrans.getThirdPartyMerchId(), transShareLogInfoDbList, null);
                            rtnMap.put("merchInfoResp", merchInfoResp);
                        }
                    }
                } else {
                    extend.put(TransResultExtendKeys.TRANS_CHANNEL_APPLY_TIME, dbPaymentTrans.getCreatedAt());
                    extend.put(TransResultExtendKeys.TRANS_CHANNEL_FINAL_TIME, dbPaymentTrans.getFinishAt());
                }

                PaymentTransInfo.Extend paymentTransExtend = getPaymentTransExtend(dbPaymentTrans);
                if (!Objects.isNull(paymentTransExtend)
                        && !Objects.isNull(paymentTransExtend.getExtendJson())) {
                    JSONObject extendJson = paymentTransExtend.getExtendJson();
                    extendJson.keySet().forEach(key -> extend.putIfAbsent(key, extendJson.get(key)));
                }
                rtnMap.put("extend", extend);

                if (!Objects.isNull(paymentTransExtend)
                        && !StringUtils.isBlank(paymentTransExtend.getLoanLifeToken())) {
                    // 动态视图
                    DynamicViewTrackingCommonInput dynamicViewTrackingCommonInput = DynamicViewTrackingCommonInput.builder()
                            .uid(dbPaymentTrans.getUid())
                            .tranceId(paymentTransExtend.getLoanLifeToken())
                            .build();
                    dynamicViewTrackingProxy.searchLog(dynamicViewTrackingCommonInput);
                }
                rtnMap.put("thirdPartyChannel", dbPaymentTrans.getThirdPartyChannel());
                // todo-gzz: 确认上游拿这个字段干啥
                rtnMap.put("merchTransSerial", getMerchTransSerialByTransLog(dbPaymentTrans.getThirdPartyChannel(), dbPaymentTrans));
            }
            if (!StringUtils.isBlank(dbPaymentTrans.getThirdPartyCode())) {
                try {
                    Integer codeInt = Integer.valueOf(dbPaymentTrans.getThirdPartyCode());
                    rtnMap.put("code", codeInt);
                } catch (Exception e) {
                    log.warn("SyncLogService searchLog dbCode={} convert error", dbPaymentTrans.getThirdPartyCode(), e);
                }
                rtnMap.put("payChannelRespCode", dbPaymentTrans.getThirdPartyCode());
            }
            //使用原始的message
            rtnMap.put("message", dbPaymentTrans.getThirdPartyMessage());
            rtnMap.put("merchSerial", dbPaymentTrans.getThirdPartyMerchSerial());
            rtnMap.put("merchId", dbPaymentTrans.getThirdPartyMerchId());
            rtnMap.put("thirdPartySerial", dbPaymentTrans.getThirdPartySerial());
            rtnMap.put("transSerial", dbPaymentTrans.getOrderNo());
            rtnMap.put("appPayInfo", appPayService.getAppPayInfo(dbPaymentTrans));
            rtnMap.put("amount", dbPaymentTrans.getAmount());
            rtnMap.put("hbCode",dbPaymentTrans.getHbCode());
            rtnMap.put("name",dbPaymentTrans.getName());
            rtnMap.put("cardNo",dbPaymentTrans.getCardNo());

            List<String> channels = Lists.newArrayList();
            if (!CollectionUtils.isEmpty(transLogs)) {
                channels = transLogs.stream()
                        .map(TransLog::getThirdPartyChannel)
                        .filter(channel -> !StringUtils.isBlank(channel) && !"null".equals(channel))
                        .collect(Collectors.toList());
            }
            rtnMap.put("channels", channels);

            // 审批流信息
            if (TransType.MERCH_PAY.name().equals(dbPaymentTrans.getTransType())
                    && !paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.MERCH_PAY_NO_RETURN_BPM_INFO, dbPaymentTrans.getBizCode())) {
                BpmTransDo bpmTransDo = bpmRepository.getBizDimensionBizSerial(TransType.MERCH_PAY.name(), dbPaymentTrans.getBizSerial());
                if (!Objects.isNull(bpmTransDo)) {
                    BpmInfoResp bpmInfoResp = new BpmInfoResp();
                    BeanUtils.copyProperties(bpmTransDo, bpmInfoResp);
                    rtnMap.put("bpmInfoResp", bpmInfoResp);
                }
            }
            refreshRtnMapFailedMsgEnum(rtnMap);
        } else {
            // 交易不存在处理逻辑
            if (notFound(form)) {
                rtnMap.put("result", TransResultStatus.UNKNOWN.toString());
                rtnMap.put("code", ErrorResponseConstants.PAYMENT_NOT_FOUND_CODE);
                rtnMap.put("hbCode", ErrorResponseConstants.NO_TRANS_RECORD_CODE);
                rtnMap.put("message", ErrorResponseConstants.PAYMENT_NOT_FOUND_MESSAGE);
                rtnMap.put("transSerial", "");
            } else {
                rtnMap.put("result", TransResultStatus.FAILED.toString());
                rtnMap.put("code", ErrorResponseConstants.NO_TRANS_RECORD_CODE);
                rtnMap.put("hbCode", ErrorResponseConstants.NO_TRANS_RECORD_CODE);
                rtnMap.put("message", ErrorResponseConstants.NO_TRANS_RECORD_MSG);
                rtnMap.put("transSerial", "");
            }
        }
        rtnMap.put("bizSerial", form.getBizSerial());
        return rtnMap;
    }

    /**
     * 接口目前只支持查询 trans_type 是 USER_PAY 及 MERCH_PAY 类型交易
     *
     * @param form 查询表单
     * @return 交易结果
     */
    public TransLogResp searchLogV2(SearchLogForm form) {
        Args.notBlank(form.getBizSerial(), "bizSerial");

        EntityTypeEnum entityTypeEnum = form.getEntityTypeEnum();
        PaymentTransInfo dbPaymentTrans;
        if (!Objects.isNull(form.getTransType())) {
            if (TransType.MERCH_PAY.equals(form.getTransType())
                    && merchPayMulEntityDataShardingTableService.useXdDataTableQueryGray(form.getEntityTypeEnum())) {
                // 小贷交易
                TransLogResp transResultByXdTable = merchPayMulEntityDataShardingTableService.getTransResultByXdTable(form.getBizSerial(), form.getTransType());
                if (transResultByXdTable != null) {
                    return transResultByXdTable;
                }
            }

            dbPaymentTrans = merchPayMulEntityDataShardingTableService.getByBizSerialTransType(entityTypeEnum, form.getBizSerial(), form.getTransType());
        } else {
            dbPaymentTrans = merchPayMulEntityDataShardingTableService.queryUserMerchPaymentTransByBizSerial(entityTypeEnum, form.getBizSerial());
        }
        paymentTransService.freshPaymentTransHbCode(entityTypeEnum, dbPaymentTrans);

        TransLogResp transLogResp = new TransLogResp();
        if (dbPaymentTrans != null) {

            if (!StringUtils.isBlank(form.getLifeToken())) {
                DynamicViewTrackingCommonInput dynamicViewTrackingCommonInput = DynamicViewTrackingCommonInput.builder()
                        .uid(dbPaymentTrans.getUid())
                        .tranceId(form.getLifeToken())
                        .build();
                dynamicViewTrackingProxy.searchLog(dynamicViewTrackingCommonInput);
            }

            List<TransLogInfo> transLogInfos = merchPayMulEntityDataShardingTableService.listBizSerialTransTypeDesc(entityTypeEnum, dbPaymentTrans.getBizSerial(), EnumUtils.getEnumIgnoreCase(TransType.class, dbPaymentTrans.getTransType()));

            if (!PayUtils.isFinalStatus(TransResultStatus.valueOf(dbPaymentTrans.getResult()))) {
                transLogResp.setResult(TransResultStatus.UNKNOWN.name());
            } else {
                transLogResp.setResult(dbPaymentTrans.getResult());
                // 终态时 查询最后一个渠道交易信息
                JSONObject extend = new JSONObject();
                if (!CollectionUtils.isEmpty(transLogInfos)) {
                    TransLogInfo transLogDb = transLogInfos.get(0);
                    extend.put(TransResultExtendKeys.TRANS_CHANNEL_APPLY_TIME, transLogDb.getCreatedAt());
                    extend.put(TransResultExtendKeys.TRANS_CHANNEL_FINAL_TIME, transLogDb.getFinishAt());

                    CardBinBo cardBinBo = parseTransLogBankInfo(transLogDb);
                    if (!Objects.isNull(cardBinBo)) {
                        transLogResp.setBankName(cardBinBo.getBankName());
                    }

                    // 分账商户号信息
                    List<TransShareLogInfo> transShareLogInfoDbList = merchPayMulEntityDataShardingTableService.listByTransLogTransSerial(entityTypeEnum, transLogDb.getTransSerial());
                    if (CollectionUtils.isNotEmpty(transShareLogInfoDbList)) {
                        String thirdPartyChannel = transLogDb.getThirdPartyChannel();
                        MerchInfoResp merchInfoResp = buildMerchInfo(thirdPartyChannel, dbPaymentTrans.getThirdPartyMerchId(), transShareLogInfoDbList, transLogDb.getExtend());
                        transLogResp.setMerchInfoResp(merchInfoResp);
                    }

                } else {
                    extend.put(TransResultExtendKeys.TRANS_CHANNEL_APPLY_TIME, dbPaymentTrans.getCreatedAt());
                    extend.put(TransResultExtendKeys.TRANS_CHANNEL_FINAL_TIME, dbPaymentTrans.getFinishAt());
                }

                PaymentTransInfo.Extend paymentTransExtend = getPaymentTransExtend(dbPaymentTrans);
                if (!Objects.isNull(paymentTransExtend)
                        && !Objects.isNull(paymentTransExtend.getExtendJson())) {
                    JSONObject extendJson = paymentTransExtend.getExtendJson();
                    extendJson.keySet().forEach(key -> extend.putIfAbsent(key, extendJson.get(key)));
                }
                transLogResp.setExtend(extend);

                transLogResp.setThirdPartyChannel(dbPaymentTrans.getThirdPartyChannel());
                // todo-gzz: 确认上游拿这个字段干啥
                transLogResp.setMerchTransSerial(getMerchTransSerialByTransLog(dbPaymentTrans.getThirdPartyChannel(), dbPaymentTrans));
            }
            if (!StringUtils.isBlank(dbPaymentTrans.getThirdPartyCode())) {
                try {
                    Integer codeInt = Integer.valueOf(dbPaymentTrans.getThirdPartyCode());
                    transLogResp.setCode(codeInt);
                } catch (Exception e) {
                    log.warn("SyncLogService searchLog dbCode={} convert error", dbPaymentTrans.getThirdPartyCode(), e);
                }
                transLogResp.setPayChannelRespCode(dbPaymentTrans.getThirdPartyCode());
            }
            //使用原始的message
            transLogResp.setMessage(dbPaymentTrans.getThirdPartyMessage());
            transLogResp.setMerchSerial(dbPaymentTrans.getThirdPartyMerchSerial());
            transLogResp.setMerchId(dbPaymentTrans.getThirdPartyMerchId());
            transLogResp.setThirdPartySerial(dbPaymentTrans.getThirdPartySerial());
            transLogResp.setTransSerial(dbPaymentTrans.getOrderNo());
            transLogResp.setAppPayInfo(appPayService.getAppPayInfo(dbPaymentTrans));
            transLogResp.setAmount(dbPaymentTrans.getAmount());
            transLogResp.setHbCode(dbPaymentTrans.getHbCode());
            transLogResp.setName(dbPaymentTrans.getName());
            transLogResp.setCardNo(dbPaymentTrans.getCardNo());

            List<String> channels = Lists.newArrayList();
            if (!CollectionUtils.isEmpty(transLogInfos)) {
                channels = transLogInfos.stream()
                        .map(TransLogInfo::getThirdPartyChannel)
                        .filter(channel -> !StringUtils.isBlank(channel) && !"null".equals(channel))
                        .collect(Collectors.toList());
            }
            transLogResp.setChannels(channels);

            refreshRtnMapFailedMsgEnum(transLogResp);

            // 审批流信息
            if (TransType.MERCH_PAY.name().equals(dbPaymentTrans.getTransType())
                    && !paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.MERCH_PAY_NO_RETURN_BPM_INFO, dbPaymentTrans.getBizCode())) {
                BpmTransDo bpmTransDo = bpmRepository.getBizDimensionBizSerial(TransType.MERCH_PAY.name(), dbPaymentTrans.getBizSerial());
                if (!Objects.isNull(bpmTransDo)) {
                    BpmInfoResp bpmInfoResp = new BpmInfoResp();
                    BeanUtils.copyProperties(bpmTransDo, bpmInfoResp);
                    transLogResp.setBpmInfoResp(bpmInfoResp);
                }
            }
        } else {
            // 交易不存在处理逻辑
            if (notFound(form)) {
                transLogResp.setResult(TransResultStatus.UNKNOWN.toString());
                transLogResp.setCode(ErrorResponseConstants.PAYMENT_NOT_FOUND_CODE);
                transLogResp.setHbCode(ErrorResponseConstants.NO_TRANS_RECORD_CODE);
                transLogResp.setMessage(ErrorResponseConstants.PAYMENT_NOT_FOUND_MESSAGE);
            } else {
                transLogResp.setResult(TransResultStatus.FAILED.toString());
                transLogResp.setCode(ErrorResponseConstants.NO_TRANS_RECORD_CODE);
                transLogResp.setHbCode(ErrorResponseConstants.NO_TRANS_RECORD_CODE);
                transLogResp.setMessage(ErrorResponseConstants.NO_TRANS_RECORD_MSG);
            }
        }
        transLogResp.setBizSerial(form.getBizSerial());
        return transLogResp;
    }

    private void refreshRtnMapFailedMsgEnum(TransLogResp transLogResp) {
        SearchLogReturnMsgKeyword keyword = configs.getSearchLogReturnMsgKeyword();
        if (keyword == null) {
            return;
        }

        String message = transLogResp.getMessage();
        if (StringUtils.isBlank(message)) {
            return;
        }
        String result = transLogResp.getResult();
        TransResultStatus status = Enums.getIfPresent(TransResultStatus.class, result).or(TransResultStatus.UNKNOWN);
        if (status != TransResultStatus.FAILED) {
            return;
        }
        if (keyword.fetchFailedStatusList().stream().anyMatch(item -> StringUtils.contains(message, item))) {
            return;
        }
        if (keyword.fetchInsufficientAmountList().stream().anyMatch(item -> StringUtils.contains(message, item))) {
            transLogResp.setSpecialStatus(TransLogSpecialStatus.INSUFFICIENT_AMOUNT.name());
            return;
        }
    }

    private void refreshRtnMapFailedMsgEnum(Map<String, Object> rtnMap) {
        SearchLogReturnMsgKeyword keyword = configs.getSearchLogReturnMsgKeyword();
        if (keyword == null) {
            return;
        }
        String message = (String) rtnMap.get("message");
        if (StringUtils.isBlank(message)) {
            return;
        }
        String result = rtnMap.getOrDefault("result", TransResultStatus.UNKNOWN).toString();
        TransResultStatus status = Enums.getIfPresent(TransResultStatus.class, result).or(TransResultStatus.UNKNOWN);
        if (status != TransResultStatus.FAILED) {
            return;
        }
        if (keyword.fetchFailedStatusList().stream().anyMatch(item -> StringUtils.contains(message, item))) {
            return;
        }
        if (keyword.fetchInsufficientAmountList().stream().anyMatch(item -> StringUtils.contains(message, item))) {
            rtnMap.put("specialStatus", TransLogSpecialStatus.INSUFFICIENT_AMOUNT);
            return;
        }
    }

    private String getMerchTransSerialByTransLog(String thirdPartyChannel, PaymentTrans paymentTrans) {
        if (StringUtils.isBlank(thirdPartyChannel)) {
            thirdPartyChannel = paymentTrans.getThirdPartyChannel();
        }
        ThirdPartyChannel channel = functions.parseThirdPartyChannel(thirdPartyChannel);
        MerchTransSerialMapBo transSerialMapBo = configs.getMerchTransSerialMapBoV2();
        if (transSerialMapBo == null) {
            return null;
        }

        if (transSerialMapBo.transSerialContain(channel)) {
            return String.valueOf(paymentTrans.getOrderNo());
        }
        if (transSerialMapBo.bizSerialContain(channel)) {
            return paymentTrans.getBizSerial();
        }
        return paymentTrans.getThirdPartyMerchSerial();
    }

    /**
     * 获取和外部交互流水号
     * @param thirdPartyChannel 支付渠道
     * @param paymentTrans。    代扣交易信息
     * @return                  流水号
     */
    private String getMerchTransSerialByTransLog(String thirdPartyChannel, PaymentTransInfo paymentTrans) {
        if (StringUtils.isBlank(thirdPartyChannel)) {
            thirdPartyChannel = paymentTrans.getThirdPartyChannel();
        }
        ThirdPartyChannel channel = functions.parseThirdPartyChannel(thirdPartyChannel);
        MerchTransSerialMapBo transSerialMapBo = configs.getMerchTransSerialMapBoV2();
        if (transSerialMapBo == null) {
            return null;
        }

        if (transSerialMapBo.transSerialContain(channel)) {
            return String.valueOf(paymentTrans.getOrderNo());
        }
        if (transSerialMapBo.bizSerialContain(channel)) {
            return paymentTrans.getBizSerial();
        }
        return paymentTrans.getThirdPartyMerchSerial();
    }

    private boolean notFound(SearchLogForm form) {
        if (configs.getNotFountTime() != null) {
            //查询是否记录过，未记录记录
            TradeOperateLogExample example = new TradeOperateLogExample();
            example.createCriteria().andTransLogIdEqualTo(form.getBizSerial());
            List<TradeOperateLog> list = tradeOperateLogMapper.selectByExample(example);
            if (list == null || list.size() == 0) {
                //新增一条数据
                TradeOperateLog tradeOperateLog = new TradeOperateLog();
                tradeOperateLog.setMessage(ErrorResponseConstants.PAYMENT_NOT_FOUND_MESSAGE);
                tradeOperateLog.setCreatedAt(new Date());
                tradeOperateLog.setOperateStatus(TransOperateConstants.INIT);
                tradeOperateLog.setOperateType(TransOperateConstants.NOT_FOUND);
                tradeOperateLog.setTransLogId(form.getBizSerial());
                TransType transType = form.getTransType();
                if (transType != null) {
                    tradeOperateLog.setTradeType(transType.name());
                }
                String uid = form.getUid();
                if (StringUtils.isNotBlank(uid)) {
                    tradeOperateLog.setUid(uid);
                }
                tradeOperateLogMapper.insert(tradeOperateLog);
                return true;
            } else {
                //与第一次比较时间，超过时间返回failed，时间内返回unknown
                Integer notFoundTime = configs.getNotFountTime();
                DateTime createdTime = new DateTime(list.get(0).getCreatedAt());
                DateTime now = new DateTime();
                return createdTime.plusMinutes(notFoundTime).isAfter(now);
            }
        }
        return false;
    }

    /**
     * 商户号快照信息
     *
     * @param thirdPartyChannelStr 支付渠道
     * @param merchId              主商户号
     * @param shareLogInfoList     分账信息列表
     * @return 分账商户信息
     */
    private MerchInfoResp buildMerchInfo(String thirdPartyChannelStr, String merchId, List<TransShareLogInfo> shareLogInfoList, JSONObject transLogExtend) {
        if (StringUtils.isBlank(thirdPartyChannelStr)) {
            return null;
        }
        if (StringUtils.isBlank(merchId)) {
            return null;
        }
        Optional<ThirdPartyChannel> thirdPartyChannelOptional = Enums.getIfPresent(ThirdPartyChannel.class, thirdPartyChannelStr);
        if (!thirdPartyChannelOptional.isPresent()) {
            return null;
        }

        // 分账信息
        Map<String, TransShareLogInfo> shareMemberMap = shareLogInfoList.stream()
                .collect(Collectors.toMap(TransShareLogInfo::getShareMemberId, Function.identity()));
        List<String> merchIdList = Lists.newArrayList(merchId);
        merchIdList.addAll(shareMemberMap.keySet());

        List<MerchantIdInfo> merchantIdInfoDbList = merchantIdRepository.listSimpleChannelMerchId(merchIdList);
        if (CollectionUtils.isEmpty(merchantIdInfoDbList)) {
            return null;
        }

        // 主商户号信息
        List<MerchInfoResp> merchInfoRespList = merchantIdInfoDbList.stream()
                .filter(merchantIdInfo -> merchId.equals(merchantIdInfo.getMerchantId()))
                .map(merchantIdInfo -> {
                    MerchInfoResp merchInfoResp = new MerchInfoResp();
                    merchInfoResp.setMerchantSubject(merchantIdInfo.getMerchantSubject());
                    return merchInfoResp;
                })
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(merchInfoRespList)) {
            return null;
        }
        MerchInfoResp merchInfoResp = merchInfoRespList.get(0);

        // 分账快照信息
        Map<String, MulShareInfo> mulShareInfoMap = getMulShareInfo(transLogExtend);
        // 分账商户信息
        List<MerchInfoResp.ShareMerchShare> shareMerchShareList = merchantIdInfoDbList.stream()
                .filter(merchantIdInfo -> !merchId.equals(merchantIdInfo.getMerchantId())
                        && shareMemberMap.containsKey(merchantIdInfo.getMerchantId()))
                .map(shareMerchantIdInfo -> {
                    MerchInfoResp.ShareMerchShare shareMerchShare = new MerchInfoResp.ShareMerchShare();
                    shareMerchShare.setMerchId(shareMerchantIdInfo.getMerchantId());
                    shareMerchShare.setMerchantSubject(shareMerchantIdInfo.getMerchantSubject());
                    shareMerchShare.setAmount(shareMemberMap.get(shareMerchantIdInfo.getMerchantId()).getShareAmount().longValue());

                    if (MapUtils.isNotEmpty(mulShareInfoMap)
                            && mulShareInfoMap.containsKey(shareMerchantIdInfo.getMerchantId())) {
                        MulShareInfo mulShareInfo = mulShareInfoMap.get(shareMerchantIdInfo.getMerchantId());
                        shareMerchShare.setShareCode(mulShareInfo.getShareCode());
                    }
                    return shareMerchShare;
                })
                .collect(Collectors.toList());
        merchInfoResp.setShareMerchShareList(shareMerchShareList);

        return merchInfoResp;
    }

    /**
     * 分账快照信息
     *
     * @param transLogExtendJson 代扣交易扩展信息
     * @return 分账快照信息
     */
    private Map<String, MulShareInfo> getMulShareInfo(JSONObject transLogExtendJson) {
        if (transLogExtendJson == null) {
            return Collections.emptyMap();
        }

        try {
            if (!transLogExtendJson.containsKey(TransLogInfo.EXTEND_KEY_PAY_CHANNEL_MUL_SHARE_INFO_LIST)) {
                return Collections.emptyMap();
            }

            String payChannelMulShareInfoListStr = transLogExtendJson.getString(TransLogInfo.EXTEND_KEY_PAY_CHANNEL_MUL_SHARE_INFO_LIST);
            List<MulShareInfo> mulShareInfos = JSON.parseArray(payChannelMulShareInfoListStr, MulShareInfo.class);
            if (CollectionUtils.isEmpty(mulShareInfos)) {
                return Collections.emptyMap();
            }

            return mulShareInfos.stream()
                    .collect(Collectors.toMap(MulShareInfo::getMerchantId, Function.identity()));
        } catch (Exception e) {
            log.info("getMulShareInfo error", e);
        }

        return Collections.emptyMap();
    }

    private PaymentTransInfo.Extend getPaymentTransExtend(PaymentTrans paymentTransDB) {
        String extend = paymentTransDB.getExtend();
        if (StringUtils.isBlank(extend)) {
            return null;
        }

        try {
            PaymentTransInfo.Extend paymentTransInfoExtend = JSON.parseObject(extend, PaymentTransInfo.Extend.class);
            return paymentTransInfoExtend;
        } catch (Exception e) {
            log.info("SearchLog getPaymentTransExtend error", e);
        }
        return null;
    }

    private PaymentTransInfo.Extend getPaymentTransExtend(PaymentTransInfo paymentTransDB) {
        return paymentTransDB.fetchExtend();
    }

    private CardBinBo parseTransLogBankInfo(TransLog transLogDb) {

        CardBinBo cardBinBo = null;
        if (Objects.isNull(transLogDb)
                || StringUtils.isBlank(transLogDb.getBankInfo())) {
            return cardBinBo;
        }

        String bankInfoStr = transLogDb.getBankInfo();
        try {
            cardBinBo = JSONObject.parseObject(bankInfoStr, CardBinBo.class);
        } catch (Exception e) {
            log.info("parseTransLogBankInfo parse bankInfo error bankInfoStr={}", bankInfoStr, e);
        }
        return cardBinBo;
    }

    /**
     * 构建扣款卡信息
     * @param transLogDb 扣款交易信息
     * @return 扣款卡信息
     */
    private CardBinBo parseTransLogBankInfo(TransLogInfo transLogDb) {

        if (Objects.isNull(transLogDb)
                || StringUtils.isBlank(transLogDb.getBankInfo())) {
            return null;
        }

        CardBinBo cardBinBo = null;
        String bankInfoStr = transLogDb.getBankInfo();
        try {
            cardBinBo = JSONObject.parseObject(bankInfoStr, CardBinBo.class);
        } catch (Exception e) {
            log.info("parseTransLogBankInfoV2 parse bankInfo error bankInfoStr={}", bankInfoStr, e);
        }
        return cardBinBo;
    }
}
