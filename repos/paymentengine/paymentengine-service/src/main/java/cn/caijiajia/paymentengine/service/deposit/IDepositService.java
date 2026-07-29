package cn.caijiajia.paymentengine.service.deposit;


import cn.caijiajia.paymentengine.domain.dto.deposit.DepositInput;
import cn.caijiajia.paymentengine.domain.dto.deposit.DepositOutput;
import cn.caijiajia.paymentengine.domain.dto.deposit.DepositResultInput;

/**
 * @program paymentcore-parent
 * @description:
 * @author: moruihai
 * @create: 2019/04/15 11:20
 */
public interface IDepositService {
    /**
     * 提交打款
     *
     * @param depositInput
     * @return
     */
    DepositOutput submitDeposit(DepositInput depositInput);

    /**
     * 打款结果查询
     *
     * @param resultInput
     * @return
     */
    DepositOutput queryDepositResult(DepositResultInput resultInput);

    /**
     * 拉取待处理数据
     */
    void handleCorporatePayCollectData();

}
