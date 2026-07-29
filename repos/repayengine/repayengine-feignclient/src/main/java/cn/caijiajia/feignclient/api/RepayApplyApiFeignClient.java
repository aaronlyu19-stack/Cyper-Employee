package cn.caijiajia.feignclient.api;

import cn.caijiajia.repayengine.common.api.constant.ServiceConstant;
import cn.caijiajia.repayengine.common.api.req.RepaySubmitReq;
import cn.caijiajia.repayengine.common.api.req.RepayTrialApiReq;
import cn.caijiajia.repayengine.common.api.req.SynRepaySubmitReq;
import cn.caijiajia.repayengine.common.api.resp.RepayResultResp;
import cn.caijiajia.repayengine.common.api.resp.RepaySubmitResp;
import cn.caijiajia.repayengine.common.api.resp.RepayTrialApiResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;

/**
 * 小贷主体还款流程
 * @description: 还款
 * @author: wuqingwu
 * @create: 2024/09/09 10:01
 */
@FeignClient(value = ServiceConstant.SERVICE_NAME, path = ServiceConstant.ROOT_URL)
public interface RepayApplyApiFeignClient {

    /**
     * 还款试算
     * @param repayTrialApiReq 试算请求对象
     * @return 试算结果
     */
    @ApiOperation("还款试算")
    @PostMapping(value = "/trial/repayTrial")
    RepayTrialApiResp repayTrialV3(@Valid @RequestBody RepayTrialApiReq repayTrialApiReq);

    /**
     * 还款申请统一提交入口
     * @param req 请求对象
     * @return 请求结果
     */
    @ApiOperation("还款申请统一提交入口")
    @PostMapping(value = "/repay/applySubmit")
    RepaySubmitResp repayApplySubmit(@Valid @RequestBody RepaySubmitReq req);

    /**
     * 还款申请结果查询
     * @param bizSerial 请求流水号
     * @return 还款结果
     */
    @ApiOperation("还款申请结果查询")
    @GetMapping(value = "/repay/applyResult")
    RepayResultResp applyResult(@Valid @NotBlank(message="流水号不能为空") @RequestParam(value = "bizSerial",required = true) String bizSerial);

    /**
     * 还款同步提交接口
     * @param req 请求对象
     * @return 响应对象
     */
    @ApiOperation("还款同步提交入口")
    @PostMapping(value = "/repay/synApplySubmit")
    RepaySubmitResp synApplySubmit(@Valid @RequestBody SynRepaySubmitReq req);


}
