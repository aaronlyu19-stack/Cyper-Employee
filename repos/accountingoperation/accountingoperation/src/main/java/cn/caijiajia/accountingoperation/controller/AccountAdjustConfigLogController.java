package cn.caijiajia.accountingoperation.controller;

import cn.caijiajia.accountingoperation.common.bo.repayreserve.RepayReverseAdjustLogResp;
import cn.caijiajia.accountingoperation.common.req.accountadjust.AccountAdjustConfigLogReq;
import cn.caijiajia.accountingoperation.service.accountadjust.AdjustConfigOperationService;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 调账规则操作日志Controller
 * create by fuxiaofei
 * at 2021/9/9 10:29 上午
 */
@Api(basePath = "/reserveConfigLog", description = "调账规则操作日志相关接口")
@RestController
@RequestMapping("/reserveConfigLog")
public class AccountAdjustConfigLogController {

    @Autowired
    private AdjustConfigOperationService adjustConfigOperationService;

    // 日志查询
    @PostMapping(value = "/query")
    public RepayReverseAdjustLogResp queryReserveConfigLog(@RequestBody @Valid AccountAdjustConfigLogReq logReq) {
        // 调账规则日志相关接口（调账规则完善操作日志）
        return adjustConfigOperationService.query(logReq);
    }

}
