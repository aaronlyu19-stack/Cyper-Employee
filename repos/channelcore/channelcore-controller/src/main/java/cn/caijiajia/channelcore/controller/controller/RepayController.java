package cn.caijiajia.channelcore.controller.controller;

import cn.caijiajia.channelcore.components.api.RepayApiService;
import cn.caijiajia.channelcore.components.common.ChannelApiTemplateService;
import cn.caijiajia.channelcore.components.service.repay.RepayApplyBoConvert;
import cn.caijiajia.channelcore.components.service.repay.RepayResultBoConvert;
import cn.caijiajia.channelcore.components.service.repay.RepayTrialBoConvert;
import cn.caijiajia.channelcore.req.ChannelRequest;
import cn.caijiajia.channelcore.req.RepayResultQueryRequest;
import cn.caijiajia.channelcore.req.RepaySubmitRequest;
import cn.caijiajia.channelcore.req.RepayTrialRequest;
import cn.caijiajia.channelcore.resp.ChannelResp;
import cn.caijiajia.channelcore.resp.RepayIncomeResp;
import cn.caijiajia.channelcore.resp.RepayResultResponse;
import cn.caijiajia.channelcore.resp.RepayTrialResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 还款相关操作
 *
 * @author GengZhuozhuo
 * @Date 2024/09/23
 */
@Slf4j
@RestController
@RequestMapping("/repay")
@Api(description = "还款相关操作")
public class RepayController {

    @Autowired
    private ChannelApiTemplateService channelApiTemplateService;

    @Autowired
    private RepayApiService repayApiService;

    @Autowired
    private RepayApplyBoConvert repayApplyBoConvert;

    @Autowired
    private RepayTrialBoConvert repayTrialBoConvert;

    @Autowired
    private RepayResultBoConvert repayResultBoConvert;

    /**
     * 还款试算
     *
     * @param channelRequest
     * @return
     */
    @ApiOperation("还款试算")
    @RequestMapping(value = "/trial", method = RequestMethod.POST)
    public ChannelResp repayTrial(@RequestBody @Valid ChannelRequest channelRequest) {

        return channelApiTemplateService.execute(channelRequest,
                RepayTrialRequest.class,
                (bizRequest) -> repayTrialBoConvert.req2RepayTrialBo(bizRequest),
                (bizBo) -> repayApiService.repayTrial(bizBo),
                (bizBo) -> repayTrialBoConvert.resp2RepayTrialResponse(bizBo));
    }

    /**
     * 还款提交
     *
     * @param channelRequest
     * @return
     */
    @ApiOperation("还款提交")
    @RequestMapping(value = "/submit", method = RequestMethod.POST)
    public ChannelResp repaySubmit(@RequestBody @Valid ChannelRequest channelRequest) {

        return channelApiTemplateService.execute(channelRequest,
                RepaySubmitRequest.class,
                (bizRequest) -> repayApplyBoConvert.req2RepayApplyBo(bizRequest),
                (bizBo) -> repayApiService.repaySubmit(bizBo),
                (bizBo) -> repayApplyBoConvert.resp2RepayResultResponse(bizBo));
    }

    /**
     * 还款提交
     *
     * @param channelRequest 请求参数
     * @return 响应结果
     */
    @ApiOperation("小贷无担保还款同步")
    @RequestMapping(value = "/sync", method = RequestMethod.POST)
    public ChannelResp repaySync(@RequestBody @Valid ChannelRequest channelRequest) {
        return channelApiTemplateService.execute(channelRequest,
                RepaySubmitRequest.class,
                (bizRequest) -> repayApplyBoConvert.req2RepaySyncBo(bizRequest),
                (bizBo) -> repayApiService.repaySync(bizBo),
                (bizBo) -> repayApplyBoConvert.resp2RepayResultResponse(bizBo));
    }

    /**
     * 还款结果查询
     *
     * @param channelRequest
     * @return
     */
    @ApiOperation("还款结果查询")
    @RequestMapping(value = "/result", method = RequestMethod.POST)
    public ChannelResp repayResult(@RequestBody @Valid ChannelRequest channelRequest) {

        return channelApiTemplateService.execute(channelRequest,
                RepayResultQueryRequest.class,
                (bizRequest) -> repayResultBoConvert.req2RepayResultBo(bizRequest),
                (bizBo) -> repayApiService.repayResult(bizBo),
                (bizBo) -> repayResultBoConvert.resp2RepayResultResponse(bizBo));
    }


    /**
     * 还款入账明细查询
     *
     * @param channelRequest
     * @return
     */
    @ApiOperation("还款入账明细查询")
    @RequestMapping(value = "/income", method = RequestMethod.POST)
    public ChannelResp repayIncome(@RequestBody @Valid ChannelRequest channelRequest) {

        return channelApiTemplateService.execute(channelRequest,
                RepayResultQueryRequest.class,
                (bizRequest) -> repayResultBoConvert.req2RepayResultBo(bizRequest),
                (bizBo) -> repayApiService.repayIncome(bizBo),
                (bizBo) -> repayResultBoConvert.resp2RepayIncomeResultResponse(bizBo));
    }

}
