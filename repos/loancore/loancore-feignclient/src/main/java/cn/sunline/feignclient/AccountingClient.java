package cn.sunline.feignclient;

import cn.sunline.cls.own.service.api.tfb.proto.AccountingApplyReq;
import cn.sunline.cls.own.service.api.tfb.proto.AccountingApplyResp;
import cn.sunline.cls.own.service.api.tfb.proto.AccountingCancelReq;
import cn.sunline.cls.own.service.api.tfb.proto.AccountingCancelResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 账务相关接口控制器
 * @author wangtaotao
 */
@FeignClient(name = "loancore")
public interface AccountingClient {

    /**
     * 账务申请锁单
     *
     * @param req 账务申请锁单请求体
     * @return 账务申请锁单响应体
     */
    @ResponseBody
    @RequestMapping(value = "/loancore/accounting/apply", method = RequestMethod.POST)
    AccountingApplyResp apply(@RequestBody AccountingApplyReq req);

    /**
     * 账务申请解锁
     *
     * @param req 账务申请解锁请求体
     * @return 账务申请解锁响应体
     */
    @ResponseBody
    @RequestMapping(value = "/loancore/accounting/cancel", method = RequestMethod.POST)
    AccountingCancelResp cancel(@RequestBody AccountingCancelReq req);
}
