package cn.caijiajia.repayfront.controller;

import cn.caijiajia.repayfront.common.constant.Constants;
import cn.caijiajia.repayfront.common.req.*;
import cn.caijiajia.repayfront.common.resp.*;
import cn.caijiajia.repayfront.common.resp.repaytool.RepayToolCheckResp;
import cn.caijiajia.repayfront.common.resp.repaytool.RepayToolCheckV2Resp;
import cn.caijiajia.repayfront.domain.dto.RepayToolCheckInput;
import cn.caijiajia.repayfront.domain.dto.RepayToolCheckStageOrderInfo;
import cn.caijiajia.repayfront.service.IRepayBizFlowService;
import cn.caijiajia.repayfront.service.IRepayOrderService;
import cn.caijiajia.repayfront.service.IRepayRuleService;
import cn.caijiajia.repayfront.service.IRepayToolService;
import cn.caijiajia.repayfront.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayfront.service.flowtrace.RepayFrontFlowTraceProxy;
import cn.caijiajia.tradecommon.logmonitor.base.LogAopSlice;
import cn.caijiajia.tradecommon.tradeutil.ConvertUtils;
import com.google.common.collect.Maps;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.HashMap;

@RestController
@Api(description = "还款前置")
public class RepayFrontController {

    @Autowired
    private IRepayToolService repayToolService;

    @Autowired
    private IRepayOrderService repayOrderService;

    @Autowired
    private RepayFrontFlowTraceProxy repayFrontFlowTraceProxy;

    @Autowired
    private IRepayBizFlowService repayBizFlowService;
    @Autowired
    private IRepayRuleService repayRuleService;

    @Autowired
    private ModelMapper modelMapper;

    @PostMapping("/repayOrder/gray")
    @ApiOperation("还款置灰，仅适用于分期制、订单制，不适用账期制")
    @LogAopSlice(logBizKey = "repayfront")
    public RepayOrderGrayResp repayGray(@RequestBody @Valid RepayOrderGrayReq repayOrderGrayReq) {
        //添加动态流程视图埋点日志
        repayFrontFlowTraceProxy.repayGray(FlowTraceBo.builder().uid(repayOrderGrayReq.getUid()).repayLifeToken(repayOrderGrayReq.getBizSerial()).build());

        RepayOrderGrayResp repayOrderGrayResp = repayOrderService.repayGray(repayOrderGrayReq);
        return RepayOrderGrayResp.builder()
                .refusedRepayPlanVoList(repayOrderGrayResp.getRefusedRepayPlanVoList())
                .build();
    }

    @PostMapping("/repayOrder/mode/gray")
    @ApiOperation("按模式还款置灰，仅适用于分期制、订单制，不适用账期制")
    @LogAopSlice(logBizKey = "repayfront")
    public RepayOrderGrayResp repayGrayModeCheck(@RequestBody @Valid RepayOrderModeGrayReq repayOrderModeGrayReq) {
        //添加动态流程视图埋点日志
        repayFrontFlowTraceProxy.repayGray(FlowTraceBo.builder().uid(repayOrderModeGrayReq.getUid()).repayLifeToken(repayOrderModeGrayReq.getBizSerial()).build());
        // 基础参数校验
        repayOrderModeGrayReq.paramCheck();
        return repayOrderService.repayGrayModeCheck(repayOrderModeGrayReq);
    }


    @PostMapping("/repayOrder/config")
    @ApiOperation("还款检查配置信息，目前仅适用于账期制")
    @LogAopSlice(logBizKey = "repayfront")
    public RepayOrderConfResp repayConfig(@RequestBody @Valid RepayOrderConfReq repayOrderConfReq) {
        RepayOrderConfResp repayOrderGrayResp = repayOrderService.repayConfig(repayOrderConfReq);
        return repayOrderGrayResp;
    }


    @PostMapping("/repaySubmit/check")
    @ApiOperation("还款检查，仅适用于分期制、订单制，不适用账期制")
    @LogAopSlice(logBizKey = "repayfront")
    public RepaymentCheckResp repayCheck(@RequestBody @Valid RepaymentCheckReq repaymentCheckReq) {

        //添加动态流程视图埋点日志
        HashMap<String, String> bizDataMap = Maps.newHashMap();
        if(StringUtils.isNotBlank(repaymentCheckReq.getSceneCode())){
            bizDataMap.put(Constants.STRING_SCENE_CODE,repaymentCheckReq.getSceneCode());
        }
        repayFrontFlowTraceProxy.repayCheckFund(FlowTraceBo.builder().uid(repaymentCheckReq.getUid()).repayLifeToken(repaymentCheckReq.getBizSerial()).bizDataMap(bizDataMap).build());
        repayFrontFlowTraceProxy.repayCheckProduct(FlowTraceBo.builder().uid(repaymentCheckReq.getUid()).repayLifeToken(repaymentCheckReq.getBizSerial()).bizDataMap(bizDataMap).build());

        RepaymentCheckResp repaymentCheckResp = repayOrderService.repayCheck(repaymentCheckReq);
        repayOrderService.buildMonitorMeta(repaymentCheckReq, repaymentCheckResp);
        return repaymentCheckResp;
    }

