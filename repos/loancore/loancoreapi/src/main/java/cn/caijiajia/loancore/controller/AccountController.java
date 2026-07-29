package cn.caijiajia.loancore.controller;

import cn.caijiajia.loancore.common.req.AccountOpenReq;
import cn.caijiajia.loancore.common.resp.AccountOpenResp;
import cn.caijiajia.loancore.component.service.AccountService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * <pre>
 * 信贷账户相关接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/13
 */
@Api(value = "信贷账户")
@RestController
public class AccountController {

    @Autowired
    private AccountService accountService;

    /**
     * 信贷账户开户
     *
     * @param req req
     * @return AccountOpenResp
     */
    @ApiOperation(value = "信贷账户开户")
    @PostMapping(value = "/open/account", produces = "application/json;charset=UTF-8")
    public AccountOpenResp openAccount(@Valid @RequestBody AccountOpenReq req) {
        return accountService.openAccount(req);
    }

}
