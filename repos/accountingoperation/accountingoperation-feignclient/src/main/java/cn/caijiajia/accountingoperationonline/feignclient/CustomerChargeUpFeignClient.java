package cn.caijiajia.accountingoperationonline.feignclient;

import cn.caijiajia.accountingoperation.common.req.ChargeUpLogsReq;
import cn.caijiajia.accountingoperation.common.req.EditChargeUpRecordReq;
import cn.caijiajia.accountingoperation.common.resp.ChargeUpLogsResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import javax.validation.Valid;

/**
 * 挂帐FeignClient
 */
@FeignClient(name = "accountingoperationonline", path = "/accountingoperationonline")
public interface CustomerChargeUpFeignClient {
    /**
     * 挂账查询
     * @param chargeUpLogsReq 查询请求体
     * @return 结果
     */
    @ApiOperation("挂账查询")
    @RequestMapping(value = "/customerChargeUp/chargeUpLogs", method = RequestMethod.POST)
    ChargeUpLogsResp chargeUpLogs(@RequestBody @Valid ChargeUpLogsReq chargeUpLogsReq);


    /**
     * 挂账记录修改并解锁
     * @param editChargeUpRecordReq editChargeUpRecordReq
     */
    @ApiOperation("挂账记录修改")
    @RequestMapping(value = "/customerChargeUp/editChargeUpRecord", method = RequestMethod.POST)
    void editChargeUpRecord(@RequestBody @Valid EditChargeUpRecordReq editChargeUpRecordReq);
}
