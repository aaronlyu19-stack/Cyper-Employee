package cn.caijiajia.user.service.userBasicV2;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.user.common.constant.ErrorCodes;
import cn.caijiajia.user.service.UserService;
import cn.caijiajia.user.utils.parallel.ParallelExecuteUtil;
import cn.caijiajia.user.utils.parallel.ParameterThreadLocalUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

/**
 * Created by maoxiaofeng on 2020/2/26.
 */
@Service
public class VerifyTokenFunction extends ParallelExecuteUtil<String, Void> {

    @Value("${user.systemusertoken}")
    private String systemUserToken;

    @Resource
    private UserService userService;

    @Override
    public String function(Void param) {

        Map<String, Object> allParamsMap = ParameterThreadLocalUtils.getAllParamsMap();
        String uid = String.valueOf(allParamsMap.get(ParameterThreadLocalUtils.PARAM_UID));
        String userToken = String.valueOf(allParamsMap.get(ParameterThreadLocalUtils.PARAM_TOKEN));

        if (StringUtils.isBlank(uid)) {
            throw new CjjClientException(ErrorCodes.ERR_UID_IS_NULL, "uid 不能为空", "uid 不能为空");
        }
        // 系统用户不需要验证token
        if (systemUserToken == null || !systemUserToken.equals(userToken)) {
            userService.verifyUserToken(uid, userToken);
        }
        return "SUCCESS";
    }
}
