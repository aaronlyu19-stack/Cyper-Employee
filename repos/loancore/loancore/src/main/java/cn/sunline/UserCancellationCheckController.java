package cn.sunline;

import cn.sunline.cls.base.service.api.tnq.proto.UserCancellationCheckReq;
import cn.sunline.cls.base.service.api.tnq.proto.UserCancellationCheckResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * desc:用户注销判断接口
 *
 * @author 1+7
 * @date 2025/9/11 10:37 AM
 */
@Api(value="借据查询接口")
@RestController
public class UserCancellationCheckController {

    private final static String serviceId = "userCancellationCheck";

    @Autowired
    private ControllerHandler controllerHandler;

    /**
     * 用户注销流程贷款摘要查询
     *
     * @param req 用户UID
     * @return UserCancellationCheckResp 是否可注销及对应借据信息
     */
    @ApiOperation(value = "客户注销判断接口")
    @PostMapping(value = "/userCancellationCheck", produces = "application/json;charset=UTF-8")
    public UserCancellationCheckResp loanSummaryForCancellation(@RequestBody UserCancellationCheckReq req) {
        return controllerHandler.handler(serviceId, req, UserCancellationCheckResp.class);
    }

}
