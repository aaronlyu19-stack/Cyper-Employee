package cn.caijiajia.accountingoperation.controller;

import cn.caijiajia.accountingoperation.common.req.ChargeUpLogsReq;
import cn.caijiajia.accountingoperation.common.req.EditChargeUpRecordReq;
import cn.caijiajia.accountingoperation.common.resp.ChargeUpLogsResp;
import cn.caijiajia.accountingoperation.service.chargeup.ChargeUpService;
import cn.caijiajia.accountingoperation.util.Checker;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * Date:2018/11/20
 * Time:上午11:04
 *
 * @author:lilongsheng
 */
@Api(description = "客户发起挂销账")
@RestController
@RequestMapping(value = "/customerChargeUp")
public class CustomerChargeUpController {

    @Autowired
    private ChargeUpService chargeUpService;

    /**
     * 挂账查询_robot
     * @param chargeUpLogsReq 查询请求体
     * @return 结果
     */
    @ApiOperation("挂账查询")
    @RequestMapping(value = "/chargeUpLogs", method = RequestMethod.POST)
    public ChargeUpLogsResp chargeUpLogs(@RequestBody @Valid ChargeUpLogsReq chargeUpLogsReq) {
        return chargeUpService.chargeUpLogs(chargeUpLogsReq);
    }


    /**
     * 挂账记录修改并解锁
     * @param editChargeUpRecordReq 修改请求体
     */
    @ApiOperation("挂账记录修改")
    @RequestMapping(value = "/editChargeUpRecord", method = RequestMethod.POST)
    public void editChargeUpRecord(@RequestBody @Valid EditChargeUpRecordReq editChargeUpRecordReq) {
        Checker.checkArgument(StringUtils.isBlank(editChargeUpRecordReq.getRemark())||
                editChargeUpRecordReq.getRemark().length()<=100,"备注最长不得超过100字符");
        chargeUpService.editChargeUpRecordFlow(editChargeUpRecordReq);
    }

}
