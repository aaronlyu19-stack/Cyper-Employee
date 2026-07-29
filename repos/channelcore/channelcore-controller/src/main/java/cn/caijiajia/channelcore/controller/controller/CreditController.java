package cn.caijiajia.channelcore.controller.controller;


import cn.caijiajia.channelcore.components.api.CreditApiService;
import cn.caijiajia.channelcore.components.common.ChannelApiTemplateService;
import cn.caijiajia.channelcore.components.service.credit.CreditConverter;
import cn.caijiajia.channelcore.components.service.credit.CreditIntegrationService;
import cn.caijiajia.channelcore.req.*;
import cn.caijiajia.channelcore.resp.ChannelResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;


/**
 * @Author: Xia Yu
 * @Description: 授信请求接口
 * @Date:Create: in 2024/8/12 15:19
 */
@Api(value = "授信")
@RestController
public class CreditController {

    @Autowired
    private CreditApiService creditApiService;

    @Autowired
    private ChannelApiTemplateService channelApiTemplateService;

    @Autowired
    private CreditConverter creditConverter;


    @Autowired
    private CreditIntegrationService creditIntegrationService;


    /**
     * 对外提供授信提交功能
     */

    @ApiOperation(value = "授信申请")
    @RequestMapping(value = "/credit/apply", method = RequestMethod.POST)
    public ChannelResp apply(@RequestBody @Valid ChannelRequest channelRequest) {
        return channelApiTemplateService.execute(channelRequest, CreditApplyRequest.class,
                (bizRequest) -> creditConverter.convertReq(bizRequest),
                (bizBo) -> creditApiService.apply(bizBo),
                (bizBo) -> creditConverter.convertRes(bizBo));
    }

    /**
     * 同步审核结果
     *
     * @param channelRequest channelRequest
     * @return 审核结果
     */
    @ApiOperation(value = "授信审核结果同步")
    @RequestMapping(value = "/credit/sync", method = RequestMethod.POST)
    public ChannelResp syncAuditResult(@RequestBody @Valid ChannelRequest channelRequest) {
        return channelApiTemplateService.execute(channelRequest, SyncAuditResultReq.class,
                (bizRequest) -> creditConverter.convertSyncAuditResult(bizRequest),
                (bizBo) -> creditApiService.syncAuditResult(bizBo),
                (bizBo) -> creditConverter.convertSyncAuditResult(bizBo));
    }

    /**
     * 获取授信结果
     *
     * @param channelRequest channelRequest
     * @return 授信结果
     */
    @ApiOperation(value = "授信结果查询")
    @RequestMapping(value = "/credit/query", method = RequestMethod.POST)
    public ChannelResp queryCreditResponse(@RequestBody @Valid ChannelRequest channelRequest) {
        return channelApiTemplateService.execute(channelRequest, QueryCreditResultReq.class,
                (bizRequest) -> creditConverter.convertQueryCreditResultReq(bizRequest),
                (bizBo) -> creditIntegrationService.queryCreditResponse(bizBo),
                (bizBo) -> creditConverter.convertCreditResponse(bizBo));
    }

    /**
     * 获取授信结果
     *
     * @param channelRequest channelRequest
     * @return 授信结果
     */
    @ApiOperation(value = "补件")
    @RequestMapping(value = "/credit/customer/supplement", method = RequestMethod.POST)
    public ChannelResp supplement(@RequestBody @Valid ChannelRequest channelRequest) {
        return channelApiTemplateService.execute(channelRequest, CreditSupplementRequest.class,
                (bizRequest) -> creditConverter.convertSupplementReq(bizRequest),
                (bizBo) -> creditApiService.supplement(bizBo),
                (bizBo) -> creditConverter.convertSupplementResponse(bizBo));
    }

}
