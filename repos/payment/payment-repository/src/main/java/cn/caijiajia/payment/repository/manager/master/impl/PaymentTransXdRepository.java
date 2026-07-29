package cn.caijiajia.payment.repository.manager.master.impl;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.AsyncFlag;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.dto.PaymentTransXdPo;
import cn.caijiajia.payment.repository.master.PaymentTransXdMapper;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.Args;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;


/**
 * payment_trans_xd 持久层操作服务
 */
@Slf4j
@Service
public class PaymentTransXdRepository {

    @Autowired
    private PaymentTransXdMapper paymentTransXdMapper;

    @Autowired
    private ModelMapper modelMapper;

    /**
     * 新增
     *
     * @param paymentTransInfo 交易信息
     *
     * @return 插入条数
     */
    public Long insert(PaymentTransInfo paymentTransInfo) {
        Args.notNull(paymentTransInfo, "paymentTransInfo");
        Args.notNull(paymentTransInfo.getResult(), "paymentTransInfo.result");

        try {
            PaymentTransXdPo paymentTransXdPo = modelMapper.map(paymentTransInfo, PaymentTransXdPo.class);

            // 交易操作类型
            paymentTransXdPo.setAsync(paymentTransInfo.getAsyncFlag().getCode());
            paymentTransXdPo.setExtend(JSONObject.toJSONString(paymentTransInfo.fetchExtend()));

            return (long) paymentTransXdMapper.save(paymentTransXdPo);
        } catch (DuplicateKeyException e) {
            throw ExceptionUtils.newClientException(ErrorRspCodeEnum.ILLEGAL_DUPLICATE_KEY, "paymentTransInfo:" + paymentTransInfo.getOrderNo() + "," + e.getMessage());
        }
    }

    /**
     * 更新交易信息
     *
     * @param bizSerial      交易流水号
     * @param transType      交易类型
     * @param paymentTransBo 待更新信息
     *
     * @return 更新条数
     */
    public int updateByBizSerialTransTypeSelective(String bizSerial, TransType transType, PaymentTransInfo paymentTransBo) {
        Args.notBlank(bizSerial, "bizSerial");
        Args.notNull(transType, "transType");

        PaymentTransXdPo record = modelMapper.map(paymentTransBo, PaymentTransXdPo.class);
        if (paymentTransBo.getExtend() != null) {
            record.setExtend(JSONObject.toJSONString(paymentTransBo.getExtend()));
        }

        Condition<PaymentTransXdPo> condition = new Condition<>(PaymentTransXdPo.class);
        condition.and()
                .andEqual(PaymentTransXdPo::getBizSerial, bizSerial)
                .andEqual(PaymentTransXdPo::getTransType, transType.name());

        return paymentTransXdMapper.update(record, condition);
    }

    /**
     * 更新交易结果信息
     *
     * @param bizSerial             交易流程号
     * @param transType             交易类型
     * @param transResultStatusList 现在交易状态
     * @param paymentTransBo        待更新记录
     *
     * @return 更新条数
     */
    public int updateBizSerialTransTypeResultSelective(String bizSerial, TransType transType, List<TransResultStatus> transResultStatusList, PaymentTransInfo paymentTransBo) {
        Args.notBlank(bizSerial, "bizSerial");
        Args.notNull(transType, "transType");
        Args.notEmpty(transResultStatusList, "transResultStatusList");

        PaymentTransXdPo record = modelMapper.map(paymentTransBo, PaymentTransXdPo.class);
        if (paymentTransBo.getExtend() != null) {
            record.setExtend(JSONObject.toJSONString(paymentTransBo.getExtend()));
        }

        List<String> transResultList = transResultStatusList.stream().map(transResultStatus -> transResultStatus.name()).collect(Collectors.toList());
        Condition<PaymentTransXdPo> condition = new Condition<>(PaymentTransXdPo.class);
        condition.and()
                .andEqual(PaymentTransXdPo::getBizSerial, bizSerial)
                .andEqual(PaymentTransXdPo::getTransType, transType.name())
                .andIn(PaymentTransXdPo::getResult, transResultList);

        return paymentTransXdMapper.update(record, condition);
    }

