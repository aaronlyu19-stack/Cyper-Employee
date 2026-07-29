package cn.sunline.feignclient;

import cn.sunline.feignclient.model.tnq.UserCancellationCheckFeign;
import cn.sunline.feignclient.model.tnq.UserCancellationCheckReqFeign;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/9/11 2:39 PM
 */
@FeignClient(name = "loancore")
public interface UserCancellationCheckClient {

    /**
     * 用户注销流程贷款摘要查询
     *
     * @param req 用户UID
     * @return UserCancellationCheckResp 是否可注销及对应借据信息
     */
    @ResponseBody
    @PostMapping("/loancore/userCancellationCheck")
    UserCancellationCheckFeign loanSummaryForCancellation(@RequestBody UserCancellationCheckReqFeign req);
}
