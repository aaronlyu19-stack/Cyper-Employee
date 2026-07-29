package cn.caijiajia.channelcore.controller.controller;


import cn.caijiajia.channelcore.components.api.LendApiService;
import cn.caijiajia.channelcore.components.common.ChannelApiTemplateService;
import cn.caijiajia.channelcore.components.service.lend.LendConverter;
import cn.caijiajia.channelcore.req.*;
import cn.caijiajia.channelcore.resp.ChannelResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/8/12 15:19
 */
@Api(value = "借款")
@RestController
public class LendController {

    @Autowired
    private LendApiService lendApiService;

    @Autowired
    private ChannelApiTemplateService channelApiTemplateService;

    @Autowired
    private LendConverter lendConverter;


    /**
     * 发起借款
     *
     * @param channelRequest channelRequest
     * @return ChannelResp
     */
    @ApiOperation(value = "借款申请")
    @RequestMapping(value = "/lend/submit", method = RequestMethod.POST)
    public ChannelResp lendSubmit(@RequestBody @Valid ChannelRequest channelRequest) {
        return channelApiTemplateService.execute(channelRequest, LendApplyRequest.class,
                (bizRequest) -> lendConverter.convertReq(bizRequest, channelRequest.getChannel()),
                (bizBo) -> lendApiService.lendSubmit(bizBo),
                (bizBo) -> lendConverter.convertRes(bizBo));
    }


    /**
     * 借款审核结果同步
     * 场景：
     * 贷中审核，fundcore 会将风险审核结果同步到小贷 channelcore
     * @param channelRequest channelRequest
     * @return ChannelResp
     */
    @ApiOperation(value = "借款信息同步")
    @RequestMapping(value = "/lend/sync", method = RequestMethod.POST)
    public ChannelResp lendAuditSync(@RequestBody @Valid ChannelRequest channelRequest) {
        return channelApiTemplateService.execute(channelRequest, LendResultRequest.class,
                (bizRequest) -> lendConverter.convertSyncAuditResult(bizRequest),
                (bizBo) -> lendApiService.lendAuditSync(bizBo),
                (bizBo) -> lendConverter.convertRes(bizBo));
    }


    /**
     * 借款结果查询
     *
     * @param channelRequest channelRequest
     * @return ChannelResp
     */
    @ApiOperation(value = "借款结果查询")
    @RequestMapping(value = "/lend/query", method = RequestMethod.POST)
    public ChannelResp lendResult(@RequestBody @Valid ChannelRequest channelRequest) {
        return channelApiTemplateService.execute(channelRequest, GetLendResultRequest.class,
                (bizRequest) -> lendConverter.convertLendApplyInfoBo(bizRequest),
                (bizBo) -> lendApiService.queryLendResult(bizBo),
                (bizBo) -> lendConverter.convertQueryLendResponse((bizBo)));
    }

    /**
     * 查询还款计划
     *
     * @param channelRequest channelRequest
     * @return 还款计划列表
     */
    @PostMapping("/lend/planList")
    public ChannelResp getPlanList(@RequestBody @Valid ChannelRequest channelRequest) {
        return channelApiTemplateService.execute(channelRequest, GetLendResultRequest.class,
                (bizRequest) -> lendConverter.convertLendPlanInfoBo(bizRequest),
                (bizBo) -> lendApiService.queryLendPlan(bizBo),
                (bizBo) -> lendConverter.convertQueryLendResponse((bizBo)));
    }

    @PostMapping("/lend/trial")
    public ChannelResp lendTrial(@RequestBody @Valid ChannelRequest channelRequest) {
        return channelApiTemplateService.execute(channelRequest, LendTrialRequest.class,
                (bizRequest) -> lendConverter.convertLendTrial(bizRequest),
                (bizBo) -> lendApiService.lendTrial(bizBo),
                (bizBo) -> lendConverter.convertLendTrial(bizBo));
    }

}
