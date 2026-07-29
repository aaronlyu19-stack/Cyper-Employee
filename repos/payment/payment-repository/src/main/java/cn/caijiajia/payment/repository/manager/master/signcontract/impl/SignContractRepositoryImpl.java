package cn.caijiajia.payment.repository.manager.master.signcontract.impl;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.signcontract.QuerySignContractInfoInput;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractInfoOutput;
import cn.caijiajia.payment.domain.dto.PaymentTransDo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.dto.PaymentContractInfo;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.dto.PaymentTransExample;
import cn.caijiajia.payment.repository.dto.converter.PaymentContractInfoConverter;
import cn.caijiajia.payment.repository.dto.converter.PaymentContractInfoMapping;
import cn.caijiajia.payment.repository.manager.master.signcontract.ISignContractRepository;
import cn.caijiajia.payment.repository.master.PaymentContractInfoMapper;
import cn.caijiajia.payment.repository.master.PaymentTransMapper;
import cn.caijiajia.payment.util.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.Args;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 协议签约数据层服务
 *
 * @date 2021-12-23 17:44
 */
@Slf4j
@Repository
public class SignContractRepositoryImpl implements ISignContractRepository {

    @Autowired
    private PaymentTransMapper paymentTransMapper;

    @Autowired
    private ModelMapper modelMapper;


    @Autowired
    private PaymentContractInfoMapper paymentContractInfoMapper;

    @Autowired
    private PaymentContractInfoConverter contractInfoConverter;

    @Autowired
    private PaymentConfigSmartFunctions paymentConfigSmartFunctions;


    PaymentContractInfoMapping mapping = PaymentContractInfoMapping.INSTANCE;

    @Override
    public List<PaymentTrans> listUidCardNoStatus(String uid, List<String> cardNoList, TransResultStatus statusEnum) {
        Args.notBlank(uid, "uid");
        Args.notEmpty(cardNoList, "cardNoList");
        Args.notNull(statusEnum, "statusEnum");

        PaymentTransExample example = new PaymentTransExample();
//        example.setOrderByClause("created_at desc");
        example.createCriteria()
                .andUidEqualTo(uid)
                .andCardNoIn(cardNoList)
                .andTransTypeEqualTo(TransType.SIGN_CONTRACT.name())
                .andResultEqualTo(statusEnum.name());

        List<PaymentTrans> signContractList = paymentTransMapper.selectByExample(example);
        if (CollectionUtil.isNotEmpty(signContractList)) {
            signContractList = signContractList.stream()
                    .sorted(Comparator.comparing(PaymentTrans::getCreatedAt).reversed())
                    .collect(Collectors.toList());
        }
        return signContractList;
    }

