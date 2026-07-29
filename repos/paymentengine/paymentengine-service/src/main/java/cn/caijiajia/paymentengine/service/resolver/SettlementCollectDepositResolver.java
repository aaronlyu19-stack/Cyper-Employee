package cn.caijiajia.paymentengine.service.resolver;

import cn.caijiajia.paymentengine.common.enums.DepositHandleSubStatusEnum;
import cn.caijiajia.paymentengine.domain.bo.deposit.DepositExtFieldBo;
import cn.caijiajia.paymentengine.domain.bo.deposit.DepositPayRespBo;
import cn.caijiajia.paymentengine.domain.bo.deposit.DepositTradeBo;
import cn.caijiajia.paymentengine.domain.bo.pay.CorporatePayResultBo;
import cn.caijiajia.paymentengine.domain.bo.pay.PayTradeOutput;
import cn.caijiajia.paymentengine.service.base.AbstractCommonDepositResolver;
import cn.caijiajia.paymentengine.service.common.PCFunctions;
import cn.caijiajia.paymentengine.service.pay.IPayService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author moruihai
 * @create 2019/05/29 13:37
 */

@Service
@Slf4j
public class SettlementCollectDepositResolver extends AbstractCommonDepositResolver {

    @Autowired
    private IPayService payService;

    @Autowired
    private PCFunctions pcFunctions;

    @Override
    public DepositPayRespBo pay(DepositTradeBo depositTradeBo) {
        PayTradeOutput payTradeOutput = payService.submit(buildCorporateSettlementInput(depositTradeBo));
        return convertPayOutputToRespBo(payTradeOutput, depositTradeBo);
    }

    @Override
    public DepositExtFieldBo preDeposit(DepositTradeBo depositTradeBo) {
        //通知accountsettlement 更新为打款中
        boolean response = preNoticeSettlementDepositProcess(DepositHandleSubStatusEnum.ININT, depositTradeBo.getBizSerial());
        if (!response) {
            return buildPreNoticeResp(depositTradeBo, DepositHandleSubStatusEnum.ININT);
        }
        return buildPreNoticeResp(depositTradeBo, DepositHandleSubStatusEnum.PRDEPOSIT);
    }

    @Override
    public DepositExtFieldBo afterDeposit(DepositTradeBo depositTradeBo, DepositExtFieldBo depositExtFieldBo) {
        //通知accountsettlement 打款结果
        CorporatePayResultBo corporatePayResultBo = JSONObject.parseObject(depositExtFieldBo.getPayDigest(), CorporatePayResultBo.class);
        boolean response = afterNoticeSettlementDepositResult(depositExtFieldBo.getSubDepositStatus(), depositTradeBo.getBizSerial(), corporatePayResultBo.getThirdPartySerial());
        if (!response) {
            return buildDepositExtFieldBo(depositTradeBo.getApplyNo(), depositExtFieldBo.getSubDepositStatus());
        }
        return buildDepositExtFieldBo(depositTradeBo.getApplyNo(), DepositHandleSubStatusEnum.AFTERDEPOSIT.name());
    }

    private boolean preNoticeSettlementDepositProcess(DepositHandleSubStatusEnum subDepositStatus, String bizSerial) {
        return pcFunctions.noticeSettlementDepositResult(subDepositStatus.name(), bizSerial, null);
    }

    private boolean afterNoticeSettlementDepositResult(String subDepositStatus, String bizSerial, String thirdPartySerial) {
        return pcFunctions.noticeSettlementDepositResult(subDepositStatus, bizSerial, thirdPartySerial);
    }

    private DepositExtFieldBo buildDepositExtFieldBo(String applyNo, String subDepositStatus) {
        return DepositExtFieldBo.builder()
                .applyNo(applyNo)
                .subDepositStatus(subDepositStatus).build();

    }
}
