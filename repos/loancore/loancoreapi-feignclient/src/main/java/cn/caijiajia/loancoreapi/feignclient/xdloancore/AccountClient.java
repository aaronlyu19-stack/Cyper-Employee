package cn.caijiajia.loancoreapi.feignclient.xdloancore;

import cn.caijiajia.loancore.common.constant.ApplicationFeignName;
import cn.caijiajia.loancore.common.req.AccountOpenReq;
import cn.caijiajia.loancore.common.resp.AccountOpenResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

/**
 * 信贷账户
 *
 * @author wangtaotao
 */
@FeignClient(
        value = ApplicationFeignName.APPLICATION_FEIGN_NAME,
        path = "/" + ApplicationFeignName.APPLICATION_FEIGN_NAME
)
public interface AccountClient {

    /**
     * 开户
     *
     * @param req 开户请求
     * @return 开户结果
     */
    @RequestMapping(value = "/open/account", method = RequestMethod.POST)
    AccountOpenResp openAccount(@RequestBody AccountOpenReq req);
}