    /**
     * 获取用户指定渠道指定卡号的签约结果
     * @param uid  用户id
     * @param cardNoList 卡号列表
     * @param statusEnum 状态
     * @return List<PaymentTrans> 返回数据
     */
    @Override
    public List<PaymentTrans> listUidCardNoStatusNew(String uid, List<String> cardNoList, TransResultStatus statusEnum) {
        Args.notBlank(uid, "uid");
        Args.notEmpty(cardNoList, "cardNoList");
        Args.notNull(statusEnum, "statusEnum");

        Condition<PaymentContractInfo> condition = new Condition<>(PaymentContractInfo.class);
        condition.and()
                .andEqual(PaymentContractInfo::getUid, uid)
                .andIn(PaymentContractInfo::getCardNo, cardNoList);
        List<PaymentContractInfo> signContractList = paymentContractInfoMapper.findAllByCondition(condition);
        List<PaymentTrans> paymentTransList = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(signContractList)) {
            paymentTransList = signContractList.stream()
                    .sorted(Comparator.comparing(PaymentContractInfo::getCreatedAt).reversed())
                    .map(contractInfoConverter::covertToPaymentTrans)
                    .collect(Collectors.toList());
        }
        return paymentTransList;
    }

    @Override
    public List<PaymentTransInfo> listDescLimit(QuerySignContractInfoInput querySignContractInfoInput) {
        StringUtils.isAllBlank(querySignContractInfoInput.getUid(), querySignContractInfoInput.getCardNo());
        Args.notNull(querySignContractInfoInput.getTransResultStatusEnum(), "statusEnum");

        PaymentTransExample example = new PaymentTransExample();
        // example.setOrderByClause("created_at desc");
        PaymentTransExample.Criteria criteria = example.createCriteria()
                .andTransTypeEqualTo(TransType.SIGN_CONTRACT.name())
                .andResultEqualTo(querySignContractInfoInput.getTransResultStatusEnum().name());
        if (!StringUtils.isBlank(querySignContractInfoInput.getUid())) {
            // uid
            criteria.andUidEqualTo(querySignContractInfoInput.getUid());
        }
        if (!StringUtils.isBlank(querySignContractInfoInput.getCardNo())) {
            // cardNo
            criteria.andCardNoEqualTo(querySignContractInfoInput.getCardNo());
        }
        if (!StringUtils.isBlank(querySignContractInfoInput.getThirdPartyChannel())) {
            // thirdPartyChannel
            criteria.andThirdPartyChannelEqualTo(querySignContractInfoInput.getThirdPartyChannel());
        }
        List<PaymentTrans> signContractList = paymentTransMapper.selectByExample(example);

        if (CollectionUtil.isEmpty(signContractList)) {
            return Lists.newArrayList();
        }
        List<PaymentTransInfo> paymentTransInfoList = signContractList.stream()
                .map(paymentTrans -> mapToPaymentTransBo(paymentTrans))
                .sorted(Comparator.comparing(PaymentTransInfo::getCreatedAt).reversed())
                .collect(Collectors.toList());
        return paymentTransInfoList;
    }


    /**
     * 获取所有的成功签约信息
     *
     * @param querySignContractInfoInput 查询参数
     * @return List<PaymentTransInfo>
     */
    @Override
    public List<PaymentTransInfo> listContracts(QuerySignContractInfoInput querySignContractInfoInput) {
        // 查询新表 新表中的数据都是成功的协议签约信息
        Condition<PaymentContractInfo> condition = new Condition<>(PaymentContractInfo.class);
        // uid
        if (!StringUtils.isBlank(querySignContractInfoInput.getUid())) {
            condition.and().andEqual(PaymentContractInfo::getUid, querySignContractInfoInput.getUid());
        }
        // cardNo
        if (!StringUtils.isBlank(querySignContractInfoInput.getCardNo())) {
            condition.and().andEqual(PaymentContractInfo::getCardNo, querySignContractInfoInput.getCardNo());
        }
        // thirdPartyChannel
        if (!StringUtils.isBlank(querySignContractInfoInput.getThirdPartyChannel())) {
            condition.and().andEqual(PaymentContractInfo::getChannel, querySignContractInfoInput.getThirdPartyChannel());
        }

        List<PaymentContractInfo> signContractList = paymentContractInfoMapper.findAllByCondition(condition);

        if (CollectionUtil.isEmpty(signContractList)) {
            return Lists.newArrayList();
        }

        return signContractList.stream()
                .sorted(Comparator.comparing(PaymentContractInfo::getCreatedAt).reversed())
                .map(info -> contractInfoConverter.covertToPaymentTransInfo(info))
                .collect(Collectors.toList());
    }

    @Override
    public PaymentTransInfo getUidCardNoChannelStatus(String uid, String cardNo, ThirdPartyChannel thirdPartyChannel, TransResultStatus statusEnum) {
        Args.notNull(thirdPartyChannel, "thirdPartyChannel");
        Args.notNull(statusEnum, "statusEnum");
        if (StringUtils.isAllBlank(uid, cardNo)) {
            throw  new CjjServerException(ErrorRspCodeEnum.ILLEGAL_ARGUMENT_SHORT_OF_KEY_ERROR.getCode(), ErrorRspCodeEnum.ILLEGAL_ARGUMENT_SHORT_OF_KEY_ERROR.getMsg(), "uid and cardNo not all blank");
        }

        PaymentTransExample example = new PaymentTransExample();
        // example.setOrderByClause("created_at desc");
        PaymentTransExample.Criteria criteria = example.createCriteria()
                .andTransTypeEqualTo(TransType.SIGN_CONTRACT.name())
                .andThirdPartyChannelEqualTo(thirdPartyChannel.name())
                .andResultEqualTo(statusEnum.name());
        if (!StringUtils.isBlank(uid)) {
            criteria.andUidEqualTo(uid);
        }
        if (!StringUtils.isBlank(cardNo)) {
            criteria.andCardNoEqualTo(cardNo);
        }

        List<PaymentTrans> signContractList = paymentTransMapper.selectByExample(example);

        if (CollectionUtil.isEmpty(signContractList)) {
            return null;
        }
        signContractList = signContractList.stream()
                .sorted(Comparator.comparing(PaymentTrans::getCreatedAt).reversed())
                .collect(Collectors.toList());
        return mapToPaymentTransBo(signContractList.get(0));
    }


    /**
     * 获取用户指定银行卡号指定渠道指定状态的签约信息
     *
     * @param uid               用户id
     * @param cardNo            银行卡号
     * @param thirdPartyChannel 渠道
     * @param statusEnum        状态
     * @return 支付信息
     */
    @Override
    public PaymentTransInfo getUidCardNoChannelStatusNew(String uid, String cardNo, ThirdPartyChannel thirdPartyChannel, TransResultStatus statusEnum) {
        Args.notNull(thirdPartyChannel, "thirdPartyChannel");
        Args.notNull(statusEnum, "statusEnum");
        if (StringUtils.isAllBlank(uid, cardNo)) {
            throw new CjjServerException(ErrorRspCodeEnum.ILLEGAL_ARGUMENT_SHORT_OF_KEY_ERROR.getCode(), ErrorRspCodeEnum.ILLEGAL_ARGUMENT_SHORT_OF_KEY_ERROR.getMsg(), "uid and cardNo not all blank");
        }

        Condition<PaymentContractInfo> condition = new Condition<>(PaymentContractInfo.class);
        condition.and().andEqual(PaymentContractInfo::getChannel, thirdPartyChannel.name());
        if (!StringUtils.isBlank(uid)) {
            condition.and().andEqual(PaymentContractInfo::getUid, uid);
        }
        if (!StringUtils.isBlank(cardNo)) {
            condition.and().andEqual(PaymentContractInfo::getCardNo, cardNo);
        }

        List<PaymentContractInfo> signContractList = paymentContractInfoMapper.findAllByCondition(condition);

        if (CollectionUtil.isEmpty(signContractList)) {
            return null;
        }

        if (signContractList.size() > 1) {
            log.warn("getUidCardNoChannelStatusNew 新表中存在重复数据，数据id为：{}", signContractList.get(0).getId());
        }

        signContractList = signContractList.stream()
                .sorted(Comparator.comparing(PaymentContractInfo::getCreatedAt).reversed())
                .collect(Collectors.toList());
        return contractInfoConverter.covertToPaymentTransInfo(signContractList.get(0));
    }

    @Override
    public int abortSignContract(List<String> orderNos, String thirdPartyChannel) {
        Args.notEmpty(orderNos, "orderNos");
        Args.notBlank(thirdPartyChannel, "thirdPartyChannel");

        PaymentTransExample example = new PaymentTransExample();
        example.createCriteria()
                .andOrderNoIn(orderNos)
                .andTransTypeEqualTo(TransType.SIGN_CONTRACT.name())
                .andThirdPartyChannelEqualTo(thirdPartyChannel)
                .andResultEqualTo(TransResultStatus.SUCCESS.name());

        PaymentTrans record = new PaymentTrans();
        record.setResult(TransResultStatus.ABORTED.name());
        return paymentTransMapper.updateByExampleSelective(record, example);
    }


    public PaymentTransInfo mapToPaymentTransBo(PaymentTrans paymentTrans) {
        PaymentTransInfo paymentTransBo = modelMapper.map(paymentTrans, PaymentTransInfo.class);
        paymentTransBo.setExtend(JSON.parseObject(paymentTrans.getExtend(), PaymentTransInfo.Extend.class));
        return paymentTransBo;
    }



    /**
     *  通过流水号更新数据
     * @param bizSerial 流水号
     */
    @Override
    public void updateByBizSerial(String bizSerial,String channel) {
        try {
            PaymentTransExample example = new PaymentTransExample();
            PaymentTransExample.Criteria criteria = example.createCriteria()
                    .andBizSerialEqualTo(bizSerial)
                    .andTransTypeEqualTo(TransType.SIGN_CONTRACT.name());
            if(StringUtils.isNotBlank( channel)){
                criteria.andThirdPartyChannelEqualTo( channel) ;
            }

            List<PaymentTrans> paymentTransList = paymentTransMapper.selectByExample(example);
            if (CollectionUtil.isEmpty(paymentTransList)) {
                return;
            }
            List<PaymentTransInfo> paymentTransBoList = paymentTransList.stream().map(this::mapToPaymentTransBo).collect(Collectors.toList());
            for (PaymentTransInfo info : paymentTransBoList) {
                insertOrUpdateContract(info, false);
            }
        } catch (Exception ex) {
            log.error("updateByBizSerial,通过流水号进行更新异常", ex);
        }
    }
    /**
     * 插入或者更新数据
     *
     * @param paymentTransInfo 数据参数
     * @param needQueryDb 是否需要填充数据
     * @return 插入或者更新结果
     */
    @Override
    public void insertOrUpdateContract(PaymentTransInfo paymentTransInfo, boolean needQueryDb) {
        try {
            // 双写开关 因为更新场景下会去查库 要判断一下性能
            if (!paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.CONTRACT_NEW_TABLE_INSERT_UPDATE_GRAY_UID,paymentTransInfo.getUid())) {
                return;
            }
            // 更新场景下信息不全，需要回查一下补齐数据
            if (needQueryDb) {
                PaymentTrans paymentTrans = paymentTransMapper.selectByPrimaryKey(paymentTransInfo.getOrderNo());
                if (ObjectUtil.isEmpty(paymentTrans)) {
                    log.warn("insertOrUpdateContract进行数据同步时，未找到对应的原始信息");
                    return;
                }
                paymentTransInfo = mapToPaymentTransBo(paymentTrans);
            }

            // 如果是非成功态，不需要进行数据更新
            if (!TransType.SIGN_CONTRACT.name().equals(paymentTransInfo.getTransType()) || !TransResultStatus.SUCCESS.name().equals(paymentTransInfo.getResult())) {
                log.debug("insertOrUpdateContract 进行数据同步时，为非成功态，无需操作，orderNo:{}", paymentTransInfo.getOrderNo());
                return;
            }

            // uid channel
            if (StrUtil.isEmpty(paymentTransInfo.getUid()) || StrUtil.isEmpty(paymentTransInfo.getThirdPartyChannel())) {
                log.warn("insertOrUpdateContract 成功协议信息插入异常，无uid或者渠道");
                return;
            }
            // 通过 uid、card_no、channel 进行查询
            Condition<PaymentContractInfo> condition = new Condition<>(PaymentContractInfo.class);
            condition.and().andEqual(PaymentContractInfo::getUid, paymentTransInfo.getUid())
                    .andEqual(PaymentContractInfo::getChannel, paymentTransInfo.getThirdPartyChannel());
            // 部分渠道下没有卡号，比如微信或者支付宝
            if (StrUtil.isNotEmpty(paymentTransInfo.getCardNo())) {
                condition.and().andEqual(PaymentContractInfo::getCardNo, paymentTransInfo.getCardNo());
            }
            // 按更新时间排序
            List<PaymentContractInfo> paymentContractInfos = paymentContractInfoMapper.findAllByCondition(condition);
            PaymentContractInfo paymentContractInfo = contractInfoConverter.convertToPaymentContractInfo(paymentTransInfo);
            // 如果没有相关的签约信息，插入
            if (CollectionUtil.isEmpty(paymentContractInfos)) {
                paymentContractInfoMapper.save(paymentContractInfo);
            } else {
                if (paymentContractInfos.size() > 1) {
                    paymentContractInfos = paymentContractInfos.stream().sorted(Comparator.comparing(PaymentContractInfo::getCreatedAt).reversed()).collect(Collectors.toList());
                    log.warn("insertOrUpdateContract支付签约新表存在数据重复，数据id为{}", paymentContractInfos.get(0).getId());
                }
                PaymentContractInfo updatePo = paymentContractInfos.get(0);
                paymentContractInfo.setId(updatePo.getId());
                paymentContractInfoMapper.updateByPrimaryKey(paymentContractInfo);
            }
        } catch (Exception e) {
            log.error("insertOrUpdateContract error", e);
        }
    }

    /**
     * 批量插入
     *
     * @param paymentTransList 批量插入的 PaymentTrans
     * @return 插入的行数
     */
    @Override
    public int batchInsert(List<PaymentTrans> paymentTransList) {
        try {
            List<PaymentTransInfo> paymentTransInfos = paymentTransList.stream().map(this::mapToPaymentTransBo).collect(Collectors.toList());
            List<String> errorOrders = paymentTransInfos.stream()
                    .filter(paymentTransInfo -> paymentTransInfo.getExtend() == null || paymentTransInfo.getExtend().getSignContractNoLog() == null)
                    .map(PaymentTransInfo::getOrderNo).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(errorOrders)) {
                log.warn("batchInsert存在拓展信息为空的数据，数据列表为：{}", JSON.toJSONString(errorOrders));
            }

            paymentTransInfos = paymentTransInfos.stream()
                    .filter(paymentTransInfo -> paymentTransInfo.getExtend() != null && paymentTransInfo.getExtend().getSignContractNoLog() != null).collect(Collectors.toList());
            if(CollectionUtil.isEmpty(paymentTransInfos)){
                return 0;
            }

            List<PaymentContractInfo> paymentContractInfos = contractInfoConverter.convertToPaymentContractInfoList(paymentTransInfos);
            Hints<PaymentContractInfo> hints = new Hints<>();
            hints.ignoreNullValue(false);
            return paymentContractInfoMapper.saveAllByHints(paymentContractInfos, hints);
        } catch (Exception e) {
            log.error("交易协议批量保存异常，具体异常为", e);
        }
        return 0;
    }

}
