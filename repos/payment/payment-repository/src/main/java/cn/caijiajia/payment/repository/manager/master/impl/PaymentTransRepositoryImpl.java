package cn.caijiajia.payment.repository.manager.master.impl;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.CreditCardPayChannel;
import cn.caijiajia.payment.common.constant.LimitSearchTransTypeApi;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.AsyncFlag;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.ValidationChannel;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.dto.PaymentTransDo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.dto.PaymentContractInfo;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.dto.PaymentTransExample;
import cn.caijiajia.payment.repository.dto.converter.PaymentContractInfoConverter;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.repository.manager.master.signcontract.ISignContractRepository;
import cn.caijiajia.payment.repository.master.PaymentContractInfoMapper;
import cn.caijiajia.payment.repository.master.PaymentTransMapper;
import cn.caijiajia.payment.repository.slaver.PaymentTransSlaveMapper;
import cn.caijiajia.payment.util.DateUtil;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Enums;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.http.util.Args;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants.PAYMENT_MERCH_SERIAL_MAPPING_MUL_PAYMENT_TRANS_ERROR_CODE;
import static cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants.PAYMENT_MERCH_SERIAL_MAPPING_MUL_PAYMENT_TRANS_ERROR_MSG;

/**
 * @author liMingLiang
 * @date 2019-03-27
 */
@Slf4j
@Service
public class PaymentTransRepositoryImpl implements IPaymentTransRepository {

    @Autowired
    private PaymentTransMapper paymentTransMapper;

    @Autowired
    private PaymentTransSlaveMapper paymentTransSlaveMapper;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Autowired
    private PaymentConfigSmartFunctions configSmartFunctions;

    @Autowired
    private ISignContractRepository signContractRepository;

    @Autowired
    private PaymentContractInfoMapper paymentContractInfoMapper;

    @Autowired
    private PaymentConfigSmartFunctions paymentConfigSmartFunctions;

    @Autowired
    private ThreadPoolTaskExecutor emptyReadExecutor;

    @Autowired
    private PaymentContractInfoConverter paymentContractInfoConverter;


    private static final String CHANNEL_FLAG_FORMAT = "%s_%s";

    private static final String CONTRACT_CHANNEL_FLAG = "1";

    private static final String CREATED_AT_DESC_LIMIT = "created_at desc limit %s";
    private static final String CREATED_AT_ASC_LIMIT = "created_at asc limit %s";
    private static final String ID_ASC_LIMIT = "id asc limit %s";
    private static final String ID_DESC_LIMIT = "id desc limit %s";
    private static final String ID_ASC = "id asc";
    private static final String SERIAL_REFUND_PRE = "RE_";

    @Override
    public Long insert(PaymentTransInfo paymentTransInfo) {
        Args.notNull(paymentTransInfo, "paymentTransInfo");
        Args.notNull(paymentTransInfo.getResult(), "paymentTransInfo.result");

        try {
            PaymentTrans paymentTrans = modelMapper.map(paymentTransInfo, PaymentTrans.class);

            // 交易操作类型
            paymentTrans.setAsync(paymentTransInfo.getAsyncFlag().getCode());
            paymentTrans.setExtend(JSONObject.toJSONString(paymentTransInfo.fetchExtend()));

            paymentTransMapper.insertSelective(paymentTrans);
            return paymentTrans.getId();
        } catch (DuplicateKeyException e) {
            throw ExceptionUtils.newClientException(ErrorRspCodeEnum.ILLEGAL_DUPLICATE_KEY, "paymentTransInfo:" + paymentTransInfo.getOrderNo() + "," + e.getMessage());
        }
    }

