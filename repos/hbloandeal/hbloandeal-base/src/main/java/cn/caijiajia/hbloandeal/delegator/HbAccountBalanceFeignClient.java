package cn.caijiajia.hbloandeal.delegator;

import cn.caijiajia.accountbalance.common.req.GetBalanceReq;
import cn.caijiajia.accountbalance.common.resp.GetBalanceResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@FeignClient(name = "accountbalance", path = "/accountbalance")
public interface HbAccountBalanceFeignClient {

    /**
     * 账户查询
     *
     * @param req
     * @return
     */
    @GetMapping("/balances")
    List<GetBalanceResp> listBalances(@SpringQueryMap GetBalanceReq req);
}
