package cn.caijiajia.hbloandeal.delegator;

import cn.caijiajia.bankgateway.common.bo.DefaultCardInfo;
import cn.caijiajia.bankgateway.common.bo.GetDefaultCard;
import cn.caijiajia.bankgateway.common.dto.bosc.BoscCrtAccountDto;
import cn.caijiajia.bankgateway.common.req.*;
import cn.caijiajia.bankgateway.common.resp.CanRepayResp;
import cn.caijiajia.bankgateway.common.resp.CreditAccountResp;
import cn.caijiajia.bankgateway.common.resp.OpenAcctResp;
import cn.caijiajia.bankgateway.common.resp.QuerySupportBankResp;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "bankgateway", path = "/bankgateway")
public interface BankGatewayFeignClient {

    /**
     * 获取额度信息
     *
     * @param req
     * @return
     */
    @GetMapping("/getCreditAccountInfo")
    CreditAccountResp getCreditAccountInfo(@SpringQueryMap CreditAccountReq req);

    /**
     * 开户
     *
     * @param openAcctReq
     * @return
     */
    @PostMapping("/openAcct")
    OpenAcctResp openAcct(@RequestBody OpenAcctReq openAcctReq);

    /**
     * 获取默认卡信息
     *
     * @param getDefaultCard
     * @return
     */
    @GetMapping("/getDefaultCard")
    DefaultCardInfo getDefaultCard(@SpringQueryMap GetDefaultCard getDefaultCard);

    /**
     * 查询支持的银行卡
     *
     * @param querySupportBankReq
     * @return
     */
    @PostMapping("/querySupportBank")
    QuerySupportBankResp querySupportBank(@RequestBody QuerySupportBankReq querySupportBankReq);

    /**
     * @param req
     * @return
     */
    @PostMapping("/getStageOrder")
    BankStageOrderBo getStageOrder(@RequestBody GetStageOrderReq req);

    @PostMapping("/canRepay")
    CanRepayResp canEarlySettle(@RequestBody CanRepayReq req);

    @GetMapping("/bosc/getBoscCrtAccount/{uid}")
    BoscCrtAccountDto getBoscCrtAccount(@PathVariable("uid") String uid);
}
