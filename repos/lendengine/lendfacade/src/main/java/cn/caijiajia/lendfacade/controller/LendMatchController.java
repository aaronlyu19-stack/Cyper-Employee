package cn.caijiajia.lendfacade.controller;

import cn.caijiajia.lendengine.common.bo.LendRouteVersionEnum;
import cn.caijiajia.lendengine.common.req.LendConfirmReq;
import cn.caijiajia.lendengine.common.req.LendSubmitReq;
import cn.caijiajia.lendengine.common.resp.LendConfirmResp;
import cn.caijiajia.lendengine.feignclient.LendFeignClient;
import cn.caijiajia.lendfacade.common.req.LendConfirmRequest;
import cn.caijiajia.lendfacade.common.req.LendMatchRequest;
import cn.caijiajia.lendfacade.common.req.LendRouteRequest;
import cn.caijiajia.lendfacade.common.req.LendSubmitRequest;
import cn.caijiajia.lendfacade.common.resp.LendConfirmResponse;
import cn.caijiajia.lendfacade.common.resp.LendMatchResponse;
import cn.caijiajia.lendfacade.common.resp.LendRouteResponse;
import cn.caijiajia.lendfacade.common.resp.LendSubmitResponse;
import cn.caijiajia.lendfacade.service.ILendMatchService;
import cn.caijiajia.tradecommon.logmonitor.base.LogAopSlice;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/lendfacade")
@Slf4j
@Api(tags = {"借款门面服务"})
public class LendMatchController {

    @Autowired
    private LendFeignClient lendFeignClient;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private ILendMatchService lendMatchService;


    /**
     * 调用风险阻断、资方路由
     *
     * @param lendMatchRequest
     * @return
     */
    @LogAopSlice(logBizKey = "le_facade_lend_match", traceCostTime = true,trackStepBarrier = true)
    @PostMapping("/lend_match")
    @ApiOperation("借款撮合")
    public LendMatchResponse lendMatch(@Valid @RequestBody LendMatchRequest lendMatchRequest) {
        LendMatchResponse matchResponse = lendMatchService.lendMatch(lendMatchRequest);
        return matchResponse;
    }

    @LogAopSlice(logBizKey = "le_facade_lend_route")
    @PostMapping("/lend_route")
    @ApiOperation("借款路由")
    public LendRouteResponse lendRoute(@Valid @RequestBody LendRouteRequest request) {
        LendRouteResponse response = lendMatchService.lendRoute(request);
        return response;
    }

    /**
     * 借款提交
     *
     * @param request
     * @return
     */
    @PostMapping("/lend_submit")
    @ApiOperation("借款提交")
    public LendSubmitResponse submitLend(@Valid @RequestBody LendSubmitRequest request) {
        LendSubmitResponse response = modelMapper.map(lendFeignClient.submitLend(modelMapper.map(request, LendSubmitReq.class)), LendSubmitResponse.class);

        // 从数据库表查询
        response.setExecutionItemList(lendMatchService.queryLendExecutionItem(request.getBizSerial()));
        return response;
    }

    /**
     * 确认借款数据
     *
     * @param request
     * @return
     */
    @RequestMapping(value = "/lend_confirm", method = RequestMethod.POST)
    @ApiOperation("借款确认")
    public LendConfirmResponse confirmLend(@Valid @RequestBody LendConfirmRequest request) {
        LendConfirmReq lendConfirmReq = modelMapper.map(request, LendConfirmReq.class);
        lendConfirmReq.setRouteVersion(LendRouteVersionEnum.V3.name());
        LendConfirmResp confirmResp = lendFeignClient.confirmLend(lendConfirmReq);
        return modelMapper.map(confirmResp, LendConfirmResponse.class);
    }


}


