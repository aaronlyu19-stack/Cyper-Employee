package cn.caijiajia.accountingoperation.converter;

import cn.caijiajia.accountingoperation.common.resp.IncomeTradeResp;
import cn.caijiajia.accountingoperation.common.resp.repayreverse.RepayReverseAccountTradResp;
import cn.caijiajia.accountingoperation.delegator.LoanFeignDelegator;
import cn.caijiajia.feignclient.LoanCustomerFeignClient;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.loan.common.resp.repayreverse.AccountTradeResp;
import cn.caijiajia.loan.proxy.LoanCustomerFeignClientProxy;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TradeTypeEnum;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.EnumUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Name: AccountTradeRespConverter<br>
 * Date: 2018/5/11<br>
 * Time: 下午6:10<br>
 *
 * @author yaocheng
 */
@Slf4j
@Component
public class AccountTradeRespConverter extends AbstractIncomeTradeRespConverter<RepayReverseAccountTradResp> {

    @Autowired
    private LoanFeignDelegator loanFeignDelegator;

    @Autowired
    private LoanCustomerFeignClient loanCustomerFeignClient;
    @Autowired
    private LoanCustomerFeignClientProxy loanCustomerFeignClientProxy;

    public static Map<String, String> getTradeNameMapping() {
        TradeTypeEnum[] values = TradeTypeEnum.values();
        Map<String, String> map = Maps.newHashMapWithExpectedSize(values.length);
        for (TradeTypeEnum tradeTypeEnum : values) {
            String tcCode = tradeTypeEnum.getTcCode();
            if (map.put(tcCode, tradeTypeEnum.getRemark()) != null) {
                log.info("duplicate tccode {}", tcCode);
            }
        }
        return map;
    }

    @Override
    protected void processMain(RepayReverseAccountTradResp it, IncomeTradeResp mainIncomeSerial) {
        super.processMain(it, mainIncomeSerial);

        final CustomerResp customer = loanCustomerFeignClientProxy.getCustomerByUid(it.getUid());
        if (customer != null) {
            // 只有主的需要显示姓名 sub 的点击进去不需要
            transferCustomerResp(customer, mainIncomeSerial);
        }
    }

    @Override
    protected void processSub(RepayReverseAccountTradResp it, IncomeTradeResp subTrade) {
        transferData(it, subTrade);
    }


    @Override
    protected String getTcCodeFrom(RepayReverseAccountTradResp it) {
        return it.getTcCode();
    }

    @Override
    protected String getUniqueKeyFrom(RepayReverseAccountTradResp it) {
        return it.getStagePlanNo() + it.getRsv2();
    }


    private static void transferCustomerResp(CustomerResp customerResp, IncomeTradeResp incomeTradeResp) {

        incomeTradeResp.setCustomerName(customerResp.getName());
        incomeTradeResp.setMobile(customerResp.getMobile());
        incomeTradeResp.setCustomerNo(customerResp.getCustomerNo());
    }

    private static void transferData(RepayReverseAccountTradResp accountTradeResp, IncomeTradeResp incomeTradeResp) {
        incomeTradeResp.setType(accountTradeResp.getType());
        incomeTradeResp.setRsv(accountTradeResp.getRsv1());
        incomeTradeResp.setBank(EnumUtils.getEnum(BankEnum.class, accountTradeResp.getFundSource()).getBankName());
        incomeTradeResp.setDirection(accountTradeResp.getDirection());
        incomeTradeResp.setIncomeDate(accountTradeResp.getCreatedAt());
        incomeTradeResp.setTradeDate(accountTradeResp.getCreatedAt());
        String tcCode = accountTradeResp.getTcCode();
        incomeTradeResp.setTcCode(tcCode);
        incomeTradeResp.setAmount(accountTradeResp.getAmount());
        incomeTradeResp.setStagePlanNo(accountTradeResp.getStagePlanNo());
        incomeTradeResp.setStageOrderNo(accountTradeResp.getStageOrderNo());
        incomeTradeResp.setDeductType(accountTradeResp.getDeductType());
        incomeTradeResp.setPayChannel(accountTradeResp.getPayChannel());
        incomeTradeResp.setStatus(accountTradeResp.getStatus());
        incomeTradeResp.setClearingStatus(accountTradeResp.getClearingStatus());
        incomeTradeResp.setIncomeSerial(accountTradeResp.getRsv2());
        incomeTradeResp.setAccountTradeId(accountTradeResp.getAccountTradeId());
        incomeTradeResp.setTradeType(TradeTypeEnum.valueOf(incomeTradeResp.getType()).getRemark());

    }


}
