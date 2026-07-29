package cn.sunline.feignclient;

import cn.sunline.cls.own.service.api.tnt.proto.StmtDetailQueryReq;
import cn.sunline.cls.own.service.api.tnt.proto.StmtDetailQueryResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import cn.sunline.feignclient.model.tnt.TNTStmtQueryReqFeign;
import cn.sunline.feignclient.model.tnt.TNTStmtQueryRespFeign;

/**
 * 账单查询接口
 */
@FeignClient(name = "loancore")
public interface StmtQueryClient {

    @ResponseBody
    @RequestMapping(value = "/loancore/tntStmtQuery", method = RequestMethod.POST)
    TNTStmtQueryRespFeign tntStmtQueryGroup(@RequestBody TNTStmtQueryReqFeign req);

    /**
     * 账单查询(新)
     *
     * @param req
     * @return
     */
    @ResponseBody
    @RequestMapping(value = "/loancore/tnt/stmtDetailQuery", method = RequestMethod.POST)
    StmtDetailQueryResp tntStmtDetailQuery(@RequestBody StmtDetailQueryReq req);
}
