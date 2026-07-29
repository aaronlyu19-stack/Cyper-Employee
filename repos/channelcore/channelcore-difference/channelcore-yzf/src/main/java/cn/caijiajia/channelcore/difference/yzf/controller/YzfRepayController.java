package cn.caijiajia.channelcore.difference.yzf.controller;

import cn.caijiajia.channelcore.difference.yzf.service.YzfRepayService;
import cn.caijiajia.channelcore.entity.webvo.defaults.YzfWithHoldApplyResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.YzfWithHoldResultResp;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static cn.caijiajia.channelcore.difference.yzf.constants.YzfSystemConstant.RouteName_Code;
import static cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME;

/**
 * 翼支付（甜橙） 代扣
 */
@RestController
@RequestMapping("/tcjr")
public class YzfRepayController {

    @Autowired
    private YzfRepayService yzfRepayService;


    @ApiOperation("代扣申请")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "orderNo", value = "借据号", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "deductSeqNo", value = "申请流水号", required = true, dataType = "String", paramType = "query")
    })
    @RequestMapping(value = "/withHoldApply",method = RequestMethod.GET)
    public YzfWithHoldApplyResp withHoldApply(@RequestParam("orderNo") String orderNo, @RequestParam("deductSeqNo") String deductSeqNo){
        HttpReqContextLocal.creation() ;
        HttpReqContextLocal.getArgs().put(HANDLER_REQUESTROUTENAME, RouteName_Code);
        return yzfRepayService.withHoldApply(orderNo,deductSeqNo);
    }


    @ApiOperation("代扣结果查询")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "orderNo", value = "借据号", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "deductSeqNo", value = "申请流水号", required = true, dataType = "String", paramType = "query")
    })
    @RequestMapping(value = "/withHoldResult",method = RequestMethod.GET)
    public YzfWithHoldResultResp withHoldResult(@RequestParam("orderNo") String orderNo, @RequestParam("deductSeqNo") String deductSeqNo){
        HttpReqContextLocal.creation() ;
        HttpReqContextLocal.getArgs().put(HANDLER_REQUESTROUTENAME, RouteName_Code);
        return yzfRepayService.withHoldResult(orderNo,deductSeqNo);
    }



}