    /**
     * 查询交易明细信息
     *
     * @param orderNo   流水号
     * @param transType 交易类型
     *
     * @return 交易信息
     */
    public PaymentTransInfo getByOrderNo(String orderNo, TransType transType) {
        Args.notBlank(orderNo, "orderNo");
        Args.notNull(transType, "transType");

        Condition<PaymentTransXdPo> condition = new Condition<>(PaymentTransXdPo.class);
        condition.and()
                .andEqual(PaymentTransXdPo::getOrderNo, orderNo)
                .andEqual(PaymentTransXdPo::getTransType, transType.name());

        PaymentTransXdPo paymentTransXdPo = paymentTransXdMapper.findOne(condition);
        if (paymentTransXdPo == null) {
            return null;
        }

        return mapToPaymentTransBo(paymentTransXdPo);
    }

    /**
     * 根据交易流水号查询交易信息
     *
     * @param bizSerial 流水号
     * @param transType 交易类型
     *
     * @return 交易明细信息
     */
    public PaymentTransInfo getByBizSerialTransType(String bizSerial, TransType transType) {
        Args.notBlank(bizSerial, "bizSerial");
        Args.notNull(transType, "transType");

        Condition<PaymentTransXdPo> condition = new Condition<>(PaymentTransXdPo.class);
        condition.and()
                .andEqual(PaymentTransXdPo::getBizSerial, bizSerial)
                .andEqual(PaymentTransXdPo::getTransType, transType.name());

        PaymentTransXdPo paymentTransXdPo = paymentTransXdMapper.findOne(condition);

        if (paymentTransXdPo == null) {
            return null;
        }
        return mapToPaymentTransBo(paymentTransXdPo);
    }

    /**
     * 根据交易流水号查询
     *
     * @param merchSerial       申请流水号
     * @param transType         交易类型
     * @param thirdPartyChannel 渠道
     *
     * @return 交易信息
     */
    public PaymentTransInfo getOneByThirdPartyMerchSerial(String merchSerial, TransType transType, ThirdPartyChannel thirdPartyChannel) {
        Args.notBlank(merchSerial, "merchSerial");
        Args.notNull(thirdPartyChannel, "thirdPartyChannel");

        Condition<PaymentTransXdPo> condition = new Condition<>(PaymentTransXdPo.class);
        condition.and()
                .andEqual(PaymentTransXdPo::getThirdPartyMerchSerial, merchSerial)
                .andEqual(PaymentTransXdPo::getTransType, transType.name())
                .andEqual(PaymentTransXdPo::getThirdPartyChannel, thirdPartyChannel.name());

        PaymentTransXdPo paymentTransXdPo = paymentTransXdMapper.findOne(condition);

        if (paymentTransXdPo == null) {
            return null;
        }
        return mapToPaymentTransBo(paymentTransXdPo);
    }

    /**
     * 数据转换，db 2 bo
     *
     * @param paymentTransXdPo
     *
     * @return bo
     */
    public PaymentTransInfo mapToPaymentTransBo(PaymentTransXdPo paymentTransXdPo) {
        PaymentTransInfo paymentTransBo = modelMapper.map(paymentTransXdPo, PaymentTransInfo.class);
        paymentTransBo.setExtend(JSON.parseObject(paymentTransXdPo.getExtend(), PaymentTransInfo.Extend.class));

        AsyncFlag asyncFlag = AsyncFlag.getCode2AsyncFlag(paymentTransXdPo.getAsync());
        if (!Objects.isNull(asyncFlag)) {
            paymentTransBo.setAsyncFlag(asyncFlag);
        }

        return paymentTransBo;
    }

