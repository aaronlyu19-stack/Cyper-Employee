package cn.caijiajia.channelcoreapi.api.controller.zhx;


import cn.caijiajia.channelcore.req.*;
import cn.caijiajia.channelcore.resp.*;
import cn.caijiajia.channelcoreapi.api.controller.ChannelApiTemplateService;
import cn.caijiajia.channelcoreapi.api.controller.ChannelRequest;
import cn.caijiajia.channelcoreapi.api.controller.ChannelResp;
import cn.caijiajia.channelcoreapi.api.controller.zhx.bean.*;
import cn.caijiajia.channelcoreapi.api.handler.bean.BaseResp;
import cn.caijiajia.channelcoreapi.common.file.bean.FileSyncReq;
import cn.caijiajia.channelcoreapi.convertor.GuaranteeDeductMapping;
import cn.caijiajia.channelcoreapi.convertor.RepayRecordMapper;
import cn.caijiajia.channelcoreapi.domain.repay.*;
import cn.caijiajia.channelcoreapi.service.repay.GuaranteeRepayService;
import cn.caijiajia.channelcoreapi.service.repay.RepayPlanService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;


/**
 * @Author: Xia Yu
 * @Description: 提审
 * @Date:Create: in 2024/8/12 15:19
 */
@Api(value = "提审")
@RestController
public class ZhxController {

    @Autowired
    private ChannelApiTemplateService channelApiTemplateService;
    @Autowired
    private ZhxApiService zhxApiService;
    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private GuaranteeRepayService guaranteeRepayService;

    /**
     * 渠道代扣提交（用户维度）
     *
     * @param guaranteeDeductSubmitRequest 渠道代扣提交请求
     * @return 渠道代扣提交结果
     */
    @ApiOperation(value = "渠道代扣提交（用户维度）")
    @PostMapping(value = "/guarantee/deduct/submit")
    public GuaranteeDeductSubmitResponse guaranteeDeductSubmit(@RequestBody @Valid GuaranteeDeductSubmitRequest guaranteeDeductSubmitRequest) {
        RepaySubmitBO repaySubmitBO = GuaranteeDeductMapping.INSTANCE.deductSubmitToRepaySubmitBO(guaranteeDeductSubmitRequest);
        return GuaranteeDeductMapping.INSTANCE.toGuaranteeDeductSubmitResponse(guaranteeRepayService.guaranteeDeductApply(repaySubmitBO));
    }

    /**
     * 渠道待还查询
     *
     * @param unpaidQueryRequest 渠道待还查询请求
     * @return 渠道待还查询结果
     */
    @ApiOperation(value = "渠道待还查询")
    @PostMapping(value = "/guarantee/unpaid/query")
    public GuaranteeUnpaidQueryResponse guaranteeUnpaidQuery(@RequestBody @Valid GuaranteeUnpaidQueryRequest unpaidQueryRequest) {
        GuaranteeUnpaidQueryBO guaranteeUnpaidQueryBO = GuaranteeDeductMapping.INSTANCE.toGuaranteeUnpaidQueryBO(unpaidQueryRequest);
        GuaranteeUnpaidQueryResultBO resultBO = guaranteeRepayService.guaranteeUnpaidQuery(guaranteeUnpaidQueryBO);
        return GuaranteeDeductMapping.INSTANCE.toGuaranteeUnpaidQueryResponse(resultBO);
    }

    /**
     * 渠道代扣申请
     *
     * @param guaranteeDeductApplyRequest 渠道代扣申请请求
     * @return 渠道代扣申请结果
     */
    @ApiOperation(value = "渠道代扣申请")
    @PostMapping(value = "/guarantee/deduct/apply")
    public GuaranteeDeductApplyResponse guaranteeDeductApply(@RequestBody @Valid GuaranteeDeductApplyRequest guaranteeDeductApplyRequest) {
        RepaySubmitBO repaySubmitBO = GuaranteeDeductMapping.INSTANCE.toRepaySubmitBO(guaranteeDeductApplyRequest);
        return GuaranteeDeductMapping.INSTANCE.toGuaranteeDeductApplyResponse(guaranteeRepayService.guaranteeDeductApply(repaySubmitBO));
    }


