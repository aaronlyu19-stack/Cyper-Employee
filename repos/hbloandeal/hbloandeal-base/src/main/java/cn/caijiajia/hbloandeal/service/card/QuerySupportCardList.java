package cn.caijiajia.hbloandeal.service.card;

import cn.caijiajia.hbloandeal.delegator.PaymentFeignClient;
import cn.caijiajia.hbloandeal.service.memoization.AbstractMemoizationService;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuerySupportCardList extends AbstractMemoizationService<QuerySupportCardList.Req, List<String>> {

    @Autowired
    private PaymentFeignClient paymentFeignClient;

    @Override
    protected List<String> calculation(Req param) {
        List<String> bankList = paymentFeignClient.getChannelSupportBankNameList();
        return bankList == null ? Lists.newArrayList() : bankList;
    }

    public static class Req {
    }
}
