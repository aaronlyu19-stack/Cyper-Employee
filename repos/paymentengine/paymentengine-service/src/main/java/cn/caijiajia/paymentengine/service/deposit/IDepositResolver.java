package cn.caijiajia.paymentengine.service.deposit;


import cn.caijiajia.paymentengine.domain.bo.deposit.DepositExtFieldBo;
import cn.caijiajia.paymentengine.domain.bo.deposit.DepositProcessRespBo;
import cn.caijiajia.paymentengine.domain.bo.deposit.DepositQueryPayRespBo;
import cn.caijiajia.paymentengine.domain.bo.deposit.DepositTradeBo;
import cn.caijiajia.paymentengine.domain.dto.deposit.DepositInput;
import cn.caijiajia.paymentengine.domain.dto.deposit.DepositOutput;

public interface IDepositResolver {

    DepositProcessRespBo process(DepositTradeBo depositTradeBo);

    DepositExtFieldBo preDeposit(DepositTradeBo depositTradeBo);

    DepositExtFieldBo afterDeposit(DepositTradeBo depositTradeBo, DepositExtFieldBo depositExtFieldBo);

    DepositOutput submit(DepositInput depositInput);

    DepositQueryPayRespBo getDepositResult(DepositTradeBo depositTradeBo);
}
