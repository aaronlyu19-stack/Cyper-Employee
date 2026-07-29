package cn.caijiajia.paymentengine.feign;

import cn.caijiajia.accountbalance.common.req.UpdateAvailableBalanceReq;
import cn.caijiajia.accountbalance.common.resp.BalanceResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

@FeignClient(value = "accountbalance",path = "/accountbalance")
public interface AccountBalanceFeignDelegator {

    @RequestMapping(value = "/confirmWithdrawBalance/{transSerial}", method = RequestMethod.PUT)
    void confirmWithdrawBalance(@PathVariable("transSerial") String transSerial);

    @RequestMapping(value = "/cancelWithdrawBalance/{transSerial}", method = RequestMethod.DELETE)
    void cancelWithdrawBalance(@PathVariable("transSerial") String transSerial);

    @RequestMapping(value = "/{accountNo}/tryWithdrawBalance", method = RequestMethod.POST)
    BalanceResp tryWithdrawBalance(@PathVariable("accountNo") String accountNo,
                                   @RequestBody UpdateAvailableBalanceReq req);

    @RequestMapping(value = "/{accountNo}/tryUpdateAvailableLimit", method = RequestMethod.POST)
    BalanceResp tryLoan(@PathVariable("accountNo") String accountNo, @RequestBody UpdateAvailableBalanceReq req);

    @RequestMapping(value = "/confirmUpdateAvailableLimit/{transSerial}", method = RequestMethod.PUT)
    void confirmDeductBalance(@PathVariable("transSerial") String transSerial);

    @RequestMapping(value = "/cancelUpdateAvailableLimit/{transSerial}", method = RequestMethod.DELETE)
    void cancelDeductBalance(@PathVariable("transSerial") String transSerial);

}
