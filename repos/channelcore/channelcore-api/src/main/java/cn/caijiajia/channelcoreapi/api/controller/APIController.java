package cn.caijiajia.channelcoreapi.api.controller;


import cn.caijiajia.channelcoreapi.api.handler.bean.contract.ContractListQueryReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.contract.ContractListQueryResp;
import cn.caijiajia.channelcoreapi.api.handler.bean.lend.*;
import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepayPlanQueryReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepayPlanQueryResp;
import cn.caijiajia.channelcoreapi.api.handler.contract.ContractListApiHandlerImpl;
import cn.caijiajia.channelcoreapi.api.handler.lend.LendResultQueryApiHandlerImpl;
import cn.caijiajia.channelcoreapi.api.handler.lend.LendSubmitApiHandlerImpl;
import cn.caijiajia.channelcoreapi.api.handler.lend.LendTrialApiHandlerImpl;
import cn.caijiajia.channelcoreapi.api.handler.repay.RepayPlanQueryApiHandlerImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;


/**
 * 渠道API 接口管理
 */
@Api(value = "channelcore")
@RestController
public class APIController {

    @Autowired
    private LendTrialApiHandlerImpl lendTrialApiHandler;

    @Autowired
    private LendSubmitApiHandlerImpl lendSubmitApiHandler;


    @Autowired
    private RepayPlanQueryApiHandlerImpl repayPlanQueryApiHandler;

    @Qualifier("contractListApiHandlerImpl")
    @Autowired
    private ContractListApiHandlerImpl contractListApiHandler;

    @Autowired
    private LendResultQueryApiHandlerImpl lendResultQueryApiHandler;

//    ====借款====

    @ApiOperation(value = "借款试算")
    @RequestMapping(value = "/lend/trial", method = RequestMethod.POST)
    public LendTrialResp handle(LendTrialReq lendTrialReq) {
        return lendTrialApiHandler.handle(lendTrialReq);
    }

    @ApiOperation(value = "借款提交")
    @RequestMapping(value = "/lend/submit", method = RequestMethod.POST)
    public LendSubmitResp handle(LendSubmitReq lendSubmitReq) {
        return lendSubmitApiHandler.handle(lendSubmitReq);
    }

    @ApiOperation(value = "借款结果查询")
    @RequestMapping(value = "/lend/query/result", method = RequestMethod.POST)
    public LendResultQueryResp handle(LendResultQueryReq lendResultQueryReq) {
        return lendResultQueryApiHandler.handle(lendResultQueryReq);
    }


    @ApiOperation(value = "还款计划查询")
    @RequestMapping(value = "/repay/query/plan", method = RequestMethod.POST)
    public RepayPlanQueryResp handle(RepayPlanQueryReq repayPlanQueryReq) {
        return repayPlanQueryApiHandler.handle(repayPlanQueryReq);
    }


    @ApiOperation(value = "协议查询")
    @RequestMapping(value = "/contract/query", method = RequestMethod.POST)
    public ContractListQueryResp handle(ContractListQueryReq contractListQueryReq) {
        return contractListApiHandler.handle(contractListQueryReq);
    }


}
