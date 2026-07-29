package cn.sunline;

import cn.caijiajia.framework.logcontrol.HttpLogControlConfig;
import cn.caijiajia.framework.logcontrol.HttpLogItem;
import cn.sunline.cls.base.facility.aspect.methodlog.MethodLog;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 借据查询接口
 * @Author: Qin Ling
 * @Description: 借据查询接口
 * @Date:Create：in 2020/9/19 18:17
 */
@Api(value="借据查询接口")
@RestController
public class TnqBillController {

    private final static String tnqBill = "tnqBill";

    @Autowired
    private ControllerHandler controllerHandler;

    @ApiOperation(value="借据查询接口")
    @PostMapping(value = "/tnqBill", produces = "application/json;charset=UTF-8")
    @MethodLog
    @HttpLogControlConfig(excludesFromAll = {HttpLogItem.responseBody})
    public TNQBillResp tnqBill(@RequestBody TNQBillReq req) {
        return controllerHandler.handler(tnqBill, req, TNQBillResp.class);
    }

}
