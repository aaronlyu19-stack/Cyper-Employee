package cn.caijiajia.lendengine.client.delegator;

import cn.caijiajia.loan.common.req.loantrial.LendTrialReq;
import cn.caijiajia.loan.common.req.loantrial.LoanTrialReq;
import cn.caijiajia.loan.common.req.order.CancelFreezeLimitReq;
import cn.caijiajia.loan.common.req.order.ConfirmCreateOrderReq;
import cn.caijiajia.loan.common.req.order.CreateOrderReq;
import cn.caijiajia.loan.common.resp.account.AccountResp;
import cn.caijiajia.loan.common.resp.loantrial.LendTrialResp;
import cn.caijiajia.loan.common.resp.loantrial.LoanTrialResp;
import cn.caijiajia.loan.common.resp.order.CreateOrderResp;
import cn.caijiajia.loan.common.resp.order.StageOrderResp;
import cn.caijiajia.loanutil.bo.StagePlanBo;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Created by zengxiaojie on 2019/08/01.
 */
@FeignClient(value = "loan", path = "/loan")
public interface LoanDelegator {


    /**
     * 获取账户列表的接口方法
     *
     * @param params 请求参数，以键值对形式传递的查询条件
     * @return 返回账户列表的响应对象集合
     */
    @GetMapping("/accounts")
    List<AccountResp> getAccounts(@RequestParam Map<String, String> params);

    /**
     * 获取订单列表的接口方法
     *
     * @param params 包含查询参数的Map，用于过滤和排序订单
     * @return 返回一个包含订单信息的Map，其中键为String类型，值为Object类型
     */
    @GetMapping("/orders")
    Map<String, Object> getOrders(@RequestParam Map<String, String> params);

    /**
     * 确认创建订单并支付接口
     *
     * @param orderNo               订单号，通过路径变量传递
     * @param confirmCreateOrderDto 确认创建订单的请求参数，通过请求体传递
     * @return TransResultStatus 交易结果状态
     * @PutMapping 用于处理HTTP PUT请求，对应于更新操作
     */
    @PutMapping("/orders/{orderNo}/pay")
    TransResultStatus confirmCreateOrder(@PathVariable("orderNo") String orderNo, @RequestBody ConfirmCreateOrderReq confirmCreateOrderDto);

    /**
     * 取消冻结限额接口
     *
     * @param req 取消冻结限额请求参数，包含订单号等相关信息
     * @return 返回操作结果状态，包括成功或失败的状态码和描述信息
     */
    @PutMapping("/orders/cancelFreezeLimit")
    TransResultStatus cancelFreezeLimit(@RequestBody CancelFreezeLimitReq req);

    /**
     * 取消创建订单的接口方法
     * 通过HTTP DELETE请求映射到指定的URL路径
     *
     * @param creationSerial 订单创建序列号，作为路径变量
     * @param params         包含额外请求参数的Map集合
     * @return 返回操作结果状态 TransResultStatus
     */
    @DeleteMapping("/orders/{creationSerial}")
    TransResultStatus cancelCreateOrder(@PathVariable("creationSerial") String creationSerial, @RequestParam Map<String, String> params);

    /**
     * 根据订单号获取计划信息
     *
     * @param orderNo 订单号，用于查询对应的计划信息
     * @return 返回计划信息列表，包含各个阶段的计划详情
     */
    @GetMapping("/orders/getPlanInfo/{orderNo}")
    List<StagePlanBo> getPlanInfo(@PathVariable("orderNo") String orderNo);

    /**
     * 贷款试算接口
     * 用于根据请求参数计算贷款相关信息
     *
     * @param loanTrialReq 贷款试算请求参数，包含贷款金额、期限、利率等信息
     * @return LoanTrialResp 贷款试算结果响应，包含每月还款额、总利息等信息
     */
    @PostMapping(value = "/loanTrial")
    LoanTrialResp loanTrial(@RequestBody LoanTrialReq loanTrialReq);

    /**
     * 处理借阅试用请求的接口方法
     *
     * @param lendTrialReq 借阅试用请求参数，包含借阅试用的相关信息
     * @return LendTrialResp 借阅试用响应结果，包含处理后的借阅试用信息
     */
    @PostMapping(value = "/lendTrial")
    LendTrialResp lendTrial(@RequestBody LendTrialReq lendTrialReq);

    /**
     * 创建订单接口
     *
     * @param orderReq 请求体，包含创建订单所需的信息，类型为CreateOrderReq
     * @return CreateOrderResp 创建订单后的响应结果
     * @PostMapping("/orders") 表示这是一个HTTP POST请求，映射到"/orders"路径
     */
    @PostMapping("/orders")
    CreateOrderResp tryCreateOrder(@RequestBody CreateOrderReq orderReq);

    /**
     * 根据订单号获取阶段订单信息
     *
     * @param orderNo 订单号，作为路径变量
     * @return 返回阶段订单的响应对象 StageOrderResp
     */
    @GetMapping("/stageOrder/orderNo/{orderNo}")
    StageOrderResp getStageOrder(@PathVariable("orderNo") String orderNo);

}
