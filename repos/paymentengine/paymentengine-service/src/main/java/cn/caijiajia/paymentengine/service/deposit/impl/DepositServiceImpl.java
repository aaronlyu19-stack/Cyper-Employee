package cn.caijiajia.paymentengine.service.deposit.impl;

import cn.caijiajia.paymentengine.common.enums.DepositTypeEnum;
import cn.caijiajia.paymentengine.common.enums.PCConstant;
import cn.caijiajia.paymentengine.domain.bo.deposit.CorporateBatchDataBo;
import cn.caijiajia.paymentengine.domain.bo.deposit.DepositTradeBo;
import cn.caijiajia.paymentengine.domain.dto.deposit.DepositInput;
import cn.caijiajia.paymentengine.domain.dto.deposit.DepositOutput;
import cn.caijiajia.paymentengine.domain.dto.deposit.DepositResultInput;
import cn.caijiajia.paymentengine.repository.manager.IDepositTradeRepository;
import cn.caijiajia.paymentengine.service.base.DepositResolverFactory;
import cn.caijiajia.paymentengine.service.common.PCFunctions;
import cn.caijiajia.paymentengine.service.deposit.IDepositResolver;
import cn.caijiajia.paymentengine.service.deposit.IDepositService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * @program paymentcore-parent
 * @description:
 * @author: moruihai
 * @create: 2019/04/15 11:23
 */
@Service
@Slf4j
public class DepositServiceImpl implements IDepositService {

    @Autowired
    private DepositResolverFactory depositResolverFactory;

    @Autowired
    private IDepositTradeRepository depositTradeRepository;

    @Autowired
    private PCFunctions pcFunctions;

    @Override
    public DepositOutput submitDeposit(DepositInput depositInput) {
        //幂等
        DepositTradeBo depositTradeBo = queryByApplyNoOrBizserial("", depositInput.getBizSerial());
        if (!Objects.isNull(depositTradeBo)) {
            return buildDepositResultOutput(depositTradeBo);
        }
        IDepositResolver resolver = depositResolverFactory.getDepositResolver(depositInput.getDepositType().name());
        return resolver.submit(depositInput);
    }

    @Override
    public DepositOutput queryDepositResult(DepositResultInput resultInput) {
        return buildDepositResultOutput(queryByApplyNoOrBizserial("", resultInput.getBizSerial()));
    }

    @Override
    public void handleCorporatePayCollectData() {
        List<CorporateBatchDataBo> list = pcFunctions.getUnDepositedDataList();
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        for (CorporateBatchDataBo batchDataBo : list) {
            DepositInput depositInput = new DepositInput();
            BeanUtils.copyProperties(batchDataBo, depositInput);
            depositInput.setUid(PCConstant.DEFAULT_UID);
            depositInput.setDepositType(DepositTypeEnum.BY_SETTLEMENT_COLLECT);
            depositInput.setRequestSource(PCConstant.CORPORATE_COLLECT_PAY_REQUEST_SOURCE);
            depositInput.setDepositRemark(batchDataBo.getId().toString());
            DepositTradeBo depositTradeBo = queryByApplyNoOrBizserial("", depositInput.getBizSerial());
            if (!Objects.isNull(depositTradeBo)) {
                log.warn("批量打款数据已经存在 {}", depositTradeBo.getBizSerial());
                return;
            }
            IDepositResolver resolver = depositResolverFactory.getDepositResolver(depositInput.getDepositType().name());
            resolver.submit(depositInput);
        }

    }

    private DepositTradeBo queryByApplyNoOrBizserial(String applyNo, String bizSerial) {
        return depositTradeRepository.selectByApplyNoOrBizSerial(applyNo, bizSerial);
    }

    private DepositOutput buildDepositResultOutput(DepositTradeBo depositTradeBo) {
        if (Objects.isNull(depositTradeBo)) {
            return null;
        }
        return DepositOutput.builder()
                .applyNo(depositTradeBo.getApplyNo())
                .handleStatus(depositTradeBo.getHandleStatus())
                .handleDesc(depositTradeBo.getHandleDesc()).build();
    }
}
