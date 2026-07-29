package cn.caijiajia.lendengine.feignclient;

import cn.caijiajia.lendengine.common.req.*;
import cn.caijiajia.lendengine.common.resp.*;
import io.swagger.annotations.ApiModelProperty;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * Created by zengxiaojie on 2019/08/07.
 */
@FeignClient(value = "lendengine", path = "/lendengine/lend")
public interface LendFeignClient {

    /**
     * @param params request对象字段 {@link LendGetUserLendDataReq}
     * @return {@link LendGetUserLendDataResp}
     */
    @GetMapping("/user_lend_data")
    LendGetUserLendDataResp getUserLendData(@RequestParam Map<String, String> params);

    /**
     * @param params request对象字段 {@link LendSchemeTrailReq}
     * @return {@link LendSchemeTrailResp}
     */
    @GetMapping("/lend_scheme")
    LendSchemeTrailResp trailLendScheme(@RequestParam Map<String, String> params);

    /**
     * @param params request对象字段 {@link LendGetStageListReq}
     * @return {@link LendGetStageListResp}
     */
    @GetMapping("/stage_list")
    LendGetStageListResp getStageList(@RequestParam Map<String, String> params);

    /**
     * @param params request对象字段 {@link LendGetUserCardDataReq}
     * @return {@link LendGetUserCardDataResp}
     */
    @GetMapping("/user_cards")
    LendGetUserCardDataResp getUserCards(@RequestParam Map<String, String> params);

    @PostMapping("/lend_submit")
    LendSubmitResp submitLend(@RequestBody LendSubmitReq req);

    @PostMapping("/lend_confirm")
    LendConfirmResp confirmLend(@Valid @RequestBody LendConfirmReq req);

    @PostMapping(value = "/equity_notice")
    LendengineBaseResp equityNotice(@RequestBody @Valid EquityNoticeReq req);

    @PostMapping("/apply_lend")
    ApplyLendResp applyLend(@Valid @RequestBody ApplyLendReq req);

    /**
     * 接口已删除
     *
     * @deprecated 接口已删除
     */
    @Deprecated
    @PostMapping("/send_vcode")
    SendVCodeResp sendVCode(@RequestBody SendVCodeReq req);

    /**
     * @param params request对象字段 {@link GetLendResultReq}
     * @return {@link GetLendResultResp}
     */
    @GetMapping("/lend_result")
    GetLendResultResp getLendResult(@RequestParam Map<String, String> params);

    /**
     * @param params request对象字段 {@link GetLendResultV2Req}
     * @return {@link GetLendResultV2Resp}
     */
    @ApiModelProperty("GetLendResultV2Req")
    @GetMapping("v2/lend_result")
    GetLendResultV2Resp getLendResultV2(@RequestParam Map<String, String> params);

    @PostMapping("/pre_lend_confirm")
    PreLendConfirmResp preLendConfirm(@RequestBody PreLendConfirmReq req);

    @PostMapping("/lend_fails_reasons")
    LendFailReasonResp queryLendFailReasons(@RequestBody @Valid QueryLendFailReasonReq reasonReq);

    @GetMapping("/list/lend_result")
    List<GetLendResultResp> getLendResultList(@RequestParam Map<String, String> params);

    @RequestMapping(value = "/pre/hasPreLoan/{uid}", method = RequestMethod.GET)
    Boolean hasPreLoanInfo(@PathVariable("uid") String uid);
}