    /**
     * 渠道代扣查询
     *
     * @param guaranteeDeductQueryRequest 渠道代扣查询请求
     * @return 渠道代扣结果
     */
    @ApiOperation(value = "渠道代扣查询")
    @PostMapping(value = "/guarantee/deduct/query")
    public GuaranteeDeductQueryResponse guaranteeDeductQuery(@RequestBody @Valid GuaranteeDeductQueryRequest guaranteeDeductQueryRequest) {
        String channel = guaranteeDeductQueryRequest.getChannel();
        String deductSerial = guaranteeDeductQueryRequest.getDeductSerial();
        GuaranteeDeductResultBO resultBO = guaranteeRepayService.guaranteeDeductQuery(channel, deductSerial);
        return GuaranteeDeductMapping.INSTANCE.toGuaranteeDeductQueryResponse(resultBO);
    }

    @ApiOperation(value = "渠道分期计划查询")
    @RequestMapping(value = "/guarantee/repay/getGuaranteePlans", method = RequestMethod.POST)
    public GetGuaranteePlansResponse getGuaranteePlans(@RequestBody GetGuaranteePlansRequest request) {
        return RepayRecordMapper.INSTANCE.converGuaranteePlansBO2Dto(repayPlanService.getChannelRepayGuaranteePlans(new ChannelRepayGuaranteePlansBO()
                .setChannel(request.getChannel())
                .setUid(request.getUid())
                .setOrderNo(request.getOrderNo())
                ));
    }
    
    /**
     * 提审申请
     */

    @ApiOperation(value = "提审申请")
    @RequestMapping(value = "/lend/apply", method = RequestMethod.POST)
    public ChannelResp apply(@RequestBody @Valid ChannelRequest channelRequest) {
        return channelApiTemplateService.execute(channelRequest, zhxApiService::lendApply, ZhxLendApplyReq.class, ZhxLendApplyResp.class);
    }


    /**
     * 同步审核结果
     */

    @ApiOperation(value = "同步审核结果")
    @RequestMapping(value = "/sync/result/audit", method = RequestMethod.POST)
    public ChannelResp syncAuditResult(@RequestBody @Valid ChannelRequest channelRequest) {
        return channelApiTemplateService.execute(channelRequest, zhxApiService::syncAuditResult, ZhxCreditSyncReq.class, ZhxCreditSyncResp.class);
    }

    /**
     * 同步放款结果
     */

    @ApiOperation(value = "同步放款结果")
    @RequestMapping(value = "/sync/result/lend", method = RequestMethod.POST)
    public ChannelResp syncLendResult(@RequestBody @Valid ChannelRequest channelRequest) {
        return channelApiTemplateService.execute(channelRequest, zhxApiService::syncLendResult, ZhxLendSyncReq.class, ZhxLendSyncResp.class);
    }


    /**
     * 补件
     */

    @ApiOperation(value = "补件")
    @RequestMapping(value = "/customer/supplement", method = RequestMethod.POST)
    public ChannelResp supplement(@RequestBody @Valid ChannelRequest channelRequest) {
        return channelApiTemplateService.execute(channelRequest, zhxApiService::supplement, ZhxSupplementApplyReq.class, BaseResp.class);
    }

    /**
     * 同步文件
     */

    @ApiOperation(value = "同步文件")
    @RequestMapping(value = "/sync/file", method = RequestMethod.POST)
    public ChannelResp syncFile(@RequestBody @Valid ChannelRequest channelRequest) {
        return channelApiTemplateService.execute(channelRequest, zhxApiService::syncFile, FileSyncReq.class, BaseResp.class);
    }


    /**
     * 用户注销
     */
    @ApiOperation(value = "用户注销")
    @RequestMapping(value = "/user/close", method = RequestMethod.POST)
    public ChannelResp closeRegister(@RequestBody @Valid ChannelRequest channelRequest) {
        return channelApiTemplateService.execute(channelRequest, zhxApiService::closeRegister, UserCloseRegisterReq.class, UserCloseRegisterResponse.class);
    }


}
