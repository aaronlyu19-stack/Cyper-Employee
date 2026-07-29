package cn.caijiajia.accountingoperation.feignclient;

import cn.caijiajia.accountingoperation.common.req.manualdeduction.*;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.enjoy.EnjoyQueryReq;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.enjoy.EnjoySubmitReq;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.enjoy.EnjoyTrailReq;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.*;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.enjoy.EnjoyQueryResp;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.enjoy.EnjoyTrailResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * @program: accountingoperation-parent
 * @description:人工扣款
 * @author: moruihai
 * @create: 2021-08-11 11:08
 **/

@FeignClient(name = "accountingoperation", path = "/accountingoperation")
public interface ManualDeductFeignClient {

    /**
     * 人工扣款-查询接口
     *
     * @param manualDeductInfoQueryReq
     * @return
     */
    @RequestMapping(value = "/manual_deduction/manualOrderQuery", method = RequestMethod.POST)
    ManualDeductInfoQueryResp manualOrderQuery(@RequestBody @Valid ManualDeductInfoQueryReq manualDeductInfoQueryReq);

    /**
     * 人工扣款-试算接口
     *
     * @param manualDeductionTrailReq
     * @return
     */
    @RequestMapping(value = "/manual_deduction/manualTrail", method = RequestMethod.POST)
    ManualDeductionTrailResp manualDeductTrail(@RequestBody ManualDeductionTrailReq manualDeductionTrailReq);

    /**
     * 人工扣款-Ares查询试算接口
     * @param manualDeductionAresTrailReq
     * @return
     */
    @PostMapping("/manual_deduction/manualDeductAresTrail")
    ManualDeductionAresTrailResp manualDeductAresTrail(@RequestBody @Valid ManualDeductionAresTrailReq manualDeductionAresTrailReq);

    /**
     * 人工扣款-Ares提交接口
     * @param manualDeductionAresSubmitReq
     * @return
     */
    @PostMapping("/manual_deduction/manualDeductAresSubmit")
    ManualDeductionAresSubmitResp manualDeductAresSubmit(@RequestBody @Valid ManualDeductionAresSubmitReq manualDeductionAresSubmitReq);

    /**
     * 人工扣款-提交接口
     *
     * @param manualDeductionSubmitReq
     * @return
     */
    @RequestMapping(value = "/manual_deduction/manualSubmit", method = RequestMethod.POST)
    ManualDeductionSubmitResp manualDeductSubmit(@RequestBody @Valid ManualDeductionSubmitReq manualDeductionSubmitReq);

    /**
     * 人工扣款-历史查询接口
     *
     * @param manualDeductionHisQueryReq
     * @return
     */
    @RequestMapping(value = "/manual_deduction/manualDeductHistory", method = RequestMethod.POST)
    ManualDeductionHisQueryResp manualDeductHistory(@RequestBody @Valid ManualDeductionHisQueryReq manualDeductionHisQueryReq);

    /**
     * 人工扣款-Ares历史查询接口
     *
     * @param manualDeductionAresHisQueryReq
     * @return
     */
    @PostMapping("/manual_deduction/manualDeductAresHistory")
    ManualDeductionHisQueryResp manualDeductAresHistory(@RequestBody @Valid ManualDeductionAresHisQueryReq manualDeductionAresHisQueryReq);

    /**
     * 批量订单扣款接口
     *
     * @param manualDeductionBatchReq
     * @return
     */
    @RequestMapping(value = "/manual_deduction/batchManualDeduct", method = RequestMethod.POST)
    ManualDeductionBatchResp batchManualDeduct(@RequestBody @Valid ManualDeductionBatchReq manualDeductionBatchReq);

    /**
     * 批量订单扣款接口v2
     *
     * @param manualDeductionBatchReqV2
     * @return
     */
    @ApiOperation("批量订单扣款接口")
    @RequestMapping(value = "/manual_deduction/batchManualDeductV2", method = RequestMethod.POST)
    ManualDeductionBatchResp batchManualDeductV2(@RequestBody @Valid ManualDeductionBatchReqV2 manualDeductionBatchReqV2);


    /**
     * 批量人工扣款查询
     * @param manualDeductionBatchQueryReq
     * @return
     */
    @PostMapping("/manual_deduction/manualDeductionBatchQuery")
    ManualDeductionBatchQueryResp manualDeductionBatchQuery(@RequestBody @Valid ManualDeductionBatchQueryReq manualDeductionBatchQueryReq);

    /**
     * 批量人工扣款明细查询
     * @param manualDeductionBatchQueryReq
     * @return
     */
    @PostMapping(value = "/manual_deduction/manualDeductionBatchInfoQuery")
    ManualDeductionBatchQueryInfoResp manualDeductionBatchInfoQuery(@RequestBody @Valid ManualDeductionBatchQueryReq manualDeductionBatchQueryReq);
    /**
     * 还享花人工扣款-查询
     *
     * @param enjoyQueryReq
     */
    @PostMapping("/manual_deduction/enjoy-query")
    List<EnjoyQueryResp> enjoyQuery(@RequestBody @Valid EnjoyQueryReq enjoyQueryReq);

    /**
     * 还享花-试算
     *
     * @param enjoyTrailReq
     * @return
     */
    @PostMapping("/manual_deduction/enjoy-trail")
    EnjoyTrailResp enjoyTrail(@RequestBody @Valid EnjoyTrailReq enjoyTrailReq);

    /**
     * 还享花-扣款提交
     *
     * @param enjoySubmitReq
     */
    @PostMapping("/manual_deduction/enjoy-submit")
    ManualDeductionSubmitResp enjoySubmit(@RequestBody @Valid EnjoySubmitReq enjoySubmitReq);

    /**
     * Ares扣款发起次数查询
     * @param uid
     * @return
     */
    @GetMapping("/manual_deduction/manualDeductAresNum")
    int manualDeductAresNum(@RequestParam("uid") String uid);

}
