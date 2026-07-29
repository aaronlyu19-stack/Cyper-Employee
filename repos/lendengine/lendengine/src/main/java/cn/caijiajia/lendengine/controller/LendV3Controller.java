package cn.caijiajia.lendengine.controller;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.flowtrace.aspect.FlowTraceContextThreadLocal;
import cn.caijiajia.lendengine.aspect.CostTimeAopSlice;
import cn.caijiajia.lendengine.common.constant.LendEngineServiceMapConstant;
import cn.caijiajia.lendengine.common.constant.LoanServiceMapLeSceneEnum;
import cn.caijiajia.lendengine.common.preloan.PreLendExecutionReq;
import cn.caijiajia.lendengine.common.req.*;
import cn.caijiajia.lendengine.common.resp.LendMatchV2Resp;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.common.resp.NetworkProxyRouteResp;
import cn.caijiajia.lendengine.lendcommonservice.service.middleware.logmonitor.lendfirstbarrier.LendFirstNodeCode;
import cn.caijiajia.lendengine.service.lend.light.LightLendRouteService;
import cn.caijiajia.lendengine.service.lend.v3.LendRouteV3Service;
import cn.caijiajia.lendengine.service.lend.v4.dto.input.LendMatchV2Input;
import cn.caijiajia.lendengine.service.lend.v4.dto.output.LendMatchV2Output;
import cn.caijiajia.lendengine.service.lend.v4.service.LendMatchV2Service;
import cn.caijiajia.lendengine.service.lend.v4.util.LendMatchV2Builder;
import cn.caijiajia.lendengine.service.networkproxy.NetworkProxyService;
import cn.caijiajia.lendengine.service.networkproxy.dto.NetworkProxyCodeReq;
import cn.caijiajia.lendengine.service.networkproxy.dto.NetworkProxyCodeResp;
import cn.caijiajia.lendengine.service.prelend.PreLoanManageService;
import cn.caijiajia.tradecommon.logmonitor.base.LogAopSlice;
import cn.caijiajia.tradecommon.logmonitor.service.barriertrack.StepBarrierTracker;
import com.google.common.collect.Maps;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/lendV3")
@Slf4j
@Api(tags = {"丘比特路由"})
public class LendV3Controller {

    @Autowired
    LendRouteV3Service lendRouteV3Service;

    @Autowired
    private LendMatchV2Service lendMatchV2Service;

    @Autowired
    private LightLendRouteService lightLendRouteService;

    @Autowired
    private NetworkProxyService networkProxyService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private PreLoanManageService preLoanManageService;

    @LogAopSlice(logBizKey = "le_facade_lend_match", traceCostTime = true, trackStepBarrier = true)
    @PostMapping("/lendMatchV2")
    @ApiOperation("借款方案获取-V2")
    @CostTimeAopSlice
    public LendMatchV2Resp lendMatchV2(@Valid @RequestBody LendMatchV2Req lendMatchV2Req) {
        lendMatchV2Req.setVersion("v2");
        StepBarrierTracker.stepNode(LendFirstNodeCode.lendengine_lendMatch_start);
        LendMatchV2Input input = modelMapper.map(lendMatchV2Req, LendMatchV2Input.class);
        LendMatchV2Output output = lendMatchV2Service.lendMatchV2(input);
        LendMatchV2Resp lendMatchV2Resp = modelMapper.map(output, LendMatchV2Resp.class);
        LendMatchV2Builder.assembleLendMatchV2Resp(lendMatchV2Resp, output);
        return lendMatchV2Resp;
    }

    @LogAopSlice(logBizKey = "le_heavy_lend_route", traceCostTime = true)
    @GetMapping("/lendRoute")
    @ApiOperation("借款路由-丘比特")
    @CostTimeAopSlice
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_TRIAL_SCHEME_HEAVY_ROUTE_STRATEGY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public LendRouteV3Resp lendRoute(@FlowNodeBizData(type = ContextBizDataType.PROXY) LendRouteV3Req lendRouteV3Req) {
        Map<String, String> bizData = Maps.newHashMap();
        bizData.put("lendRoutType", LoanServiceMapLeSceneEnum.HEAVY_LEND_ROUTE_TRIAL.getCode());
        FlowTraceContextThreadLocal.addBizData(bizData);
        LendRouteV3Resp lendRouteV3Resp = lendRouteV3Service.lendRoute(lendRouteV3Req);
        return lendRouteV3Resp;
    }

    @LogAopSlice(logBizKey = "le_light_lend_route", traceCostTime = true)
    @PostMapping("/lightLendRoute")
    @ApiOperation("借款路由-轻资产")
    public LendRouteV3Resp lendRoute(@RequestBody LightLendRouteReq lightLendRouteReq) {
        return lightLendRouteService.lendRoute(lightLendRouteReq);
    }

    @LogAopSlice(logBizKey = "le_network_proxy_route", traceCostTime = true)
    @PostMapping("/networkProxyRoute")
    @ApiOperation("网络代理路由")
    public NetworkProxyRouteResp networkProxyRoute(@RequestBody NetworkProxyRouteReq req) {
        NetworkProxyCodeReq input = modelMapper.map(req, NetworkProxyCodeReq.class);
        NetworkProxyCodeResp networkProxyCodeResp = networkProxyService.fetchProxyCode(input);
        return modelMapper.map(networkProxyCodeResp, NetworkProxyRouteResp.class);
    }

    @RequestMapping(value = "/hasPreLoan/{uid}", method = RequestMethod.GET)
    @ApiOperation("是否存在预借款订单")
    public Boolean hasPreLoanInfo(@PathVariable("uid") String uid) {
        return preLoanManageService.hasPreLoanRequest(uid);
    }

    @PostMapping("/execution/preLoan")
    @ApiOperation("执行借款-预借款")
    public void preLoanExecution(@RequestBody PreLendExecutionReq req) {
        preLoanManageService.runBizFlow(req, null);
    }

    @ApiOperation("预借款用户数据清洗")
    @RequestMapping(value = "/preLoan/{uid}", method = RequestMethod.DELETE)
    public String preLoanDataClear(@PathVariable String uid) {
        return preLoanManageService.dataClear(uid);
    }

    @RequestMapping(value = "/hasPreLoanRecordsInProcess/{uid}", method = RequestMethod.GET)
    @ApiOperation("是否存在进行中的预借款订单")
    public Boolean hasPreLoanRecordsInProcess(@PathVariable("uid") String uid) {
        return preLoanManageService.hasPreLoanRecordsInProcess(uid);
    }
}
