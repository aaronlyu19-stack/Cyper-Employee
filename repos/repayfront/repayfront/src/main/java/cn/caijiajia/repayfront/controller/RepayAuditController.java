package cn.caijiajia.repayfront.controller;

import cn.caijiajia.repayfront.audit.dto.repay.input.RepayAuditElementInfo;
import cn.caijiajia.repayfront.audit.dto.repay.input.RepayAuditResultInput;
import cn.caijiajia.repayfront.audit.dto.repay.output.RepayAuditResultOutput;
import cn.caijiajia.repayfront.audit.dto.repay.output.RepayAuditWhiteListGetOutput;
import cn.caijiajia.repayfront.audit.dto.repay.output.RepayElementPreSubmitOutput;
import cn.caijiajia.repayfront.audit.dto.repay.output.RepayElementSubmitOutput;
import cn.caijiajia.repayfront.audit.service.IRepayAuditService;
import cn.caijiajia.repayfront.common.req.repayaudit.*;
import cn.caijiajia.repayfront.common.resp.repayaudit.*;
import cn.caijiajia.repayfront.common.vo.AuditRecordVo;
import cn.caijiajia.repayfront.constants.TradeStatus;
import cn.caijiajia.repayfront.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayfront.service.flowtrace.RepayFrontFlowTraceProxy;
import cn.caijiajia.repayfront.util.RepayPagingUtils;
import cn.caijiajia.tradecommon.logmonitor.base.LogAopSlice;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import cn.caijiajia.tradecommon.tradeutil.PagingUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/2/25
 */
@RestController
@Api(description = "还款审核")
@RequestMapping("repayAudit")
public class RepayAuditController {

    @Autowired
    private IRepayAuditService repayAuditService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private RepayFrontFlowTraceProxy repayFrontFlowTraceProxy;


    @PostMapping("/preSubmit")
    @ApiOperation("还款审核预提交")
    public RepayAuditPreSubmitResp repayAuditPreSubmit(@RequestBody @Valid RepayAuditPreSubmitReq req) {

        //添加动态流程视图埋点日志
        repayFrontFlowTraceProxy.earlyAudit(FlowTraceBo.builder().uid(req.getUid()).repayLifeToken(req.getBizSerial()).build());
        repayFrontFlowTraceProxy.auditPre(FlowTraceBo.builder().uid(req.getUid()).repayLifeToken(req.getBizSerial()).build());

        List<RepayAuditElementInfo> repayAuditElementInfoList = req.getRepayElementPreSubmitReqList().stream()
            .map(item -> modelMapper.map(item, RepayAuditElementInfo.class))
            .collect(Collectors.toList());
        List<RepayElementPreSubmitOutput> outputList = repayAuditService.repayAuditPreSubmit(
            req.getUid(), req.getBizSerial(), req.getRepayFlowID(), repayAuditElementInfoList);

        if(outputList.stream().anyMatch(item -> RepayElementPreSubmitOutput.PreSubmitStatus.EXCEED_LIMIT == item.getStatus())){
            //添加动态流程视图埋点日志
            repayFrontFlowTraceProxy.earlyAuditInterrupt(FlowTraceBo.builder().uid(req.getUid()).repayLifeToken(req.getBizSerial()).build());
        }
        RepayAuditPreSubmitResp resp = new RepayAuditPreSubmitResp();
        resp.setRepayElementPreSubmitRespList(outputList.stream()
            .map(item -> modelMapper.map(item, RepayAuditPreSubmitResp.RepayElementPreSubmitResp.class))
            .collect(Collectors.toList())
        );
        return resp;
    }

    /**
     * 提前结清审核，只有预审核返回需要人工审核时才需要调此接口，预审核返回通过则不会调此接口审核
     */
    @PostMapping("/submit")
    @ApiOperation("还款审核提交")
    @LogAopSlice(logBizKey = "repayfront")
    public RepayAuditSubmitResp repayAuditSubmit(@RequestBody @Valid RepayAuditSubmitReq req) {
        //添加动态流程视图埋点日志
        repayFrontFlowTraceProxy.earlyAuditSubmit(FlowTraceBo.builder().uid(req.getUid()).repayLifeToken(req.getBizSerial()).build());

        List<RepayAuditElementInfo> repayAuditElementInfoList = req.getRepayElementSubmitReqList().stream()
            .map(item -> modelMapper.map(item, RepayAuditElementInfo.class))
            .collect(Collectors.toList());
        List<RepayElementSubmitOutput> outputList = repayAuditService.repayAuditSubmit(req.getUid(), req.getBizSerial(), req.getRepayFlowID(), repayAuditElementInfoList);

        RepayAuditSubmitResp resp = new RepayAuditSubmitResp();
        resp.setBizSerial(req.getBizSerial());
        resp.setRepayElementSubmitRespList(outputList.stream()
            .map(item -> modelMapper.map(item, RepayAuditSubmitResp.RepayElementSubmitResp.class))
            .collect(Collectors.toList()));
        return resp;
    }

    @PostMapping("/result")
    @ApiOperation("还款审核结果查询")
    @LogAopSlice(logBizKey = "repayfront")
    public RepayAuditResultResp repayAuditResult(@RequestBody @Valid RepayAuditResultReq req) {
        RepayAuditResultInput input = modelMapper.map(req, RepayAuditResultInput.class);
        RepayAuditResultOutput outputList = repayAuditService.repayAuditResult(input);
        PagingResult<AuditRecordVo> recordVoPagingResult = PagingUtils.typedQueryResult(RepayPagingUtils.convertToPagingResult(outputList.getAuditRecordPoList()), po -> modelMapper.map(po, AuditRecordVo.class));
        RepayAuditResultResp resp = new RepayAuditResultResp();
        resp.setAuditRecordVoList(recordVoPagingResult);
        return resp;
    }

    @PostMapping("/whiteList/get")
    @ApiOperation("审核白名单信息获取")
    public RepayAuditWhiteListGetResp whiteListGet(@RequestBody @Valid RepayAuditWhiteListGetReq req) {
        RepayAuditWhiteListGetOutput output = repayAuditService.whiteListContainedByUid(req.getUid(),req.getWhiteType());
        return modelMapper.map(output, RepayAuditWhiteListGetResp.class);
    }

    @PostMapping("/whiteList/update")
    @ApiOperation("白名单信息变更")
    public RepayAuditWhiteListUpdateResp whiteListUpdate(@RequestBody @Valid RepayAuditWhiteListUpdateReq req) {
        repayAuditService.whiteListUpdate(req.getUid(), req.getContained(),req.getOperator(),req.getWhiteType());
        RepayAuditWhiteListUpdateResp resp = new RepayAuditWhiteListUpdateResp();
        resp.setStatus(TradeStatus.SUCCESS.name());
        return resp;
    }
}
