package cn.caijiajia.repayengine.common;

import cn.caijiajia.repayengine.common.req.PreRepayReq;
import cn.caijiajia.repayengine.common.req.QueryRepayResultReq;
import cn.caijiajia.repayengine.common.req.RepayReq;
import cn.caijiajia.repayengine.common.resp.PreRepayResult;
import cn.caijiajia.repayengine.common.resp.RepayResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/repay")
@Api(value = "还款参与方接口")
public abstract class RepayengineInvoker {

    /**
     * Repayengine preRepay:还款校验接口
     */
    @RequestMapping(value = "/preRepay", method = RequestMethod.POST)
    @ApiOperation("预还款")
    public PreRepayResult preRepay(@Valid @RequestBody PreRepayReq req){
        return null;
    }

    /**
     * Repayengine repay:还款接口
     */
    @RequestMapping(value = "/doRepay", method = RequestMethod.POST)
    @ApiOperation("还款操作")
    public RepayResult repay(@Valid @RequestBody RepayReq req){
        return null;
    }

    /**
     * Repayengine queryReault:还款结果查询接口
     */
    @RequestMapping(value = "/queryRepayResult", method = RequestMethod.POST)
    @ApiOperation("查询还款结果")
    public RepayResult queryRepayReault(@Valid @RequestBody QueryRepayResultReq req){
        return null;
    }
}