    /**
     * 根据业务类型查询交易信息
     *
     * @param transType  交易类型
     * @param bizCode    业务类型
     * @param resultList 交易结果
     * @param beginCrtAt 开始时间
     * @param endCrtAt   结束时间
     * @param limit      查询条数
     *
     * @return 交易信息
     */
    public List<PaymentTransInfo> listTransTypeBizCodeResultLimitAsc(String transType, String bizCode, List<String> resultList, Date beginCrtAt, Date endCrtAt, int limit) {
        if (StringUtils.isAnyBlank(bizCode) || CollectionUtils.isEmpty(resultList) || limit <= 0 || !ObjectUtils.allNotNull(transType, beginCrtAt, endCrtAt)) {
            return Collections.emptyList();
        }

        Condition<PaymentTransXdPo> condition = new Condition<>(PaymentTransXdPo.class);
        condition.and()
                .andEqual(PaymentTransXdPo::getTransType, transType)
                .andIn(PaymentTransXdPo::getResult, resultList)
                .andEqual(PaymentTransXdPo::getBizCode, bizCode)
                .andBetween(PaymentTransXdPo::getCreatedAt, beginCrtAt, endCrtAt);
        Hints<PaymentTransXdPo> hints = new Hints<>();
        hints.addSort(PaymentTransXdPo::getId, Direction.ASC).limit(limit);

        List<PaymentTransXdPo> paymentTransList = paymentTransXdMapper.findAllByConditionHints(condition, hints);
        if (CollectionUtils.isEmpty(paymentTransList)) {
            return Collections.emptyList();
        }
        return paymentTransList.stream()
                .map(this::mapToPaymentTransBo)
                .collect(Collectors.toList());
    }

    /**
     * 根据状态列表查询交易信息
     *
     * @param transType         交易类型
     * @param resultList        交易结果
     * @param beginDate         开始时间
     * @param endDate           结束时间
     * @param limitNum          条数
     *
     * @return 交易信息
     */
    public List<PaymentTransInfo> listTransTypeResultCreatedAscLimit(TransType transType, List<String> resultList, Date beginDate, Date endDate, int limitNum) {
        Args.notNull(transType, "transType");
        Args.notEmpty(resultList, "resultList");
        Args.notNull(beginDate, "beginDate");
        Args.notNull(endDate, "endDate");

        Condition<PaymentTransXdPo> condition = new Condition<>(PaymentTransXdPo.class);
        condition.and()
                .andEqual(PaymentTransXdPo::getTransType, transType)
                .andIn(PaymentTransXdPo::getResult, resultList)
                .andBetween(PaymentTransXdPo::getCreatedAt, beginDate, endDate);

        Hints<PaymentTransXdPo> paymentTransXdPoHints = new Hints<>();
        paymentTransXdPoHints
                .addSort(PaymentTransXdPo::getId, Direction.ASC)
                .limit(limitNum);

        List<PaymentTransXdPo> paymentTransXdPos = paymentTransXdMapper.findAllByConditionHints(condition, paymentTransXdPoHints);
        if (CollectionUtils.isEmpty(paymentTransXdPos)) {
            return Lists.newArrayList();
        }
        return paymentTransXdPos.stream()
                .map(this::mapToPaymentTransBo)
                .collect(Collectors.toList());
    }

