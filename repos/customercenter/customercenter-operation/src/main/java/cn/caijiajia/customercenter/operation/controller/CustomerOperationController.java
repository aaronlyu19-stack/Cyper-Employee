package cn.caijiajia.customercenter.operation.controller;

import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.util.ResponseUtil;
import cn.caijiajia.customercenter.operation.service.CustomerCloseOperationService;
import cn.caijiajia.customercenter.operation.service.CustomerCloseService;
import cn.caijiajia.customeroperation.common.req.CustomerCloseReq;
import cn.caijiajia.customeroperation.common.resp.CustomerCloseAuditReport;
import cn.caijiajia.customeroperation.common.resp.CustomerCloseCheckResult;
import cn.caijiajia.customeroperation.common.resp.CustomerCloseResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * 功能描述：客户管理类API
 * 如：客户注销，客户注销校验等
 *
 * @author 刘豪
 * @date 2024/5/24 10:26
 */
@Api(tags = "【运营系统】客户注销管理类接口")
@RequestMapping("/operation")
@RestController
public class CustomerOperationController {

    @Resource
    private CustomerCloseService customerCloseService;

    @GetMapping("/close-check/{uid}")
    @ApiOperation("客户注销校验接口")
    public ResponseData<CustomerCloseCheckResult> checkCloseCustomer(@PathVariable String uid) {
        return ResponseUtil.success(customerCloseService.checkCloseCustomer(uid));
    }

    @PostMapping("/close/{uid}")
    @ApiOperation("客户注销执行接口")
    public ResponseData<CustomerCloseResp> closeCustomer(@PathVariable String uid) {
        return ResponseUtil.success(customerCloseService.closeCustomer(uid));
    }

}
