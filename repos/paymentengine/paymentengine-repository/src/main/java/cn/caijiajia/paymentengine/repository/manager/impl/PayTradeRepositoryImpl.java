package cn.caijiajia.paymentengine.repository.manager.impl;

import cn.caijiajia.paymentengine.common.constant.PaymentengineConstant;
import cn.caijiajia.paymentengine.common.enums.ErrorRspCode;
import cn.caijiajia.paymentengine.common.enums.PayTradeHandleStatus;
import cn.caijiajia.paymentengine.domain.bo.pay.PayTradeBo;
import cn.caijiajia.paymentengine.repository.dto.TPayTrade;
import cn.caijiajia.paymentengine.repository.dto.TPayTradeExample;
import cn.caijiajia.paymentengine.repository.manager.IPayTradeRepository;
import cn.caijiajia.paymentengine.repository.master.TPayTradeMapper;
import cn.caijiajia.tradecommon.tradeutil.Args;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @author wuxiaoxing
 * @create 2019-01-30 15:55
 */
@Service
@Slf4j
public class PayTradeRepositoryImpl implements IPayTradeRepository {

    @Autowired
    private TPayTradeMapper payTradeMapper;

    @Override
    public PayTradeBo getByPayTradeNoOrBizSerial(String bizSerial, String payTradeNo) {
        TPayTradeExample payTradeExample = new TPayTradeExample();
        if (StringUtils.isNotBlank(bizSerial)) {
            payTradeExample.createCriteria().andBizSerialEqualTo(bizSerial);
        } else {
            payTradeExample.createCriteria().andPayTradeNoEqualTo(payTradeNo);
        }
        List<TPayTrade> list = payTradeMapper.selectByExample(payTradeExample);
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        TPayTrade payTrade = list.get(0);
        PayTradeBo payTradeBo = new PayTradeBo();
        BeanUtils.copyProperties(payTrade, payTradeBo);
        payTradeBo.setHandleStatus(PayTradeHandleStatus.valueOf(payTrade.getHandleStatus()));
        return payTradeBo;
    }

    @Override
    public void updateHandleStatus(String payTradeNo, PayTradeHandleStatus payTradeHandleStatus, String handleDesc, String backendBizNo, String payDigest) {
        Args.notNull(payTradeNo, "payTradeNo");
        Args.notNull(payTradeHandleStatus, "payTradeHandleStatus");
        TPayTradeExample payTradeExample = new TPayTradeExample();
        payTradeExample.createCriteria().andPayTradeNoEqualTo(payTradeNo);
        List<TPayTrade> list = payTradeMapper.selectByExample(payTradeExample);
        if (CollectionUtils.isEmpty(list)) {
            log.warn("实体" + payTradeNo + "不存在，忽略。");
            return;
        }
        TPayTrade payTrade = list.get(0);
        payTrade.setHandleStatus(payTradeHandleStatus.name());
        payTrade.setUpdatedBy(PaymentengineConstant.SYSTEM_NAME);
        payTrade.setHandleDesc(StringUtils.isBlank(handleDesc) ? "" : StringUtils.left(handleDesc, 128));
        if (StringUtils.isNotBlank(backendBizNo)) {
            payTrade.setBackendBizNo(backendBizNo);
        }
        if (PayTradeHandleStatus.isProcessing(payTradeHandleStatus)) {
            payTrade.setHandleTime(new Date());
        }
        if (StringUtils.isNotBlank(payDigest)) {
            payTrade.setPayDigest(payDigest);
        }
        payTradeExample = new TPayTradeExample();
        payTradeExample.createCriteria().andIdEqualTo(payTrade.getId()).andEditionEqualTo(payTrade.getEdition());
        payTradeMapper.updateByExampleSelective(payTrade, payTradeExample);
    }

    @Override
    public String insert(PayTradeBo payTradeBo) {
        Args.notNull(payTradeBo, "payTradeBo");
        TPayTrade payTrade = new TPayTrade();
        BeanUtils.copyProperties(payTradeBo, payTrade);
        payTrade.setCreatedAt(new Date());
        payTrade.setCreatedBy(PaymentengineConstant.SYSTEM_NAME);
        try {
            payTradeMapper.insertSelective(payTrade);
        } catch (DuplicateKeyException e) {
            throw ExceptionUtils.newClientException(ErrorRspCode.ILLEGAL_DUPLICATE_KEY, "payTradeNo:" + payTrade.getPayTradeNo() + "," + e.getMessage());
        }
        return payTrade.getPayTradeNo();
    }
}