    /**
     * 批量更新流水状态
     *
     * @param orderNoList      订单号
     * @param result           交易结果
     * @param paymentTransInfo 新的交易信息
     *
     * @return 更新条数
     */
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = PaymentConstants.TRANSACTION_MANAGER_PAYMENT)
    public int batchUpdateOrderNoResultSelective(List<String> orderNoList, String result, PaymentTransInfo paymentTransInfo) {
        if (CollectionUtils.isEmpty(orderNoList) || StringUtils.isBlank(result) || Objects.isNull(paymentTransInfo)) {
            return 0;
        }

        PaymentTransXdPo record = modelMapper.map(paymentTransInfo, PaymentTransXdPo.class);
        if (paymentTransInfo.getExtend() != null) {
            record.setExtend(JSONObject.toJSONString(paymentTransInfo.getExtend()));
        }

        int count = orderNoList.stream()
                .mapToInt(orderNo -> {
                    Condition<PaymentTransXdPo> condition = new Condition<>(PaymentTransXdPo.class);
                    condition.and()
                            .andEqual(PaymentTransXdPo::getOrderNo, orderNo)
                            .andEqual(PaymentTransXdPo::getResult, result);
                    return paymentTransXdMapper.updateByHints(record, condition, new Hints<PaymentTransXdPo>());
                })
                .sum();

        if (count != orderNoList.size()) {
            throw new CjjServerException(ErrorRspCodeEnum.DATA_BATCH_UPDATE_ERROR.getCode(), ErrorRspCodeEnum.DATA_BATCH_UPDATE_ERROR.getMsg());
        }
        return count;
    }

    /**
     * 更新流水信息
     *
     * @param bizSerial         业务流水
     * @param transType         交易类型
     * @param transResultStatus 交易结果
     * @param thirdPartyChannel 三方渠道
     * @param paymentTransBo    新的交易信息
     * @return 更新条数
     */
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager")
    public int updateBizSerialTransTypeResultChannelSelective(String bizSerial, TransType transType, TransResultStatus transResultStatus, ThirdPartyChannel thirdPartyChannel, PaymentTransInfo paymentTransBo) {
        Args.notBlank(bizSerial, "bizSerial");
        Args.notNull(transType, "transType");
        Args.notNull(thirdPartyChannel, "thirdPartyChannel");
        Args.notNull(transResultStatus, "transResultStatus");
        PaymentTransXdPo record = modelMapper.map(paymentTransBo, PaymentTransXdPo.class);
        if (paymentTransBo.getExtend() != null) {
            record.setExtend(JSONObject.toJSONString(paymentTransBo.getExtend()));
        }

        Condition<PaymentTransXdPo> condition = new Condition<>(PaymentTransXdPo.class);
        condition.and()
                .andEqual(PaymentTransXdPo::getBizSerial, bizSerial)
                .andEqual(PaymentTransXdPo::getTransType, transType.name())
                .andEqual(PaymentTransXdPo::getThirdPartyChannel, thirdPartyChannel.name())
                .andEqual(PaymentTransXdPo::getResult, transResultStatus.name());
        return paymentTransXdMapper.update(record, condition);
    }

    /**
     * 更新交易信息
     *
     * @param paymentTransInfo 交易信息
     *
     * @return 更新条数
     */
    public int updateByPrimaryKeySelective(PaymentTransInfo paymentTransInfo) {
        Args.notNull(paymentTransInfo.getId(), "id");

        PaymentTransXdPo paymentTrans = modelMapper.map(paymentTransInfo, PaymentTransXdPo.class);
        paymentTrans.setExtend(JSONObject.toJSONString(paymentTransInfo.getExtend()));

        return paymentTransXdMapper.updateByPrimaryKey(paymentTrans);
    }


    /**
     * 根据第三方商户流水查询交易信息
     *
     * @param merchSerial      商户流水
     * @param transType        交易类型
     *
     * @return 交易信息
     */
    public Optional<PaymentTransInfo> getByThirdPartyMerchSerial(String merchSerial, TransType transType) {
        Args.notBlank(merchSerial, "merchSerial");

        Condition<PaymentTransXdPo> condition = new Condition<>(PaymentTransXdPo.class);
        condition.and().andEqual(PaymentTransXdPo::getThirdPartyMerchSerial, merchSerial);
        if (transType != null) {
            condition.and().andEqual(PaymentTransXdPo::getTransType, transType.toString());
        }

        List<PaymentTransXdPo> paymentTransList = paymentTransXdMapper.findAllByCondition(condition);
        if (CollectionUtils.isEmpty(paymentTransList)) {
            return Optional.empty();
        }

        PaymentTransXdPo paymentTrans = paymentTransList.get(0);
        return Optional.of(mapToPaymentTransBo(paymentTrans));
    }

    /**
     * 根据业务流水查询交易信息
     *
     * @param bizSerialLike      业务流水
     * @param transType      交易类型
     *
     * @return 交易信息
     */
    public List<PaymentTransInfo> listByLikeBizSerialTransType(String bizSerialLike, TransType transType) {
        Args.notBlank(bizSerialLike, "bizSerialLike");
        Args.notNull(transType, "transType");

        Condition<PaymentTransXdPo> condition = new Condition<>(PaymentTransXdPo.class);
        condition.and()
                .andLike(PaymentTransXdPo::getBizSerial, bizSerialLike + "%")
                .andEqual(PaymentTransXdPo::getTransType, transType.name());

        Hints<PaymentTransXdPo> hints = new Hints<>();
        hints.addSort(PaymentTransXdPo::getId, Direction.DESC);

        List<PaymentTransXdPo> paymentTransXdPoList = paymentTransXdMapper.findAllByConditionHints(condition, hints);

        if (CollectionUtils.isEmpty(paymentTransXdPoList)) {
            return null;
        }
        return paymentTransXdPoList.stream()
                .map(this::mapToPaymentTransBo)
                .collect(Collectors.toList());

    }
}
