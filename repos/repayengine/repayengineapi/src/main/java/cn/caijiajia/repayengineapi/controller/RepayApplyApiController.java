package cn.caijiajia.repayengineapi.controller;

import cn.caijiajia.repayengine.common.api.req.RepaySubmitReq;
import cn.caijiajia.repayengine.common.api.req.SynRepaySubmitReq;
import cn.caijiajia.repayengine.common.api.resp.RepayResultResp;
import cn.caijiajia.repayengine.common.api.resp.RepaySubmitResp;
import cn.caijiajia.repayengineapi.api.RepayApplyApiService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;

/**
 * 还款申请操作
 * @description: 还款申请操作
 * @author: wuqingwu
 * @create: 2024/09/05 10:42
 */
@Slf4j
@RestController
@RequestMapping("/repay")
@Api("还款申请相关操作")
@Validated
public class RepayApplyApiController {

    @Autowired
    private RepayApplyApiService repayApplyApiService;

    /**
     * 还款提交
     * @param req 请求对象
     * @return 响应对象
     */
    @ApiOperation("还款申请统一提交入口")
    @PostMapping(value = "/applySubmit")
    public RepaySubmitResp repayApplySubmit(@Valid @RequestBody RepaySubmitReq req) {
        return repayApplyApiService.repayApplySubmit(req);
    }

    /**
     * 还款同步提交接口
     * @param req 请求对象
     * @return 响应对象
     */
    @ApiOperation("还款同步提交入口")
    @PostMapping(value = "/synApplySubmit")
    public RepaySubmitResp synApplySubmit(@Valid @RequestBody SynRepaySubmitReq req) {
        return repayApplyApiService.synApplySubmit(req);
    }

    /**
     * 还款结果查询
     * @param bizSerial 流水号
     * @return 响应对象
     */
    @ApiOperation("还款申请结果查询")
    @GetMapping(value = "/applyResult")
    public RepayResultResp applyResult(@Valid @NotBlank(message="流水号不能为空") @RequestParam(value = "bizSerial") String bizSerial) {
        return repayApplyApiService.applyResult(bizSerial);
    }
}
