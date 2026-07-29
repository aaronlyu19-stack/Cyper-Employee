package cn.caijiajia.payment.repository.manager.master.impl;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.dto.TransLogExample;
import cn.caijiajia.payment.repository.dto.TransLogXdPo;
import cn.caijiajia.payment.repository.master.TransLogXdMapper;
import cn.caijiajia.payment.util.PayUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.Args;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * trans_log_xd 持久化相关操作
 */
@Slf4j
@Service
public class TransLogXdRepository {

    @Autowired
    private TransLogXdMapper transLogXdMapper;

    @Autowired
    private ModelMapper modelMapper;

    public List<TransLogInfo> listBizSerialTransTypeDesc(String bizSerial, TransType transType) {
        Args.notBlank(bizSerial, "bizSerial");
        Args.notNull(transType, "transType");

        Condition<TransLogXdPo> condition = new Condition<>(TransLogXdPo.class);
        condition.and()
                .andEqual(TransLogXdPo::getBizSerial, bizSerial)
                .andEqual(TransLogXdPo::getTransType, transType.name());
        Hints<TransLogXdPo> hints = new Hints<>();
        hints.addSort("id", Direction.DESC);

        List<TransLogXdPo> transLogXdPos = transLogXdMapper.findAllByConditionHints(condition, hints);

        if (CollectionUtils.isEmpty(transLogXdPos)) {
            return null;
        }
        List<TransLogInfo> transLogInfoList = transLogXdPos.stream()
                .map(transLogXdPo -> {
                    TransLogInfo transLogInfo = modelMapper.map(transLogXdPo, TransLogInfo.class);
                    JSONObject extend = fetchTransLogExtend(transLogXdPo);
                    transLogInfo.setExtend(extend);
                    return transLogInfo;
                })
                .collect(Collectors.toList());

        return transLogInfoList;
    }

    /**
     * 根据流水号查询交易流水
     *
     * @param transSerial 流水号
     * @return 交易流水
     */
    public TransLogInfo getTransByTransSerial(String transSerial) {
        Args.notBlank(transSerial, "transSerial");

        Condition<TransLogXdPo> condition = new Condition<>(TransLogXdPo.class);
        condition.and()
                .andEqual(TransLogXdPo::getTransSerial, transSerial);

        TransLogXdPo transLogXdPo = transLogXdMapper.findSingle(condition);
        return mapTransLogXdPo2TransLogInfo(transLogXdPo);
    }

    /**
     * 根据bizSerial transType real_channel查询
     *
     * @param bizSerial   交易流水号
     * @param realChannel {@link ThirdPartyChannel}
     * @param transType   {@link TransType}
     * @return 交易信息
     */
    public TransLogInfo getByBizSerialRealChannelTransType(String bizSerial, String realChannel, String transType) {
        Args.notBlank(bizSerial, "bizSerial");
        Args.notBlank(realChannel, "realChannel");
        Args.notBlank(transType, "transType");

        Condition<TransLogXdPo> condition = new Condition<>(TransLogXdPo.class);
        condition.and()
                .andEqual(TransLogXdPo::getBizSerial, bizSerial)
                .andEqual(TransLogXdPo::getTransType, transType)
                .andEqual(TransLogXdPo::getRealChannel, realChannel);

        TransLogXdPo transLogXdPo = transLogXdMapper.findSingle(condition);
        return mapTransLogXdPo2TransLogInfo(transLogXdPo);
    }

    public int insertSelective(TransLogInfo transLogInfo) {
        Args.notNull(transLogInfo, "transLogInfo");
        Args.notBlank(transLogInfo.getBizSerial(), "bizSerial");
        Args.notNull(transLogInfo.getTransType(), "transType");

        TransLogXdPo transLogXdPo = new TransLogXdPo();
        modelMapper.map(transLogInfo, transLogXdPo);
        transLogXdPo.setExtend(JSON.toJSONString(transLogInfo.fetchExtend()));

        return transLogXdMapper.save(transLogXdPo);
    }

    public TransLogInfo getUnknownTransByBizSerialTransType(String bizSerial, TransType transType) {
        Args.notBlank(bizSerial, "bizSerial");
        Args.notNull(transType, "transType");

        Condition<TransLogXdPo> condition = new Condition<>(TransLogXdPo.class);
        condition.and()
                .andEqual(TransLogXdPo::getBizSerial, bizSerial)
                .andEqual(TransLogXdPo::getTransType, transType.name())
                .andIn(TransLogXdPo::getResult, PayUtils.getUnknownStatusList());

        TransLogXdPo transLogXdPo = transLogXdMapper.findOne(condition);

        if (transLogXdPo == null) {
            return null;
        }

        TransLogInfo transLogInfo = modelMapper.map(transLogXdPo, TransLogInfo.class);
        JSONObject extend = fetchTransLogExtend(transLogXdPo);
        transLogInfo.setExtend(extend);
        return transLogInfo;
    }