    @Override
    public String insert(PaymentTransInfo paymentTransBo, TransType transType, AsyncFlag asyncFlag) {
        Args.notNull(paymentTransBo, "paymentTransBo");
        Args.notNull(transType, "transType");
        Args.notNull(asyncFlag, "asyncFlag");
        Args.notNull(paymentTransBo.getResult(), "paymentTransBo.result");

        try {
            PaymentTrans paymentTrans = modelMapper.map(paymentTransBo, PaymentTrans.class);

            // 交易业务类型
            paymentTrans.setTransType(transType.toString());
            // 交易操作类型
            paymentTrans.setAsync(asyncFlag.getCode());
            paymentTrans.setExtend(JSONObject.toJSONString(paymentTransBo.fetchExtend()));
            // 保存改造点 3 静默签约
            if(TransType.SIGN_CONTRACT.equals(transType) && TransResultStatus.SUCCESS.name().equals(paymentTransBo.getResult())){
                signContractRepository.insertOrUpdateContract(paymentTransBo,false);
            }
            paymentTransMapper.insertSelective(paymentTrans);
        } catch (DuplicateKeyException e) {
            throw ExceptionUtils.newClientException(ErrorRspCodeEnum.ILLEGAL_DUPLICATE_KEY, "paymentTransBo:" + paymentTransBo.getOrderNo() + "," + e.getMessage());
        }
        return paymentTransBo.getOrderNo();
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager")
    public void batchInsert(List<PaymentTransDo> paymentTransBos) {

        if (CollectionUtils.isEmpty(paymentTransBos)) {
            throw new IllegalArgumentException("PaymentTransBos may not be null");
        }

        List<PaymentTrans> paymentTransList = paymentTransBos.stream()
                .map(paymentTransBo -> {
                    PaymentTrans paymentTrans = modelMapper.map(paymentTransBo, PaymentTrans.class);
                    paymentTrans.setExtend(JSONObject.toJSONString(paymentTransBo.fetchExtend()));

                    paymentTrans.setCreatedAt(new Date());
                    paymentTrans.setUpdatedAt(new Date());
                    paymentTrans.setOutId(0L);
                    return paymentTrans;
                })
                .collect(Collectors.toList());

        paymentTransMapper.batchInsert(paymentTransList);
        // 保存改造点 2 批量保存
        signContractRepository.batchInsert(paymentTransList);
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager")
    public int updateByPrimaryKeySelective(PaymentTransInfo paymentTransBo) {
        Args.notNull(paymentTransBo.getOrderNo(), "orderNo");

        PaymentTrans paymentTrans = modelMapper.map(paymentTransBo, PaymentTrans.class);
        paymentTrans.setExtend(JSONObject.toJSONString(paymentTransBo.fetchExtend()));
        // 保存改造点 1  确认绑卡、网关回调、支付宝签约协议刷新、批量更新场景、主动查询结果、协议签约是否有效刷新
        int update =  paymentTransMapper.updateByPrimaryKeySelective(paymentTrans);
        signContractRepository.insertOrUpdateContract(paymentTransBo, true);
        return update;
    }

    @Override
    public int updatePrimaryKeySelective(PaymentTransInfo paymentTransBo) {
        Args.notNull(paymentTransBo.getOrderNo(), "orderNo");

        PaymentTrans paymentTrans = modelMapper.map(paymentTransBo, PaymentTrans.class);
        if (!Objects.isNull(paymentTransBo.getExtend())) {
            paymentTrans.setExtend(JSONObject.toJSONString(paymentTransBo.fetchExtend()));
        }

        return paymentTransMapper.updateByPrimaryKeySelective(paymentTrans);
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager")
    public int updateByBizSerialTransTypeSelective(String bizSerial, TransType transType, PaymentTransInfo paymentTransBo) {
        Args.notBlank(bizSerial, "bizSerial");
        Args.notNull(transType, "transType");

        PaymentTrans record = modelMapper.map(paymentTransBo, PaymentTrans.class);
        if (paymentTransBo.getExtend() != null) {
            record.setExtend(JSONObject.toJSONString(paymentTransBo.getExtend()));
        }

        PaymentTransExample example = new PaymentTransExample();
        example.createCriteria()
                .andBizSerialEqualTo(bizSerial)
                .andTransTypeEqualTo(transType.name());
        // 保存改造点4 如果是协议签约场景，需要同步更新新表
        int update = paymentTransMapper.updateByExampleSelective(record, example);
        if(TransType.SIGN_CONTRACT.equals(transType)){
            signContractRepository.updateByBizSerial(bizSerial,null);
        }
        return update;
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager")
    public int batchUpdateOrderNoResultSelective(List<String> orderNoList, String result, PaymentTransInfo paymentTransInfo) {
        if (CollectionUtils.isEmpty(orderNoList)
                || StringUtils.isBlank(result)
                || Objects.isNull(paymentTransInfo)) {
            return 0;
        }

        PaymentTrans record = modelMapper.map(paymentTransInfo, PaymentTrans.class);
        if (paymentTransInfo.getExtend() != null) {
            record.setExtend(JSONObject.toJSONString(paymentTransInfo.getExtend()));
        }

        AtomicInteger count = new AtomicInteger(0);
        orderNoList.forEach(orderNo -> {
            PaymentTransExample example = new PaymentTransExample();
            example.createCriteria()
                    .andOrderNoEqualTo(orderNo)
                    .andResultEqualTo(result);
            count.addAndGet(paymentTransMapper.updateByExampleSelective(record, example));
        });

        if (count.get() != orderNoList.size()) {
            throw new CjjServerException(ErrorRspCodeEnum.DATA_BATCH_UPDATE_ERROR.getCode(), ErrorRspCodeEnum.DATA_BATCH_UPDATE_ERROR.getMsg());
        }
        return count.get();
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager")
    public int updateBizSerialTransTypeResultChannelSelective(String bizSerial, TransType transType, TransResultStatus transResultStatus, ThirdPartyChannel thirdPartyChannel, PaymentTransInfo paymentTransBo) {
        Args.notBlank(bizSerial, "bizSerial");
        Args.notNull(transType, "transType");
        Args.notNull(thirdPartyChannel, "thirdPartyChannel");
        Args.notNull(transResultStatus, "transResultStatus");
        PaymentTrans record = modelMapper.map(paymentTransBo, PaymentTrans.class);
        if (paymentTransBo.getExtend() != null) {
            record.setExtend(JSONObject.toJSONString(paymentTransBo.getExtend()));
        }

        PaymentTransExample example = new PaymentTransExample();
        example.createCriteria()
                .andBizSerialEqualTo(bizSerial)
                .andTransTypeEqualTo(transType.name())
                .andThirdPartyChannelEqualTo(thirdPartyChannel.name())
                .andResultEqualTo(transResultStatus.name());
        int update  = paymentTransMapper.updateByExampleSelective(record, example);
        // 保存改造点 6 易宝导卡撞库事件处理
        if(TransType.SIGN_CONTRACT.equals(transType)){
            signContractRepository.updateByBizSerial(bizSerial,thirdPartyChannel.name());
        }
        return  update;
    }

    @Override
    public int updateBizSerialTransTypeResultSelective(String bizSerial, TransType transType, List<TransResultStatus> transResultStatusList, PaymentTransInfo paymentTransBo) {
        Args.notBlank(bizSerial, "bizSerial");
        Args.notNull(transType, "transType");
        Args.notEmpty(transResultStatusList, "transResultStatusList");

        PaymentTrans record = modelMapper.map(paymentTransBo, PaymentTrans.class);
        if (paymentTransBo.getExtend() != null) {
            record.setExtend(JSONObject.toJSONString(paymentTransBo.getExtend()));
        }

        List<String> transResultList = transResultStatusList.stream().map(transResultStatus -> transResultStatus.name()).collect(Collectors.toList());
        PaymentTransExample example = new PaymentTransExample();
        example.createCriteria()
                .andBizSerialEqualTo(bizSerial)
                .andTransTypeEqualTo(transType.name())
                .andResultIn(transResultList);

        return paymentTransMapper.updateByExampleSelective(record, example);
    }

    @Override
    public int updateResultStatusOrderNoTransType(String orderNo, TransType transType, TransResultStatus transResultStatus, PaymentTransInfo paymentTransInfo) {
        Args.notBlank(orderNo, "orderNo");
        Args.notNull(transType, "transType");
        Args.notNull(transResultStatus, "transResultStatus");
        Args.notNull(paymentTransInfo, "paymentTransInfo");

        PaymentTrans record = modelMapper.map(paymentTransInfo, PaymentTrans.class);
        if (paymentTransInfo.getExtend() != null) {
            record.setExtend(JSONObject.toJSONString(paymentTransInfo.getExtend()));
        }

        PaymentTransExample example = new PaymentTransExample();
        example.createCriteria()
                .andOrderNoEqualTo(orderNo)
                .andTransTypeEqualTo(transType.name())
                .andResultEqualTo(transResultStatus.name());

        return paymentTransMapper.updateByExampleSelective(record, example);
    }

    /**
     * 批量更新
     *
     * @param paymentTransInfos 带更新的数据列表
     * @return 更新行数
     */
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager")
    @Override
    public int updatePaymentTransInfoListByOrderNo(List<PaymentTransInfo> paymentTransInfos) {
        if (CollectionUtils.isEmpty(paymentTransInfos)) {
            return 0;
        }

        return paymentTransInfos.stream().mapToInt(this::updateByPrimaryKeySelective).sum();
    }

    @Override
    public Optional<PaymentTransInfo> getByTransSerial(String transSerial, TransType transType) {
        Args.notBlank(transSerial, "transSerial");

        PaymentTransExample example = new PaymentTransExample();
        PaymentTransExample.Criteria criteria = example.createCriteria()
                .andOrderNoEqualTo(transSerial);
        if (transType != null) {
            criteria.andTransTypeEqualTo(transType.toString());
        }
        List<PaymentTrans> paymentTransList = paymentTransMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(paymentTransList)) {
            return Optional.empty();
        }

        PaymentTrans paymentTrans = paymentTransList.get(0);
        return Optional.of(mapToPaymentTransBo(paymentTrans));
    }

    @Override
    public Optional<PaymentTransInfo> getByOrderNo(String orderNo) {
        Args.notBlank(orderNo, "orderNo");

        PaymentTrans paymentTrans = paymentTransMapper.selectByPrimaryKey(orderNo);
        if (paymentTrans == null) {
            return Optional.empty();
        }

        return Optional.of(mapToPaymentTransBo(paymentTrans));
    }

    @Override
    public Optional<PaymentTransInfo> getByThirdPartyMerchSerial(String merchSerial, TransType transType) {
        Args.notBlank(merchSerial, "merchSerial");

        PaymentTransExample example = new PaymentTransExample();
        PaymentTransExample.Criteria criteria = example.createCriteria()
                .andThirdPartyMerchSerialEqualTo(merchSerial);
        if (transType != null) {
            criteria.andTransTypeEqualTo(transType.toString());
        }

        List<PaymentTrans> paymentTransList = paymentTransMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(paymentTransList)) {
            return Optional.empty();
        }

        PaymentTrans paymentTrans = paymentTransList.get(0);
        return Optional.of(mapToPaymentTransBo(paymentTrans));
    }

    @Override
    public Optional<PaymentTransInfo> getOneByThirdPartyMerchSerial(String merchSerial, TransType transType, ThirdPartyChannel thirdPartyChannel) {
        Args.notBlank(merchSerial, "merchSerial");
        Args.notNull(thirdPartyChannel, "thirdPartyChannel");

        PaymentTransExample example = new PaymentTransExample();
        PaymentTransExample.Criteria criteria = example.createCriteria()
                .andThirdPartyMerchSerialEqualTo(merchSerial)
                .andThirdPartyChannelEqualTo(thirdPartyChannel.name());
        if (transType != null) {
            criteria.andTransTypeEqualTo(transType.toString());
        }

        List<PaymentTrans> paymentTransList = paymentTransMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(paymentTransList)) {
            return Optional.empty();
        }

        if (paymentTransList.size() > 1) {
            throw new CjjServerException(PAYMENT_MERCH_SERIAL_MAPPING_MUL_PAYMENT_TRANS_ERROR_CODE, PAYMENT_MERCH_SERIAL_MAPPING_MUL_PAYMENT_TRANS_ERROR_MSG);
        }

        PaymentTrans paymentTrans = paymentTransList.get(0);
        return Optional.of(mapToPaymentTransBo(paymentTrans));
    }

    @Override
    public Optional<PaymentTrans> getByBizSerial(String bizSerial, TransType transType) {
        return getByBizSerial(bizSerial, null, transType);
    }

    @Override
    public PaymentTransInfo getByBizSerialTransType(String bizSerial, TransType transType) {
        Args.notBlank(bizSerial, "bizSerial");
        Args.notNull(transType, "transType");

        PaymentTransExample example = new PaymentTransExample();
        example.setOrderByClause("id desc");
        example.createCriteria()
                .andBizSerialEqualTo(bizSerial)
                .andTransTypeEqualTo(transType.name());

        List<PaymentTrans> paymentTrans = paymentTransMapper.selectByExample(example);

        if (CollectionUtils.isEmpty(paymentTrans)) {
            return null;
        }
        return mapToPaymentTransBo(paymentTrans.get(0));
    }

    @Override
    public List<PaymentTransInfo> listByLikeBizSerialTransType(String bizSerialLike, TransType transType) {
        Args.notBlank(bizSerialLike, "bizSerialLike");
        Args.notNull(transType, "transType");

        PaymentTransExample example = new PaymentTransExample();
        example.setOrderByClause("id desc");
        example.createCriteria()
                .andBizSerialLike(bizSerialLike + "%")
                .andTransTypeEqualTo(transType.name());

        List<PaymentTrans> paymentTransDBList = paymentTransMapper.selectByExample(example);

        if (CollectionUtils.isEmpty(paymentTransDBList)) {
            return null;
        }
        return paymentTransDBList.stream()
                .map(this::mapToPaymentTransBo)
                .collect(Collectors.toList());
    }



    @Override
    public List<PaymentTransInfo> getRefundTransList(String uid, TransType transType, String bizSerial) {
        Args.notBlank(bizSerial, "bizSerial");
        Args.notNull(transType, "transType");

        PaymentTransExample example = new PaymentTransExample();
        example.setOrderByClause("id desc");
        example.createCriteria()
                .andUidEqualTo(uid)
                .andTransTypeEqualTo(transType.name())
                .andThirdPartyMerchSerialLike(SERIAL_REFUND_PRE + bizSerial + "%");

        List<PaymentTrans> paymentTransDBList = paymentTransMapper.selectByExample(example);

        if (CollectionUtils.isEmpty(paymentTransDBList)) {
            return null;
        }
        return paymentTransDBList.stream()
                .map(this::mapToPaymentTransBo)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<PaymentTrans> getByBizSerial(String bizSerial, TransResultStatus transResultStatus, TransType transType) {
        Args.notBlank(bizSerial, "bizSerial");
        PaymentTransExample example = new PaymentTransExample();
        PaymentTransExample.Criteria criteria = example
                .createCriteria()
                .andBizSerialEqualTo(bizSerial)
                .andTransTypeEqualTo(transType.toString());
        if (transResultStatus != null) {
            criteria.andResultEqualTo(transResultStatus.name());
        }
        List<PaymentTrans> list = paymentTransMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(list)) {
            return Optional.empty();
        }
        return Optional.of(list.get(0));
    }

    @Override
    public Optional<PaymentTrans> getUserOrMerchPayByBizSerial(String bizSerial, TransResultStatus transResultStatus) {
        Args.notBlank(bizSerial, "bizSerial");
        PaymentTransExample example = new PaymentTransExample();
        PaymentTransExample.Criteria criteria = example
                .createCriteria()
                .andBizSerialEqualTo(bizSerial);

        if (transResultStatus != null) {
            criteria.andResultEqualTo(transResultStatus.name());
        }

        // 限定可查询的交易类型
        List<String> transTypes = paymentConfigs.getApiSupportSearchTransType().get(LimitSearchTransTypeApi.API_SEARCH_LOG);
        if (!CollectionUtils.isEmpty(transTypes)) {
            criteria.andTransTypeIn(transTypes);
        }

        List<PaymentTrans> list = paymentTransMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(list)) {
            return Optional.empty();
        }

        if (list.size() > 1) {
            // 数据异常，一个bizSerial 对应多条订单表记录

            log.error("PaymentTransRepositoryImpl getUserOrMerchPayByBizSerial data exception bizSerial={} mapping mul payment_trans", bizSerial);
            throw new CjjServerException(ErrorResponseConstants.PAYMENT_BIZSERIAL_MAPPING_MUL_PAYMENT_TRANS_ERROR_CODE, ErrorResponseConstants.PAYMENT_BIZSERIAL_MAPPING_MUL_PAYMENT_TRANS_ERROR_MSG);
        }

        log.info("PaymentTransRepositoryImpl getUserOrMerchPayByBizSerial bizSerial={}, transType={}", list.get(0).getBizSerial(), list.get(0).getTransType());

        return Optional.of(list.get(0));
    }

    /**
     * 获取用户成功签约的协议签约渠道
     *
     * @return key:卡号，value:验卡渠道
     */
    @Override
    public Map<String, Set<ValidationChannel>> getCardSignSuccessChannelList(String uid, List<String> cardNoList) {
        if (CollectionUtils.isEmpty(cardNoList) && StringUtils.isBlank(uid)) {
            throw ExceptionUtils.newServerException(ErrorRspCodeEnum.PARAMS_NOT_FOUND);
        }

        Map<String, Set<ValidationChannel>> cardSignSuccessChannels = Maps.newHashMap();
        final Map<String, String> flagChannelMap = paymentConfigs.getFlagChannelMap();

        List<PaymentTransInfo> signContractNoList = getSignContractNoSuccessfulList(uid, cardNoList);
        if (!CollectionUtils.isEmpty(signContractNoList)) {
            for (PaymentTransInfo paymentTrans : signContractNoList) {

                PaymentTransInfo.Extend extend = paymentTrans.fetchExtend();
                PaymentTransInfo.SignContractNoLog signContractNoLog = extend.getSignContractNoLog();
                if (!StringUtils.isBlank(signContractNoLog.getShareFund())) {
                    continue;
                }

                String cardNo = paymentTrans.getCardNo();
                String realChannelFlag = String.format(CHANNEL_FLAG_FORMAT, paymentTrans.getThirdPartyChannel(), CONTRACT_CHANNEL_FLAG);
                String realChannelStr = flagChannelMap.get(realChannelFlag);
                ValidationChannel realChannel = Enums.getIfPresent(ValidationChannel.class, realChannelStr).toJavaUtil()
                        .orElseThrow(() -> PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.ENUM_TYPE_TRANSFORM_FAIL, realChannelStr));
                if (cardSignSuccessChannels.containsKey(cardNo)) {
                    cardSignSuccessChannels.get(cardNo).add(realChannel);
                } else {
                    cardSignSuccessChannels.put(cardNo, Sets.newHashSet(realChannel));
                }
            }
        }

        return cardSignSuccessChannels;
    }

