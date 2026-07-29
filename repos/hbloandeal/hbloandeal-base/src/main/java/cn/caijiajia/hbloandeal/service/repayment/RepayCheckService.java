package cn.caijiajia.hbloandeal.service.repayment;


import cn.caijiajia.hbloandeal.configuration.Configs;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Created by chencheng on 2018/3/19.
 */
@Service
@Slf4j
public class RepayCheckService {

    @Autowired
    private Configs configs;


    public boolean isOut(String bank){
        return bank != null && configs.getCardCallBankgatewaybanks() != null && configs.getCardCallBankgatewaybanks().contains(bank);
    }
}