    public int updateFinalResultByTransSerialType(String transSerial, TransType transType, TransLogInfo transLogInfo) {
        Args.notBlank(transSerial, "transSerial");
        Args.notNull(transType, "transType");

        TransLogXdPo transLogXdPo = modelMapper.map(transLogInfo, TransLogXdPo.class);
        transLogXdPo.setExtend(getExtendStrOrNull(transLogInfo));
        transLogXdPo.setThirdPartyResult(StringUtils.left(transLogInfo.getThirdPartyResult(), 490));
        transLogXdPo.setMessage(StringUtils.left(transLogInfo.getMessage(), 180));

        Condition<TransLogXdPo> condition = new Condition<>(TransLogXdPo.class);
        condition.and()
                .andEqual(TransLogXdPo::getTransSerial, transSerial)
                .andEqual(TransLogXdPo::getTransType, transType.name());

        return transLogXdMapper.update(transLogXdPo, condition);
    }

    /**
     * 批量更新交易流水
     *
     * @param orderNoList  订单号列表
     * @param result       结果
     * @param transLogInfo 交易流水
     *
     * @return 更新数量
     */
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = PaymentConstants.TRANSACTION_MANAGER_PAYMENT)
    public int batchUpdateOrderNoResultSelective(List<String> orderNoList, String result, TransLogInfo transLogInfo) {
        if (CollectionUtils.isEmpty(orderNoList)
                || StringUtils.isBlank(result)
                || Objects.isNull(transLogInfo)) {
            return 0;
        }

        TransLogXdPo record = new TransLogXdPo();
        modelMapper.map(transLogInfo, record);

        return orderNoList.stream()
                .mapToInt(orderNo -> {
                    Condition<TransLogXdPo> condition = new Condition<>(TransLogXdPo.class);
                    condition.and()
                            .andEqual(TransLogXdPo::getOrderNo, orderNo)
                            .andEqual(TransLogXdPo::getResult, result);
                    return transLogXdMapper.update(record, condition);
                })
                .sum();
    }

    /**
     * 根据商户流水号、交易类型、交易结果列表、创建时间范围、数量限制，获取交易流水列表
     *
     * @param merchSerial           商户流水号
     * @param thirdPartyChannel     第三方渠道
     * @param transType             交易类型
     * @param transResultStatusList 交易结果列表
     * @param limitNum              数量限制
     *
     * @return 交易流水列表
     *
     * @see TransLogRepositoryImpl#listOrderNoTransTypeDescLimit
     */
    public List<TransLogInfo> listOrderNoTransTypeDescLimit(String merchSerial, ThirdPartyChannel thirdPartyChannel, TransType transType, List<TransResultStatus> transResultStatusList, int limitNum) {
        Args.notBlank(merchSerial, "merchSerial");
        Args.notNull(thirdPartyChannel, "thirdPartyChannel");
        Args.notNull(transType, "transType");
        Args.notEmpty(transResultStatusList, "transResultStatusList");
        if (limitNum <= 0) {
            limitNum = 10;
        }

        List<String> transResultStatusStrList = transResultStatusList.stream()
                .map(TransResultStatus::name)
                .collect(Collectors.toList());

        Condition<TransLogXdPo> condition = new Condition<>(TransLogXdPo.class);
        condition.and()
                .andEqual(TransLogXdPo::getMerchSerial, merchSerial)
                .andEqual(TransLogXdPo::getThirdPartyChannel, thirdPartyChannel.getChannelCode().name())
                .andEqual(TransLogXdPo::getTransType, transType.name())
                .andIn(TransLogXdPo::getResult, transResultStatusStrList);

        Hints<TransLogXdPo> hints = new Hints<>();
        hints.addSort(TransLogXdPo::getId, Direction.DESC).limit(limitNum);

        List<TransLogXdPo> transLogXdPos = transLogXdMapper.findAllByConditionHints(condition, hints);
        if (CollectionUtils.isEmpty(transLogXdPos)) {
            return Collections.emptyList();
        }
        return transLogXdPos.stream()
                .map(transLogXdPo -> {
                    TransLogInfo transLogInfo = modelMapper.map(transLogXdPo, TransLogInfo.class);
                    JSONObject extend = fetchTransLogExtend(transLogXdPo);
                    transLogInfo.setExtend(extend);
                    return transLogInfo;
                })
                .collect(Collectors.toList());
    }

    /**
     * 根据 主键 及 结果更新
     *
     * @param transResultStatus 交易结果
     * @param transSerial       交易流水号
     * @param transLogInfo      交易信息
     *
     * @return 更新数量
     */
    public int updateResultPrimaryKey(TransResultStatus transResultStatus, String transSerial, TransLogInfo transLogInfo) {
        Args.notNull(transResultStatus, "transResultStatus");
        Args.notBlank(transSerial, "transSerial");
        Args.notNull(transLogInfo, "transLogInfo");

        TransLogXdPo transLogXdPo = modelMapper.map(transLogInfo, TransLogXdPo.class);
        transLogXdPo.setExtend(getExtendStrOrNull(transLogInfo));
        transLogXdPo.setThirdPartyResult(StringUtils.left(transLogInfo.getThirdPartyResult(), 490));
        transLogXdPo.setMessage(StringUtils.left(transLogInfo.getMessage(), 180));

        Condition<TransLogXdPo> condition = new Condition<>(TransLogXdPo.class);
        condition.and()
                .andEqual(TransLogXdPo::getTransSerial, transSerial)
                .andEqual(TransLogXdPo::getResult, transResultStatus.name());

        return transLogXdMapper.update(transLogXdPo, condition);
    }

    private JSONObject fetchTransLogExtend(TransLogXdPo transLogXdPo) {
        JSONObject extend;
        if (StringUtils.isNotBlank(transLogXdPo.getExtend())) {
            extend = JSON.parseObject(transLogXdPo.getExtend());
        } else {
            extend = new JSONObject();
        }
        return extend;
    }

    private String getExtendStrOrNull(TransLogInfo transLogInfo) {
        JSONObject extend = transLogInfo.getExtend();
        if (extend == null) {
            return null;
        }
        return JSON.toJSONString(extend);
    }

    /**
     * bo 转换
     *
     * @param transLogXdPo TransLogXdPo
     * @return TransLogInfo
     */
    private TransLogInfo mapTransLogXdPo2TransLogInfo(TransLogXdPo transLogXdPo) {
        if (transLogXdPo == null) {
            return null;
        }

        TransLogInfo transLogInfo = modelMapper.map(transLogXdPo, TransLogInfo.class);
        JSONObject extend = fetchTransLogExtend(transLogXdPo);
        transLogInfo.setExtend(extend);
        return transLogInfo;
    }


    /**
     * 根据商户流水、交易类型、第三方渠道，获取交易流水
     *
     * @param merchSerial      商户流水
     * @param transType        交易类型
     * @param thirdPartyChannel 第三方渠道
     *
     * @return 交易流水
     */
    public TransLogInfo getMerchSerialChannelTransType(String merchSerial, TransType transType, ThirdPartyChannel thirdPartyChannel) {
        Args.notBlank(merchSerial, "merchSerial");
        Args.notNull(thirdPartyChannel, "thirdPartyChannel");
        Args.notNull(transType, "transType");

        Condition<TransLogXdPo> condition = new Condition<>(TransLogXdPo.class);
        condition.and()
                .andEqual(TransLogXdPo::getMerchSerial, merchSerial)
                .andEqual(TransLogXdPo::getTransType, transType)
                .andEqual(TransLogXdPo::getThirdPartyChannel, thirdPartyChannel.getChannelCode());

        List<TransLogXdPo> transLogXdPos = transLogXdMapper.findAllByCondition(condition);
        if (CollectionUtils.isEmpty(transLogXdPos)) {
            return null;
        } else if (transLogXdPos.size() > 1) {
            log.error("transLogXdPos has multiple record, bizSerial={}, realChannel={}, transType={}", merchSerial, thirdPartyChannel.name(), transType.name());
            throw new CjjServerException(ErrorRspCodeEnum.TABLE_RECORD_MULTIPLE_ERROR.getCode(), ErrorRspCodeEnum.TABLE_RECORD_MULTIPLE_ERROR.getMsg());
        }
        return mapTransLogXdPo2TransLogInfo(transLogXdPos.get(0));

    }

    /**
     * getByBizSerialChannelTransType
     *
     * @param bizSerial         流水号
     * @param thirdPartyChannel 三方渠道
     * @param transType         交易类型
     * @return transLog记录
     */
    public TransLogInfo getByBizSerialChannelTransType(String bizSerial, ThirdPartyChannel thirdPartyChannel, TransType transType) {
        Condition<TransLogXdPo> condition = new Condition<>(TransLogXdPo.class);
        condition.and()
                .andEqual(TransLogXdPo::getBizSerial, bizSerial)
                .andEqual(TransLogXdPo::getTransType, transType)
                .andEqual(TransLogXdPo::getThirdPartyChannel, thirdPartyChannel);

        List<TransLogXdPo> transLogXdPos = transLogXdMapper.findAllByCondition(condition);
        if (CollectionUtils.isEmpty(transLogXdPos)) {
            return null;
        } else if (transLogXdPos.size() > 1) {
            log.error("transLogXdPos has multiple record, bizSerial={}, channel={}, transType={}", bizSerial, thirdPartyChannel.name(), transType.name());
            throw new CjjServerException(ErrorRspCodeEnum.TABLE_RECORD_MULTIPLE_ERROR.getCode(), ErrorRspCodeEnum.TABLE_RECORD_MULTIPLE_ERROR.getMsg());
        }
        return mapTransLogXdPo2TransLogInfo(transLogXdPos.get(0));
    }
}
