package cn.sunline.feignclient;

import cn.sunline.cls.own.service.api.tnm.proto.ClsStmtFixReq;
import cn.sunline.cls.own.service.api.tnm.proto.ClsStmtFixResp;
import cn.sunline.cls.own.service.api.tnm.proto.PreCutDayTagFixReq;
import cn.sunline.cls.own.service.api.tnm.proto.PreCutDayTagFixResp;
import cn.sunline.feignclient.model.tnm.TermFixReqFeign;
import cn.sunline.feignclient.model.tnm.TermFixRespFeign;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

/**
 * 数据自动修复接神灯平台
 */
@FeignClient(name = "loancore")
public interface AutoFixClient {

    @ResponseBody
    @RequestMapping(value = "/loancore/autoFix/saveTermFix", method = RequestMethod.POST)
    TermFixRespFeign tnqContract(@RequestBody TermFixReqFeign req);

    @ApiOperation(value="自动修复预处理标示")
    @PostMapping(value = "/autoFix/autoFixPreCutTag", produces = "application/json;charset=UTF-8")
    PreCutDayTagFixResp autoFixPreCutTag(@RequestBody PreCutDayTagFixReq req);

    @ApiOperation(value="修复账期还款状态")
    @PostMapping(value = "/autoFix//fixClsStmRepayStatus", produces = "application/json;charset=UTF-8")
    ClsStmtFixResp fixClsStmRepayStatus(@RequestBody ClsStmtFixReq req);

}