    @Override
    public List<PaymentTransInfo> getCardSignSuccessChannelList(List<String> cardNos) {
        if (CollectionUtils.isEmpty(cardNos)) {
            throw ExceptionUtils.newServerException(ErrorRspCodeEnum.PARAMS_NOT_FOUND);
        }
        // 读取改造点 五
        List<PaymentTrans> paymentTrans;
        if (paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.CONTRACT_NEW_TABLE_QUERY_GRAY_CARD, cardNos.get(0))) {
            log.info("getCardSignSuccessChannelList,进入灰度读取新表逻辑");
            paymentTrans = getPaymentTransByCondition(null, null, cardNos);
        } else {
            PaymentTransExample example = new PaymentTransExample();
            example.createCriteria()
                    .andCardNoIn(cardNos)
                    .andTransTypeEqualTo(TransType.SIGN_CONTRACT.toString())
                    .andResultEqualTo(TransResultStatus.SUCCESS.toString());
            paymentTrans = paymentTransMapper.selectByExample(example);
            if (paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.CONTRACT_NEW_TABLE_EMPTY_READING)) {
                log.info("getCardSignSuccessChannelList,进入双读逻辑");
                emptyReadExecutor.execute(() -> compareContractInfo(paymentTrans, null,null,cardNos));
            }
        }

        if (!CollectionUtils.isEmpty(paymentTrans)) {
            return paymentTrans.stream()
                    .map(this::mapToPaymentTransBo)
                    .sorted(Comparator.comparing(PaymentTransInfo::getCreatedAt).reversed())
                    .collect(Collectors.toList());
        }
        return Lists.newArrayList();
    }

    @Override
    public Optional<PaymentTransInfo> getSignContractNoLog(String uid, String cardNo, ThirdPartyChannel channel, TransResultStatus resultStatus) {
        Args.notBlank(uid, "uid");
        Args.notBlank(cardNo, "cardNo");

        Args.notNull(channel, "channel");
        Args.notNull(resultStatus, "resultStatus");

        // 读取改造点 六
        List<PaymentTrans> paymentTrans;
        if (paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.CONTRACT_NEW_TABLE_QUERY_GRAY_UID, uid)
                && TransResultStatus.SUCCESS.equals(resultStatus)) {
            log.info("getSignContractNoLog,进入灰度读取新表逻辑，uid:{},channel{}", uid, channel);
            paymentTrans = getPaymentTransByCondition(uid,channel.name(),Collections.singletonList(cardNo));
        } else {
            PaymentTransExample example = new PaymentTransExample();
            example.createCriteria()
                    .andUidEqualTo(uid)
                    .andCardNoEqualTo(cardNo)
                    .andThirdPartyChannelEqualTo(channel.toString())
                    .andResultEqualTo(resultStatus.toString())
                    .andTransTypeEqualTo(TransType.SIGN_CONTRACT.toString());
            paymentTrans = paymentTransMapper.selectByExample(example);
            if (paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.CONTRACT_NEW_TABLE_EMPTY_READING)
                    && TransResultStatus.SUCCESS.equals(resultStatus)) {
                log.info("getSignContractNoLog,进入双读逻辑，uid:{},channel{}", uid, channel);
                emptyReadExecutor.execute(() -> compareContractInfo(paymentTrans, uid, channel.name(), Collections.singletonList(cardNo)));
            }
        }

        if (CollectionUtils.isEmpty(paymentTrans)) {
            return Optional.empty();
        }

        List<PaymentTransInfo> paymentTransInfoList = paymentTrans.stream()
                .map(this::mapToPaymentTransBo)
                .sorted(Comparator.comparing(PaymentTransInfo::getCreatedAt).reversed())
                .collect(Collectors.toList());

        // 优先使用用户和 hb 的签约记录
        List<PaymentTransInfo> hbSignContractNoLogs = paymentTransInfoList.stream()
                .filter(sign -> {
                    PaymentTransInfo.Extend extend = sign.fetchExtend();
                    PaymentTransInfo.SignContractNoLog signContractNoLog = extend.getSignContractNoLog();
                    return StringUtils.isBlank(signContractNoLog.getShareFund());
                })
                .collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(hbSignContractNoLogs)) {

            return Optional.of(hbSignContractNoLogs.get(0));
        }

        // 过滤出无合作关系的资方
        paymentTransInfoList = paymentTransInfoList.stream()
                .filter(sign -> {
                    PaymentTransInfo.Extend extend = sign.fetchExtend();
                    PaymentTransInfo.SignContractNoLog signContractNoLog = extend.getSignContractNoLog();
                    return !paymentConfigs.getInvalidShareContractNoFundCode().contains(signContractNoLog.getShareFund());
                })
                .collect(Collectors.toList());

        return Optional.of(paymentTransInfoList.get(0));
    }

    @Override
    public Optional<PaymentTransInfo> getSignLogCardInfo(String uid, String cardNo, CreditCardPayChannel channel, TransResultStatus resultStatus) {
        Args.notBlank(uid, "uid");
        Args.notBlank(cardNo, "cardNo");
        Args.notNull(channel, "channel");

        PaymentTransExample example = new PaymentTransExample();
        example.setOrderByClause("created_at desc");
        PaymentTransExample.Criteria criteria = example.createCriteria()
                .andUidEqualTo(uid)
                .andTransTypeEqualTo(TransType.SIGN.toString())
                .andCardNoEqualTo(cardNo)
                .andThirdPartyChannelEqualTo(channel.toString());
        if (resultStatus != null) {
            criteria.andResultEqualTo(resultStatus.toString());
        }

        List<PaymentTrans> paymentTrans = paymentTransMapper.selectByExample(example);

        if (CollectionUtils.isEmpty(paymentTrans)) {
            return Optional.empty();
        }

        return Optional.of(mapToPaymentTransBo(paymentTrans.get(0)));
    }

    @Override
    public Optional<PaymentTransInfo> getCreditCardRepayByBizSerial(String bizSerial, CreditCardPayChannel channel, TransResultStatus resultStatus) {
        Args.notBlank(bizSerial, "bizSerial");

        PaymentTransExample example = new PaymentTransExample();
        PaymentTransExample.Criteria criteria = example.createCriteria()
                .andBizSerialEqualTo(bizSerial)
                .andTransTypeEqualTo(TransType.CREDIT_REPAY.toString());
        if (channel != null) {
            criteria.andChannelListEqualTo(channel.toString());
        }
        if (resultStatus != null) {
            criteria.andResultEqualTo(resultStatus.toString());
        }
        List<PaymentTrans> paymentTrans = paymentTransMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(paymentTrans)) {
            return Optional.empty();
        }

        return Optional.of(mapToPaymentTransBo(paymentTrans.get(0)));
    }

    @Override
    public Optional<PaymentTransInfo> getValidationLog(String uid, String carNo, ValidationChannel validationChannel, TransResultStatus resultStatus) {
        Args.notBlank(uid, "uid");
        Args.notBlank(carNo, "cardNo");

        PaymentTransExample example = new PaymentTransExample();
        example.setOrderByClause("created_at desc");
        PaymentTransExample.Criteria criteria = example.createCriteria()
                .andCardNoEqualTo(carNo)
                .andTransTypeEqualTo(TransType.VALIDATION_CARD.toString())
                .andUidEqualTo(uid);

        if (validationChannel != null) {
            criteria.andThirdPartyChannelEqualTo(validationChannel.toString());
        }
        if (resultStatus != null) {
            criteria.andResultEqualTo(resultStatus.toString());
        }

        List<PaymentTrans> list = paymentTransMapper.selectByExample(example);
        if (!CollectionUtils.isEmpty(list)) {
            return Optional.of(mapToPaymentTransBo(list.get(0)));
        }
        return Optional.empty();
    }

    @Override
    public List<PaymentTransInfo> getValidationLogByUid(String uid) {
        Args.notBlank(uid, "uid");

        PaymentTransExample example = new PaymentTransExample();
        example.setOrderByClause("created_at desc");
        example.createCriteria()
                .andTransTypeEqualTo(TransType.VALIDATION_CARD.toString())
                .andUidEqualTo(uid);

        List<PaymentTrans> list = paymentTransMapper.selectByExample(example);
        if (!CollectionUtils.isEmpty(list)) {
            return list.stream()
                    .map(paymentTrans -> mapToPaymentTransBo(paymentTrans))
                    .collect(Collectors.toList());
        }

        return Lists.newArrayList();
    }

    /**
     * 获取用户协议签约记录列表
     */
    private List<PaymentTransInfo> getSignContractNoSuccessfulList(String uid, List<String> cardNos) {

        // 读取改造点 七
        List<PaymentTrans> paymentTrans;
        if (paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.CONTRACT_NEW_TABLE_QUERY_GRAY_UID, uid)) {
            log.info("getSignContractNoSuccessfulList,进入灰度读取新表逻辑，uid:{}",uid);
            paymentTrans = getPaymentTransByCondition(uid,null,cardNos);
        } else {
            PaymentTransExample example = new PaymentTransExample();
            PaymentTransExample.Criteria criteria = example.createCriteria()
                    .andTransTypeEqualTo(TransType.SIGN_CONTRACT.toString())
                    .andResultEqualTo(TransResultStatus.SUCCESS.toString());

            if (StringUtils.isNotBlank(uid)) {
                criteria.andUidEqualTo(uid);
            }

            if (!CollectionUtils.isEmpty(cardNos)) {
                criteria.andCardNoIn(cardNos);
            }
            paymentTrans = paymentTransMapper.selectByExample(example);
            if (paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.CONTRACT_NEW_TABLE_EMPTY_READING)) {
                log.info("getSignContractNoSuccessfulList,进入双读逻辑，uid:{}",uid);
                emptyReadExecutor.execute(() -> compareContractInfo(paymentTrans, uid,null, cardNos));
            }
        }


        if (CollectionUtils.isEmpty(paymentTrans)) {
            return Lists.newArrayList();
        }
        return paymentTrans.stream()
                .map(this::mapToPaymentTransBo)
                .sorted(Comparator.comparing(PaymentTransInfo::getCreatedAt).reversed())
                .collect(Collectors.toList());
    }

    @Override
    public List<PaymentTransInfo> listSignContractSubmitSuccess(String uid, String cardNo, String validationChannel) {
        Args.notBlank(uid, "uid");
        Args.notBlank(cardNo, "cardNo");
        PaymentTransExample example = new PaymentTransExample();
        example.createCriteria()
                .andUidEqualTo(uid)
                .andCardNoEqualTo(cardNo)
                .andTransTypeEqualTo(TransType.SIGN_CONTRACT.toString())
                .andThirdPartyChannelEqualTo(validationChannel)
                .andResultIn(Lists.newArrayList(TransResultStatus.INIT.toString(), TransResultStatus.UNKNOWN.toString(),
                        TransResultStatus.SUCCESS.toString()));
        example.setOrderByClause("created_at desc");

        return getPaymentTransInfoList(example);

    }

    @Override
    public List<PaymentTransInfo> getPaymentTransInfoList(TransType transType, ThirdPartyChannel thirdPartyChannel,
                                                          List<String> resultList, String extendLikeValue,int limit,int delayMinutes) {
        if (transType == null || thirdPartyChannel == null || CollectionUtils.isEmpty(resultList)) {
            return Lists.newArrayList();
        }
        // 当前时间 减去延迟时间，查询这个时间以前的数据
        LocalDateTime delayLocalDateTime = LocalDateTime.now().minusMinutes(delayMinutes);
        Date delayDate = Date.from(delayLocalDateTime.atZone(ZoneId.systemDefault()).toInstant());
        PaymentTransExample example = new PaymentTransExample();
        PaymentTransExample.Criteria criteria = example.createCriteria()
                .andTransTypeEqualTo(transType.name())
                .andThirdPartyChannelEqualTo(thirdPartyChannel.name())
                .andResultIn(resultList)
                .andCreatedAtLessThanOrEqualTo(delayDate);
        if (StringUtils.isNotBlank(extendLikeValue)) {
            criteria.andExtendLike("%" + extendLikeValue + "%");
        }
        example.setOrderByClause(String.format(CREATED_AT_DESC_LIMIT,limit));

        return getPaymentTransInfoList(example);
    }

    @Override
    public List<PaymentTransInfo> getPaymentTransInfoList(TransType transType,Long startId,Long endId,String extendLikeValue) {
        if (transType == null || startId == null || endId == null) {
            return Lists.newArrayList();
        }
        PaymentTransExample example = new PaymentTransExample();
        PaymentTransExample.Criteria criteria = example.createCriteria()
                .andTransTypeEqualTo(transType.name())
                .andIdBetween(startId, endId);
        if(StringUtils.isNotBlank(extendLikeValue)){
            criteria.andExtendLike(extendLikeValue);
        }
        example.setOrderByClause("created_at desc");
        return getPaymentTransInfoList(example);
    }

    @Override
    public List<PaymentTransInfo> listTransTypeResultCreatedAscLimit(TransType transType, List<String> resultList, Date beginDate, Date endDate, int limitNum) {
        Args.notNull(transType, "transType");
        Args.notEmpty(resultList, "resultList");

        PaymentTransExample example = new PaymentTransExample();
        example.createCriteria()
                .andTransTypeEqualTo(transType.name())
                .andResultIn(resultList)
                .andCreatedAtBetween(beginDate, endDate);
        example.setOrderByClause(String.format(CREATED_AT_ASC_LIMIT,limitNum));

        List<PaymentTrans> paymentTransList = paymentTransMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(paymentTransList)) {
            return Lists.newArrayList();
        }
        return paymentTransList.stream()
                .map(this::mapToPaymentTransBo)
                .collect(Collectors.toList());
    }

    @Override
    public List<PaymentTransInfo> listTransTypeChannelResultCardNoLimitAsc(String transType, String thirdPartyChannel, List<String> resultList, String bizCode, String cardNo, int limit) {
        if (StringUtils.isAnyBlank(transType, thirdPartyChannel, cardNo) || CollectionUtils.isEmpty(resultList) || limit <= 0) {
            return Lists.newArrayList();
        }

        Date now = new Date();
        PaymentTransExample example = new PaymentTransExample();
        PaymentTransExample.Criteria criteria = example.createCriteria()
                .andCreatedAtLessThanOrEqualTo(now)
                .andResultIn(resultList)
                .andTransTypeEqualTo(transType)
                .andThirdPartyChannelEqualTo(thirdPartyChannel)
                .andCardNoEqualTo(cardNo);
        if (!StringUtils.isBlank(bizCode)) {
            criteria.andBizCodeEqualTo(bizCode);
        }
        example.setOrderByClause(String.format(CREATED_AT_ASC_LIMIT, limit));

        List<PaymentTrans> paymentTransList = paymentTransMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(paymentTransList)) {
            return Lists.newArrayList();
        }
        return paymentTransList.stream()
                .map(this::mapToPaymentTransBo)
                .collect(Collectors.toList());
    }

    @Override
    public List<PaymentTransInfo> listTransTypeBizCodeResultLimitAsc(String transType, String bizCode, List<String> resultList, Date beginCrtAt, Date endCrtAt, int limit) {
        if (StringUtils.isAnyBlank(bizCode) || CollectionUtils.isEmpty(resultList) || limit <= 0 || !ObjectUtils.allNotNull(transType, beginCrtAt, endCrtAt)) {
            return Lists.newArrayList();
        }

        PaymentTransExample example = new PaymentTransExample();
        PaymentTransExample.Criteria criteria = example.createCriteria()
                .andTransTypeEqualTo(transType)
                .andResultIn(resultList)
                .andBizCodeEqualTo(bizCode)
                .andCreatedAtBetween(beginCrtAt, endCrtAt);
        example.setOrderByClause(String.format(ID_ASC_LIMIT, limit));

        List<PaymentTrans> paymentTransList = paymentTransMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(paymentTransList)) {
            return Lists.newArrayList();
        }
        return paymentTransList.stream()
                .map(this::mapToPaymentTransBo)
                .collect(Collectors.toList());
    }

    @Override
    public List<Long> listBatchHandleRecordAscLimit(long minId, long maxId, String transType, String thirdPartyChannel, String result, int limit) {
        Args.notBlank(thirdPartyChannel, "thirdPartyChannel");
        Args.notBlank(transType, "transResultStatus");
        Args.notBlank(result, "transResultStatus");
        Args.check(minId >= 0, "minId < 0");
        Args.check(maxId >= 0, "maxId < 0");
        Args.check(maxId - minId >= 0, "maxId - minId < 0");

        List<Long> idList = paymentTransMapper.selectNeedBatchHandleRecordAsc(minId, maxId, transType, result, thirdPartyChannel, limit);
        if (CollectionUtils.isEmpty(idList)) {
            return Lists.newArrayList();
        }
        return idList;
    }

    @Override
    public List<PaymentTransInfo> listIdIn(List<Long> idList) {
        Args.notEmpty(idList, "idList");

        PaymentTransExample example = new PaymentTransExample();
        PaymentTransExample.Criteria criteria = example.createCriteria();
        criteria.andIdIn(idList);
        example.setOrderByClause(ID_ASC);

        List<PaymentTrans> paymentTransList = paymentTransMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(paymentTransList)) {
            return Lists.newArrayList();
        }
        return paymentTransList.stream()
                .map(this::mapToPaymentTransBo)
                .collect(Collectors.toList());
    }

    @Override
    public List<PaymentTransInfo> listUidTransTypeThirdPartyChannelDesc(String uid, TransType transType, ThirdPartyChannel thirdPartyChannel, TransResultStatus transResultStatus) {
        Args.notBlank(uid, "uid");
        Args.notNull(transType, "transType");
        Args.notNull(thirdPartyChannel, "thirdPartyChannel");
        Args.notNull(transResultStatus, "transResultStatus");

        PaymentTransExample example = new PaymentTransExample();
        example.createCriteria()
                .andUidEqualTo(uid)
                .andTransTypeEqualTo(transType.name())
                .andThirdPartyChannelEqualTo(thirdPartyChannel.getChannelCode().name())
                .andResultEqualTo(transResultStatus.name());
        example.setOrderByClause("id desc");

        List<PaymentTrans> paymentTransList = paymentTransMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(paymentTransList)) {
            return Lists.newArrayList();
        }
        return paymentTransList.stream()
                .map(this::mapToPaymentTransBo)
                .collect(Collectors.toList());

    }

    @Override
    public List<PaymentTransInfo> listUidTransTypeChannelMerchDayNoEqFailedDesc(String uid, TransType transType, ThirdPartyChannel thirdPartyChannel, Date merchDay, List<TransResultStatus> notInTransResultStatus) {
        Args.notBlank(uid, "uid");
        Args.notNull(transType, "transType");
        Args.notNull(thirdPartyChannel, "thirdPartyChannel");
        Args.notNull(merchDay, "merchDay");
        Args.notEmpty(notInTransResultStatus, "notInTransResultStatus");

        List<String> notInTransResultStatusStrList = notInTransResultStatus.stream()
                .map(TransResultStatus::name)
                .collect(Collectors.toList());

        String merchDayStr = DateFormatUtils.format(merchDay, "yyyy-MM-dd");
        merchDay = DateUtil.stringToDate(merchDayStr, "yyyy-MM-dd");

        PaymentTransExample example = new PaymentTransExample();
        example.createCriteria()
                .andUidEqualTo(uid)
                .andTransTypeEqualTo(transType.name())
                .andThirdPartyChannelEqualTo(thirdPartyChannel.getChannelCode().name())
                .andThirdPartyMerchDayEqualTo(merchDay)
                .andResultNotIn(notInTransResultStatusStrList);
        example.setOrderByClause("id desc");

        List<PaymentTrans> paymentTransList = paymentTransMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(paymentTransList)) {
            return Lists.newArrayList();
        }
        return paymentTransList.stream()
                .map(this::mapToPaymentTransBo)
                .collect(Collectors.toList());
    }

    @Override
    public List<PaymentTransInfo> listTransTypeOrderNoList(List<String> orderNoList, TransType transType) {
        Args.notNull(transType, "transType");
        Args.notEmpty(orderNoList, "orderNoList");

        PaymentTransExample example = new PaymentTransExample();
        example.createCriteria()
                .andOrderNoIn(orderNoList)
                .andTransTypeEqualTo(transType.name());
        example.setOrderByClause("id desc");

        List<PaymentTrans> paymentTransList = paymentTransMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(paymentTransList)) {
            return Lists.newArrayList();
        }
        return paymentTransList.stream()
                .map(this::mapToPaymentTransBo)
                .collect(Collectors.toList());
    }

    @Override
    public List<PaymentTransInfo> listTransTypeBizSerialList(List<String> bizSerialList, TransType transType) {
        Args.notNull(transType, "transType");
        Args.notEmpty(bizSerialList, "bizSerialList");

        PaymentTransExample example = new PaymentTransExample();
        example.createCriteria()
                .andBizSerialIn(bizSerialList)
                .andTransTypeEqualTo(transType.name());
        example.setOrderByClause("id desc");

        List<PaymentTrans> paymentTransList = paymentTransMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(paymentTransList)) {
            return Lists.newArrayList();
        }
        return paymentTransList.stream()
                .map(this::mapToPaymentTransBo)
                .collect(Collectors.toList());
    }

    /**
     * 查询交易列表
     * 是否查从库还是主库，由配置开关决定
     *
     * @param example 查询example
     * @return 交易列表
     */
    private List<PaymentTransInfo> getPaymentTransInfoList(PaymentTransExample example) {
        List<PaymentTrans> paymentTrans;
        if (configSmartFunctions.isSwitchOn(FunSwitchCode.QUERY_PAYMENT_TRANS_SLAVE)) {
            paymentTrans = paymentTransSlaveMapper.selectByExample(example);
        } else {
            paymentTrans = paymentTransMapper.selectByExample(example);
        }
        if (CollectionUtils.isEmpty(paymentTrans)) {
            return Lists.newArrayList();
        }
        return paymentTrans.stream()
                .map(this::mapToPaymentTransBo)
                .collect(Collectors.toList());
    }

    public PaymentTransInfo mapToPaymentTransBo(PaymentTrans paymentTrans) {
        PaymentTransInfo paymentTransBo = modelMapper.map(paymentTrans, PaymentTransInfo.class);
        paymentTransBo.setExtend(JSON.parseObject(paymentTrans.getExtend(), PaymentTransInfo.Extend.class));

        AsyncFlag asyncFlag = AsyncFlag.getCode2AsyncFlag(paymentTrans.getAsync());
        if (!Objects.isNull(asyncFlag)) {
            paymentTransBo.setAsyncFlag(asyncFlag);
        }

        return paymentTransBo;
    }

    /**
     * 获取支付信息
     *
     * @param uid     uid
     * @param channel channel
     * @param cardNos cardNos
     * @return List<PaymentTrans>
     */
    public List<PaymentTrans> getPaymentTransByCondition(String uid, String channel, List<String> cardNos) {
        if (StringUtils.isBlank(uid) && StringUtils.isBlank(channel) && CollectionUtil.isEmpty(cardNos)) {
            return new ArrayList<>();
        }
        Condition<PaymentContractInfo> condition = new Condition<>(PaymentContractInfo.class);
        if(StringUtils.isNotBlank(uid)){
            condition.and().andEqual(PaymentContractInfo::getUid, uid);
        }
        if(StringUtils.isNotBlank( channel)){
            condition.and().andEqual(PaymentContractInfo::getChannel, channel);
        }
        if(CollectionUtil.isNotEmpty(cardNos)){
            condition.and().andIn(PaymentContractInfo::getCardNo, cardNos);
        }
        List<PaymentTrans> paymentTrans = new ArrayList<>();
        List<PaymentContractInfo> signContractList = paymentContractInfoMapper.findAllByCondition(condition);
        if (CollectionUtil.isNotEmpty(signContractList)) {
            paymentTrans = signContractList.stream()
                    .map(paymentContractInfoConverter::covertToPaymentTrans)
                    .collect(Collectors.toList());
        }
        return paymentTrans;
    }


    /**
     * 对比签约信息
     *
     * @param paymentTransList 签约信息
     * @param uid              用户id
     * @param cardNoList       银行卡号
     */
    public void compareContractInfo(List<PaymentTrans> paymentTransList, String uid, String channel,List<String> cardNoList) {
        try {
            List<PaymentTrans> paymentTransListNew =getPaymentTransByCondition(uid, channel, cardNoList);
            boolean similar = isSimilar(paymentTransList, paymentTransListNew);
            if (!similar) {
                log.warn("compareContractInfo，新老表不一致，具体参数为,老逻辑:{}，新逻辑:{}", JSON.toJSONString(paymentTransList), JSON.toJSONString(paymentTransListNew));
            }
        } catch (Exception ex) {
            log.warn("双读数据比对时出现异常,具体信息为:", ex);
        }
    }

    /**
     * 判断签约信息是否一致
     *
     * @param paymentTransList 新表签约信息
     * @param paymentTransListNew    旧表签约信息
     * @return 是否一致
     */
    public boolean isSimilar(List<PaymentTrans> paymentTransList, List<PaymentTrans> paymentTransListNew) {
        // 都为空
        if (CollectionUtil.isEmpty(paymentTransList) && CollectionUtil.isEmpty(paymentTransListNew)) {
            return true;
        }
        // 不全为空
        if (CollectionUtil.isEmpty(paymentTransList) || CollectionUtil.isEmpty(paymentTransListNew)) {
            return false;
        }
        List<PaymentTransInfo> infos = paymentTransList.stream().map(paymentContractInfoConverter::covertToPaymentTransInfo).collect(Collectors.toList());
        List<PaymentTransInfo> infosNew = paymentTransListNew.stream().map(paymentContractInfoConverter::covertToPaymentTransInfo).collect(Collectors.toList());
        // 取出相同uid、channel、cardNo下最新一条
        infos = getLastSuccessInfoList(infos);
        // 数目不一致
        if (infos.size() != paymentTransListNew.size()) {
            return false;
        }
        // 比较contractNo等关键字段，如果一致就可以认定为数据一致
        List<PaymentContractInfo> infoList = infos.stream().map(paymentContractInfoConverter::convertToPaymentContractInfo)
                .sorted(Comparator.comparing(PaymentContractInfo::getContractNo, Comparator.nullsLast(String::compareTo)))
                .collect(Collectors.toList());
        List<PaymentContractInfo> infoListNew = infosNew.stream()
                .map(paymentContractInfoConverter::convertToPaymentContractInfo)
                .sorted(Comparator.comparing(PaymentContractInfo::getContractNo, Comparator.nullsLast(String::compareTo)))
                .collect(Collectors.toList());
        for (int i = 0; i < infoList.size(); i++) {
            List<String> excludeFields = new ArrayList<>();
            excludeFields.add("createdAt");
            excludeFields.add("updatedAt");
            excludeFields.add("finishAt");
            boolean isEqual = EqualsBuilder.reflectionEquals(infoList.get(i), infoListNew.get(i), excludeFields);
            if (!isEqual) {
                return false;
            }
        }
        return true;
    }

    /**
     * 原表数据查询出来之后需要取最新一条成功的数据，在进行比较
     *
     * @param paymentTransInfoList paymentTransInfoList
     * @return List<PaymentContractInfo>
     */
    @Override
    public List<PaymentTransInfo> getLastSuccessInfoList(List<PaymentTransInfo> paymentTransInfoList) {
        if(CollectionUtil.isEmpty(paymentTransInfoList)){
            return new ArrayList<>();
        }
        // 冲突时保留第一个（因为已排序最新在前）
        Map<String, PaymentTransInfo> lastSuccessMap = paymentTransInfoList.stream()
                .collect(Collectors.toMap(
                        info -> String.join("-", Optional.ofNullable(info.getUid()).orElse(""),
                                Optional.ofNullable(info.getThirdPartyChannel()).orElse(""),
                                Optional.ofNullable(info.getCardNo()).orElse("")),
                        info -> info,
                        (oldVal, newVal) -> newVal.getCreatedAt().after(oldVal.getCreatedAt()) ? newVal : oldVal
                ));

        return new ArrayList<>(lastSuccessMap.values());
    }
}
