package cn.caijiajia.lendengine.feignclient;

import cn.caijiajia.lendengine.common.bo.LendPurpose;
import cn.caijiajia.lendengine.common.req.*;
import cn.caijiajia.lendengine.common.resp.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * Created by zengxiaojie on 2019/08/07.
 */
@FeignClient(value = "lendengine", path = "/lendengine/function")
public interface LendEngineFunctionFeignClient {

    /**
     * 计算全局各账户额度详细信息
     *
     * @param params request对象字段 {@link LimitDetailReq}
     * @return {@link LimitDetailResp}
     */
    @GetMapping("/limit_detail")
    LimitDetailResp calcLimitDetail(@RequestParam Map<String, String> params);


    /**
     * @param params request对象字段 {@link FunctionReq}
     * @return {@link ActualAccountResp}
     */
    @GetMapping("/actual_account")
    ActualAccountResp getActualAccount(@RequestParam Map<String, String> params);


    /**
     * @param params request对象字段 {@link AvailableLimitReq}
     * @return {@link AvailableLimitResp}
     */
    @GetMapping("/availableLimit")
    AvailableLimitResp getAvailableLimit(@RequestParam Map<String, String> params);

    /**
     * @param params request对象字段 {@link FunctionReq}
     * @return {@link Integer}
     */
    @GetMapping("/productId")
    Integer getProductId(@RequestParam Map<String, String> params);

    /**
     * @param params request对象字段 {@link FunctionReq}
     * @return {@link Integer}
     */
    @GetMapping("/groupId")
    Integer getGroupId(@RequestParam Map<String, String> params);

    /**
     * @param params request对象字段 {@link FunctionReq}
     * @return {@link String}
     */
    @GetMapping("/actualAccType")
    String getActualAccType(@RequestParam Map<String, String> params);


    /**
     * @param params request对象字段 {@link CalcRewardAmountReq}
     * @return {@link Integer}
     */
    @GetMapping("/calcRewardAmount")
    Integer calcRewardAmount(@RequestParam Map<String, String> params);


    /**
     * 接口已删除
     *
     * @deprecated 接口已删除
     */
    @Deprecated
    @PostMapping("/lendApplyConfirmed")
    LendApplyConfirmResp lendApplyConfirmed(@RequestBody LendApplyConfirmReq lendApplyConfirmReq);

    @PostMapping(value = "/check_open_account")
    CheckOpenAccountResp checkOpenAccount(@RequestBody CheckOpenAccountReq req);

    @GetMapping("/getLendPurpose/{assetBank}")
    List<LendPurpose> getLendPurpose(@PathVariable("assetBank") String assetBank);

    @PostMapping(value = "/preLend")
    PreLendApplyResp preLend(@RequestBody PreLendApplyReq req);

    @PostMapping("/rebuild")
    LendengineBaseResp rebuildOrder(@RequestBody RebuildOrderReq rebuildOrderReq);

    @GetMapping("/ignoreLimit/{orderNo}")
    Boolean getIgnoreLimit(@PathVariable("orderNo") String orderNo);

    @GetMapping(value = "/generateOrderNo/{payBusinessType}")
    String generateOrderNo(@PathVariable("payBusinessType") String payBusinessType);

    @GetMapping(value = "/generateCusOrderNo/{uid}")
    String generateCusOrderNo(@PathVariable("uid") String uid);

    @PostMapping(value = "/hold_switch_byAssetId")
    void holdSwitchForDocking(@RequestBody HoldAndFuseBaseReq baseReq);

    @PostMapping(value = "/fuse_switch_byAssetId")
    void fuseSwitchForDocking(@RequestBody HoldAndFuseBaseReq baseReq);

    @PostMapping(value = "/needFaceDetect")
    LendNeedFaceDetectResp needFaceDetect(@RequestBody LendNeedFaceDetectReq needFaceDetectReq);

    @GetMapping("/dockingResult/{orderNo}")
    Object getDockingResult(@PathVariable("orderNo") String orderNo);

    @PostMapping(value = "/bx_dcp_callback")
    LendengineBaseResp BXDCPOrderCallback(@RequestBody BXOrderResult bxOrderResult);

    @PostMapping(value = "/lend_strategy")
    LendStrategyResp getLendTradeStrategy(@RequestBody LendStrategyReq bxOrderResult);

    @GetMapping(value = "/enum/lendSourceCode")
    LendSourceCodeQueryResp queryLendSourceCode();

    @PostMapping(value = "/reverse_order")
    LendengineBaseResp reverseOrder(@RequestBody BXOrderResult req);

    @PostMapping(value = "/light/repair")
    LightStatusRepairResp lightRepair(@Valid @RequestBody LightStatusRepairReq repairReq);

    }
