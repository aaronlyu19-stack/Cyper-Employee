package cn.caijiajia.hbloandeal.delegator;

import cn.caijiajia.lendengine.common.bo.LendPurpose;
import cn.caijiajia.lendengine.common.req.*;
import cn.caijiajia.lendengine.common.resp.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@FeignClient(name = "lendengine", path = "/lendengine")
public interface LendEngineFeignClient {

    /**
     * 获取已整理的优惠券列表
     *
     * @param req
     * @return
     */
    @GetMapping("/coupon/coupon_list")
    LendGetCouponListResp getCouponList(@SpringQueryMap LendGetCouponListReq req);

    /**
     * 计算全局各账户额度详细信息
     *
     * @param limitDetailReq
     * @return
     */
    @GetMapping("/function/limit_detail")
    LimitDetailResp calcLimitDetail(@SpringQueryMap LimitDetailReq limitDetailReq);

    /**
     * 获取可用额度
     *
     * @param availableLimitReq
     * @return
     */
    @GetMapping("/function/availableLimit")
    AvailableLimitResp getAvailableLimit(@SpringQueryMap AvailableLimitReq availableLimitReq);

    /**
     * 获取真实账户类型
     *
     * @param functionReq
     * @return
     */
    @GetMapping("/function/actualAccType")
    String getActualAccType(@SpringQueryMap FunctionReq functionReq);

    /**
     * 获取产品ID
     *
     * @param functionReq
     * @return
     */
    @GetMapping("/function/productId")
    Integer getProductId(@SpringQueryMap FunctionReq functionReq);

    /**
     * 获取GroupId
     *
     * @param functionReq
     * @return
     */
    @GetMapping("/function/groupId")
    Integer getGroupId(@SpringQueryMap FunctionReq functionReq);

    /**
     * 查询借款用途
     *
     * @param assetBank
     * @return
     */
    @GetMapping("/function/getLendPurpose/{assetBank}")
    List<LendPurpose> getLendPurpose(@PathVariable("assetBank") String assetBank);

    /**
     * lp的借款数据落到le
     *
     * @param lendApplyConfirmReq
     * @return
     */
    @PostMapping("/function/lendApplyConfirmed")
    LendApplyConfirmResp lendApplyConfirmed(@RequestBody LendApplyConfirmReq lendApplyConfirmReq);

    /**
     * 开户
     *
     * @param req
     * @return
     */
    @PostMapping("/function/check_open_account")
    CheckOpenAccountResp checkOpenAccount(@RequestBody CheckOpenAccountReq req);

    /**
     * 无缝路由
     *
     * @param seamlessRouteReq
     * @return
     */
    @PostMapping("/router/seamless_lend_route")
    SeamlessRouteResp seamlessLendRoute(@RequestBody SeamlessRouteReq seamlessRouteReq);

    /**
     * 借款路由
     *
     * @param routeReq
     * @return
     */
    @PostMapping("/router/lend_route")
    String lendRoute(@RequestBody LendRouteReq routeReq);

    /**
     * 确认借款数据
     *
     * @param req
     * @return
     */
    @PostMapping("/lend/lend_confirm")
    LendConfirmResp confirmLend(@Valid @RequestBody LendConfirmReq req);

    /**
     * 提交借款数据
     *
     * @param req
     * @return
     */
    @PostMapping("/lend/lend_submit")
    LendSubmitResp submitLend(@RequestBody LendSubmitReq req);

    /**
     * 借款结果
     *
     * @param req
     * @return
     */
    @GetMapping("/lend/lend_result")
    GetLendResultResp getLendResult(@SpringQueryMap GetLendResultReq req);

    /**
     * 试算借款方案
     * <p>主要返回以下信息</p>
     * <li>还款计划</li>
     * <li>费率相关</li>
     *
     * @param req
     * @return
     */
    @GetMapping("/lend/lend_scheme")
    LendSchemeTrailResp trailLendScheme(@SpringQueryMap LendSchemeTrailReq req);

    /**
     * 动码发送
     *
     * @param req
     * @return
     */
    @PostMapping("/lend/send_vcode")
    SendVCodeResp sendVCode(@RequestBody SendVCodeReq req);

    /**
     * 获取分期列表信息
     *
     * @param req
     * @return
     */
    @GetMapping("/lend/stage_list")
    LendGetStageListResp getStageList(@SpringQueryMap LendGetStageListReq req);

    /**
     * 获取用户的卡相关信息
     *
     * @param req
     * @return
     */
    @GetMapping("/lend/user_cards")
    LendGetUserCardDataResp getUserCards(@SpringQueryMap LendGetUserCardDataReq req);

    /**
     * 获取用户借款相关信息
     * <p>主要返回以下信息</p>
     * <li>额度</li>
     * <li>分期列表及默认分期</li>
     * <li>放款方及放款方产品（如果有）</li>
     *
     * @param req
     * @return
     */
    @GetMapping("/lend/user_lend_data")
    LendGetUserLendDataResp getUserLendData(@SpringQueryMap LendGetUserLendDataReq req);

    /**
     * 路由接口(借款2.0 tryLend 接口)
     *
     * @param req
     * @return
     */
    @GetMapping("/lendV2/lendRoute")
    String getLendRouteV2(LendRouteV2Req req);


    /**
     * 路由接口(借款2.0 tryLend 接口)
     */
    @GetMapping("/lendV2/lendRoute")
    String getLendRouteV2(@RequestParam("uid") String uid,
                          @RequestParam("bizType") String bizType,
                          @RequestParam("lendSource") String lendSource,
                          @RequestParam("lendAmount") Integer lendAmount,
                          @RequestParam("stage") Integer stage,
                          @RequestParam("repayType") String repayType,
                          @RequestParam("bizSerial") String bizSerial,
                          @RequestParam("assetType") String assetType,
                          @RequestParam("bank") String bank,
                          @RequestParam("assetId") String assetId,
                          @RequestParam("excludeBanks") List<String> excludeBanks);

    /**
     * 马上联合贷预备协议展示
     *
     * @param req
     * @return
     */
    @PostMapping(value = "/function/preLend")
    PreLendApplyResp preLend(@RequestBody PreLendApplyReq req);

    /**
     * 人脸识别
     *
     * @param req
     * @return
     */
    @PostMapping(value = "/function/needFaceDetect")
    LendNeedFaceDetectResp needFaceDetect(@RequestBody LendNeedFaceDetectReq req);

    /**
     * 获取订单扩展信息
     *
     * @param orderNo
     * @return
     */
    @GetMapping(value = "/function/dockingResult/{orderNo}")
    Object lendExtendFields(@PathVariable("orderNo") String orderNo);

    /**
     * 路由接口(借款3.0 tryLend 接口)
     */
    @GetMapping("/lendV3/lendRoute")
    String getLendRouteV3(@RequestParam("uid") String uid,
                          @RequestParam("bizType") String bizType,
                          @RequestParam("lendSource") String lendSource,
                          @RequestParam("lendAmount") Integer lendAmount,
                          @RequestParam("stage") Integer stage,
                          @RequestParam("repayType") String repayType,
                          @RequestParam("bizSerial") String bizSerial,
                          @RequestParam("assetType") String assetType,
                          @RequestParam("bank") String bank,
                          @RequestParam("assetId") String assetId,
                          @RequestParam("excludeBanks") List<String> excludeBanks);

}
