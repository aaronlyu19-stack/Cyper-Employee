package cn.caijiajia.repayfront.feignclient;

import cn.caijiajia.repayfront.common.req.*;
import cn.caijiajia.repayfront.common.resp.*;
import cn.caijiajia.repayfront.common.resp.repaytool.RepayToolCheckResp;
import cn.caijiajia.repayfront.common.resp.repaytool.RepayToolCheckV2Resp;
import cn.caijiajia.tradecommon.logmonitor.base.LogAopSlice;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

@FeignClient(name = "repayfront", path = "/repayfront")
public interface RepayFrontFeignClient {

    /**
     * 还款订单置灰
     */
    @PostMapping("/repayOrder/gray")
    RepayOrderGrayResp repayGray(@Valid @RequestBody RepayOrderGrayReq repayOrderGrayReq);

    /**
     * 按模式还款置灰
     */
    @PostMapping("/repayOrder/mode/gray")
    RepayOrderGrayResp repayGrayModeCheck(@Valid @RequestBody RepayOrderModeGrayReq repayOrderModeGrayReq);

    /**
     * 还款提交检查
     */
    @PostMapping("/repaySubmit/check")
    RepaymentCheckResp repayCheck(@Valid @RequestBody RepaymentCheckReq repaymentCheckReq);

    /**
     * 账期制还款提交检查
     */
    @PostMapping("/repaySubmit/bill/check")
    RepayBillCheckResp repayBillCheck(@RequestBody @Valid RepayBillCheckReq repayBillCheckReq);

    /**
     * 还款提交检查-v2
     */
    @PostMapping("/repaySubmit/check/v2")
    RepaymentCheckResp repayCheckV2_0_0(@Valid @RequestBody RepaymentCheckReq repaymentCheckReq);

    /**
     * 还款检查配置信息
     */
    @PostMapping("/repayOrder/config")
    RepayOrderConfResp repayConfig(@Valid @RequestBody RepayOrderConfReq repayOrderConfReq);

    /**
     * 还款工具检查
     */
    @PostMapping("/repayTool/check")
    RepayToolCheckResp repayToolCheck(@RequestBody @Valid RepayToolCheckReq repayToolCheckReq);

    /**
     * 还款工具检查v2
     */
    @PostMapping("/repayTool/check/v2")
    RepayToolCheckV2Resp repayToolCheckV2(@RequestBody @Valid RepayToolCheckV2Req repayToolCheckv2Req);

    /**
     * 还款规则配置信息
     */
    @PostMapping("/repayRule/config")
    public RepayRuleConfResp repayRuleConfig(@RequestBody @Valid RepayRuleConfReq repayRuleConfReq);

    /**
     * 还款结清展示检查
     */
    @PostMapping("/settleShow/check")
    public SettleShowCheckResp settleShowCheck(@RequestBody @Valid SettleShowCheckReq settleShowCheckReq);
}
