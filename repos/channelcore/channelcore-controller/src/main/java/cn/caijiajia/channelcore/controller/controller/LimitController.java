package cn.caijiajia.channelcore.controller.controller;

import cn.caijiajia.channelcore.components.api.CreditApiService;
import cn.caijiajia.channelcore.components.api.LimitApiService;
import cn.caijiajia.channelcore.components.common.ChannelApiTemplateService;
import cn.caijiajia.channelcore.components.service.limit.LimitConverter;
import cn.caijiajia.channelcore.req.AccountAdjustRequest;
import cn.caijiajia.channelcore.req.AdjustCreditLimitsQueryRequest;
import cn.caijiajia.channelcore.req.AdjustCreditLimitsRequest;
import cn.caijiajia.channelcore.req.ChannelRequest;
import cn.caijiajia.channelcore.resp.BaseResp;
import cn.caijiajia.channelcore.resp.ChannelResp;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * @Author: Xia Yu
 * @Description: 用户相关接口
 * @Date:Create: in 2024/8/12 15:19
 */
@Api(value = "用户")
@RestController
public class LimitController {


    @Autowired
    private LimitApiService limitApiService;

    @Autowired
    private CreditApiService creditApiService;


    @Autowired
    private ChannelApiTemplateService channelApiTemplateService;

    @Autowired
    private LimitConverter limitConverter;

    /**
     * 账户调整申请
     * @param channelRequest 额度调整申请请求对象
     * @return BaseResp
     */
    @RequestMapping(value = "/limit/adjust/apply", method = RequestMethod.POST)
    public ChannelResp accountAdjustApply(@RequestBody @Valid ChannelRequest channelRequest) {
        return channelApiTemplateService.execute(channelRequest, AccountAdjustRequest.class,
                (bizRequest) -> limitConverter.convertReq(bizRequest),
                (bizBo) -> creditApiService.accountAdjustApply(bizBo),
                (bizBo) -> limitConverter.convertRes(bizBo));
    }

    // /**
    //  * 账户调整申请
    //  * @param channelRequest 额度调整申请请求对象
    //  * @return BaseResp
    //  */
    // @RequestMapping(value = "/limit/adjust/apply", method = RequestMethod.POST)
    // public BaseResp accountAdjustApply1(@RequestBody @Valid AccountAdjustRequest channelRequest) {
    //     return null;
    // }



    @RequestMapping(value = "/limit/adjust", method = RequestMethod.POST)
    public ChannelResp adjustCreditLimits(@RequestBody @Valid ChannelRequest channelRequest) {
        return channelApiTemplateService.execute(channelRequest,
                AdjustCreditLimitsRequest.class,
                (bizRequest) -> limitConverter.convertAdjustReq(bizRequest),
                (bizBo) -> limitApiService.accountAdjustSubmit(bizBo),
                (bizBo) -> limitConverter.convertAdjustRes(bizBo));
    }


    @RequestMapping(value = "/limit/query", method = RequestMethod.POST)
    public ChannelResp queryLimit(@RequestBody @Valid ChannelRequest channelRequest) {
        return channelApiTemplateService.execute(channelRequest, AdjustCreditLimitsQueryRequest.class,
                (bizRequest) -> limitConverter.convertQueryLimit(bizRequest),
                (bizBo) -> limitApiService.queryAccountLimit(bizBo),
                (bizBo) -> limitConverter.convertQueryRes(bizBo));
    }
}
