package cn.caijiajia.repayengine.controller;


import cn.caijiajia.repayengine.common.req.RepayApplyResultReq;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
import cn.caijiajia.repayengine.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayengine.service.flowtrace.RepayFlowTraceProxy;
import cn.caijiajia.repayengine.service.gray.IGrayRouteService;
import cn.caijiajia.repayengine.service.repay.IRepayApplyBizFlowService;
import cn.caijiajia.repayengine.service.repay.IRepayApplySubmitService;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayApplyResultOutput;
import cn.caijiajia.tradecommon.logmonitor.base.LogAopSlice;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * @author liMingLiang
 * @date 2018/11/27
 */
@Slf4j
@RestController
@RequestMapping("/repay")
@Api(description = "还款申请相关操作")
public class RepayApplyController {

    @Autowired
    private IRepayApplySubmitService repayApplySubmitService;
    @Autowired
    private IRepayApplyBizFlowService repayApplyBizFlowService;
    @Autowired
    private IGrayRouteService grayRouteService;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private RepayFlowTraceProxy repayFlowTraceProxy;

    @ApiOperation("还款申请统一提交入口")
    @RequestMapping(value = "/apply_submit", method = RequestMethod.POST)
    @LogAopSlice(logBizKey = "repayengine")
    public RepayApplySubmitResp repayApplySubmit(@Valid @RequestBody RepayApplySubmitReq req) {
        //添加还款视图埋点
        repayFlowTraceProxy.dealRepay(FlowTraceBo.builder().uid(req.getUid()).repayLifeToken(req.getBizSerial()).build());
        //通过灰度规则选择需要调用的还款提交接口
        grayRouteService.preRepayApply(req);
        //调用还款灰度提交接口
        RepayApplySubmitResp resp = repayApplyBizFlowService.repayApply(req);
        //还款提交结果后处理并返回
        return postRepayApply(req, resp);
    }


    @ApiOperation("还款申请结果查询")
    @RequestMapping(value = "/apply_result", method = RequestMethod.GET)
    @LogAopSlice(logBizKey = "repayengine")
    public RepayApplyResultResp repayApplyResult(RepayApplyResultReq req) {
        RepayApplyResultOutput output = repayApplySubmitService.repayApplyResult(req.getRepayApplyNo(), req.getBizSerial());
        if (output == null) {
            return null;
        }
        return modelMapper.map(output, RepayApplyResultResp.class);
    }

    
    /**
    /**
     * 还款提交时信息后处理
     *
     * @param resp
     * @return 丢还款结果进行一定的组装扩展
     */
    private RepayApplySubmitResp postRepayApply(RepayApplySubmitReq req, RepayApplySubmitResp resp) {
        resp.setBizSeries(req.getBizSerial());
        return resp;
    }



}


