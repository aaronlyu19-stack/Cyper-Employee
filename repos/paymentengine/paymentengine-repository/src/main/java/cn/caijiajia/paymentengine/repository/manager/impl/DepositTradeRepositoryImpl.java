package cn.caijiajia.paymentengine.repository.manager.impl;

import cn.caijiajia.paymentengine.common.constant.PaymentengineConstant;
import cn.caijiajia.paymentengine.common.enums.ErrorRspCode;
import cn.caijiajia.paymentengine.domain.bo.deposit.DepositTradeBo;
import cn.caijiajia.paymentengine.repository.dto.TCorporateDepositApply;
import cn.caijiajia.paymentengine.repository.dto.TCorporateDepositApplyExample;
import cn.caijiajia.paymentengine.repository.manager.IDepositTradeRepository;
import cn.caijiajia.paymentengine.repository.master.TCorporateDepositApplyMapper;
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
 * @program paymentcore-parent
 * @description:
 * @author: moruihai
 * @create: 2019/04/15 15:12
 */
@Service
@Slf4j
public class DepositTradeRepositoryImpl implements IDepositTradeRepository {

    @Autowired
    private TCorporateDepositApplyMapper corporateDepositApplyMapper;

    @Override
    public String insert(DepositTradeBo depositTradeBo) {
        Args.notNull(depositTradeBo, "depositTradeBo");
        TCorporateDepositApply depositApply = new TCorporateDepositApply();
        BeanUtils.copyProperties(depositTradeBo, depositApply);
        depositApply.setCreatedAt(new Date());
        depositApply.setCreatedBy(PaymentengineConstant.SYSTEM_NAME);
        try {
            corporateDepositApplyMapper.insertSelective(depositApply);
        } catch (DuplicateKeyException e) {
            throw ExceptionUtils.newClientException(ErrorRspCode.ILLEGAL_DUPLICATE_KEY, "bizSerial:" + depositApply.getBizSerial() + "," + e.getMessage());
        }
        return depositApply.getApplyNo();

    }

    @Override
    public DepositTradeBo selectByApplyNoOrBizSerial(String applyNo, String bizSerial) {
        TCorporateDepositApplyExample corporateDepositApplyExample = new TCorporateDepositApplyExample();
        if (!StringUtils.isEmpty(applyNo)) {
            corporateDepositApplyExample.createCriteria().andApplyNoEqualTo(applyNo);
        } else {
            corporateDepositApplyExample.createCriteria().andBizSerialEqualTo(bizSerial);
        }
        List<TCorporateDepositApply> corporateDepositApplies = corporateDepositApplyMapper
                .selectByExample(corporateDepositApplyExample);
        if (CollectionUtils.isEmpty(corporateDepositApplies)) {
            return null;
        }
        TCorporateDepositApply corporateDepositApply = corporateDepositApplies.get(0);
        DepositTradeBo depositTradeBo = new DepositTradeBo();
        BeanUtils.copyProperties(corporateDepositApply, depositTradeBo);
        return depositTradeBo;
    }

    @Override
    public void updateHandleStatus(String applyNo, String handleStatus, String handleDesc, Date handleTime, String extField) {
        TCorporateDepositApplyExample corporateDepositApplyExample = new TCorporateDepositApplyExample();
        corporateDepositApplyExample.createCriteria().andApplyNoEqualTo(applyNo);
        List<TCorporateDepositApply> corporateDepositApplies = corporateDepositApplyMapper.selectByExample(corporateDepositApplyExample);
        if (CollectionUtils.isEmpty(corporateDepositApplies)) {
            log.warn("实体" + applyNo + "不存在，忽略。");
            return;
        }
        TCorporateDepositApply corporateDepositApply = corporateDepositApplies.get(0);
        corporateDepositApply.setHandleStatus(handleStatus);
        corporateDepositApply.setHandleDesc(StringUtils.isBlank(handleDesc) ? "" : StringUtils.left(handleDesc, 128));
        corporateDepositApply.setHandleTime(handleTime);
        corporateDepositApply.setUpdatedBy(PaymentengineConstant.SYSTEM_NAME);
        corporateDepositApply.setExtField(extField);
        corporateDepositApplyExample = new TCorporateDepositApplyExample();
        corporateDepositApplyExample.createCriteria().andIdEqualTo(corporateDepositApply.getId()).andEditionEqualTo(corporateDepositApply.getEdition());
        corporateDepositApplyMapper.updateByExampleSelective(corporateDepositApply, corporateDepositApplyExample);

    }
}
