package cn.caijiajia.paymentengine.service.resolver;

import cn.caijiajia.paymentengine.common.enums.DepositHandleSubStatusEnum;
import cn.caijiajia.paymentengine.domain.bo.deposit.DepositExtFieldBo;
import cn.caijiajia.paymentengine.domain.bo.deposit.DepositPayRespBo;
import cn.caijiajia.paymentengine.domain.bo.deposit.DepositTradeBo;
import cn.caijiajia.paymentengine.domain.bo.pay.PayTradeOutput;
import cn.caijiajia.paymentengine.service.base.AbstractCommonDepositResolver;
import cn.caijiajia.paymentengine.service.pay.IPayService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @program paymentcore-parent
 * @description:
 * @author: moruihai
 * @create: 2019/05/09 15:15
 */
@Service
@Slf4j
public class SettlementSubmitDepositResolver extends AbstractCommonDepositResolver {

    @Autowired
    private IPayService payService;

    @Override
    public DepositExtFieldBo preDeposit(DepositTradeBo depositTradeBo) {
        return buildPreNoticeResp(depositTradeBo, DepositHandleSubStatusEnum.PRDEPOSIT);
    }

    @Override
    public DepositExtFieldBo afterDeposit(DepositTradeBo depositTradeBo, DepositExtFieldBo depositExtFieldBo) {
        noticeSettlementDepositResult(depositTradeBo.getApplyNo());
        return DepositExtFieldBo.builder()
                .applyNo(depositTradeBo.getApplyNo())
                .subDepositStatus(DepositHandleSubStatusEnum.AFTERDEPOSIT.name()).build();
    }

    @Override
    public DepositPayRespBo pay(DepositTradeBo depositTradeBo) {
        //1.构建参数，2. 开始调用
        PayTradeOutput payTradeOutput = payService.submit(buildCorporateSettlementInput(depositTradeBo));
        return convertPayOutputToRespBo(payTradeOutput, depositTradeBo);
    }
}
