package cn.caijiajia.hbloandeal.consumer;

import cn.caijiajia.hbloandeal.service.SupplementLoanService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@Slf4j
public class LoanSupplementConsumer {

    private final SupplementLoanService supplementLoanService;

    public LoanSupplementConsumer(SupplementLoanService supplementLoanService) {
        this.supplementLoanService = supplementLoanService;
    }

    public void loanSupplementComplete(@Payload Map<String, String> params) {
        log.info("收到贷中补件完成通知消息：{}", JSON.toJSONString(params));
        supplementLoanService.recieveSupplementLoanInfo(params);
    }
}