    @PostMapping("/repaySubmit/bill/check")
    @ApiOperation("账期制还款检查")
    @LogAopSlice(logBizKey = "repayfront")
    public RepayBillCheckResp repayBillCheck(@RequestBody @Valid RepayBillCheckReq repayBillCheckReq) {

        //添加动态流程视图埋点日志
        HashMap<String, String> bizDataMap = Maps.newHashMap();
        if(StringUtils.isNotBlank(repayBillCheckReq.getSceneCode())){
            bizDataMap.put(Constants.STRING_SCENE_CODE,repayBillCheckReq.getSceneCode());
        }
        repayFrontFlowTraceProxy.repayCheckFund(FlowTraceBo.builder().uid(repayBillCheckReq.getUid()).repayLifeToken(repayBillCheckReq.getBizSerial()).bizDataMap(bizDataMap).build());
        repayFrontFlowTraceProxy.repayCheckProduct(FlowTraceBo.builder().uid(repayBillCheckReq.getUid()).repayLifeToken(repayBillCheckReq.getBizSerial()).bizDataMap(bizDataMap).build());

        return repayOrderService.repayBillCheck(repayBillCheckReq);
    }

    @PostMapping("/repaySubmit/check/v2")
    @ApiOperation("还款检查，（线下还款与人工扣款使用，校验规则较宽松），仅适用与分期制、订单制，不适用账期制")
    @LogAopSlice(logBizKey = "repayfront")
    public RepaymentCheckResp repayCheckV2_0_0(@RequestBody @Valid RepaymentCheckReq repaymentCheckReq) {
        RepaymentCheckResp repaymentCheckResp = repayOrderService.repayCheckV2(repaymentCheckReq);
        repayOrderService.buildMonitorMeta(repaymentCheckReq, repaymentCheckResp);
        return repaymentCheckResp;
    }

    @PostMapping("/repayTool/check")
    @ApiOperation("还款工具检查")
    @Deprecated
    public RepayToolCheckResp repayToolCheck(@RequestBody @Valid RepayToolCheckReq repayToolCheckReq) {

        //添加动态流程视图埋点日志
        HashMap<String, String> bizDataMap = Maps.newHashMap();
        if(StringUtils.isNotBlank(repayToolCheckReq.getSceneCode())){
            bizDataMap.put(Constants.STRING_SCENE_CODE,repayToolCheckReq.getSceneCode());
        }
        repayFrontFlowTraceProxy.repayTool(FlowTraceBo.builder().uid(repayToolCheckReq.getUid()).repayLifeToken(repayToolCheckReq.getBizSerial()).bizDataMap(bizDataMap).build());
        
        RepayToolCheckInput repayToolCheckInput = RepayToolCheckInput.builder()
                .uid(repayToolCheckReq.getUid())
                .stageOrderInfoList(ConvertUtils.convertByMapper(repayToolCheckReq.getStageOrderInfoList(), RepayToolCheckStageOrderInfo.class, modelMapper))
                .billNoList(ConvertUtils.convertByMapper(repayToolCheckReq.getBillNoList(), String.class, modelMapper))
                .repayCategory(repayToolCheckReq.getRepayCategory())
                .build();
        return RepayToolCheckResp.builder().repayToolCheckWrapperList(repayToolService.repayToolCheck(repayToolCheckInput)).build();
    }

    @PostMapping("/repayTool/check/v2")
    @ApiOperation("还款工具检查v2")
    public RepayToolCheckV2Resp repayToolCheckV2(@RequestBody @Valid RepayToolCheckV2Req repayToolCheckv2Req) {
        //添加动态流程视图埋点日志
        HashMap<String, String> bizDataMap = Maps.newHashMap();
        if(StringUtils.isNotBlank(repayToolCheckv2Req.getSceneCode())){
            bizDataMap.put(Constants.STRING_SCENE_CODE,repayToolCheckv2Req.getSceneCode());
        }
        repayFrontFlowTraceProxy.repayTool(FlowTraceBo.builder().uid(repayToolCheckv2Req.getUid()).repayLifeToken(repayToolCheckv2Req.getBizSerial()).bizDataMap(bizDataMap).build());

        return repayBizFlowService.repayToolCheckV2(repayToolCheckv2Req);

    }


    @PostMapping("/repayRule/config")
    @ApiOperation("还款规则配置信息")
    @LogAopSlice(logBizKey = "repayfront")
    public RepayRuleConfResp repayRuleConfig(@RequestBody @Valid RepayRuleConfReq repayRuleConfReq) {
        return repayRuleService.repayRuleConfig(repayRuleConfReq);
    }

    @PostMapping("/settleShow/check")
    @ApiOperation("还款结清展示检查")
    @LogAopSlice(logBizKey = "repayfront")
    public SettleShowCheckResp settleShowCheck(@RequestBody @Valid SettleShowCheckReq settleShowCheckReq) {
        return repayRuleService.settleShowCheck(settleShowCheckReq);
    }

}
