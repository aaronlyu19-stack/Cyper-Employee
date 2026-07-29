package cn.caijiajia.user.service.userBasicV2;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.user.common.constant.ErrorCodes;
import cn.caijiajia.user.common.constant.ErrorMsgs;
import cn.caijiajia.user.service.UserService;
import cn.caijiajia.user.utils.parallel.ParallelResult;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

/**
 * Created by maoxiaofeng on 2020/2/26.
 */
@Service
public class UserServiceV2 {

    @Value("${user.systemusertoken}")
    private String systemUserToken;

    @Resource
    private VerifyTokenFunction verifyTokenFunction;

    @Resource
    private BasicInfoFunction basicInfoFunction;

    @Resource
    private UserService userService;

    /**
     * 验证token
     * @param uid uid
     * @param userToken token
     * @param verifyUserClosed 是否需要验证用户已经注销。
     */
    public void verifyToken(String uid, String userToken , boolean verifyUserClosed) {

        if (StringUtils.isBlank(uid)) {
            throw new CjjClientException(ErrorCodes.ERR_UID_IS_NULL, "uid 不能为空", "uid 不能为空");
        }
        // 系统用户不需要验证token
        if (systemUserToken == null || !systemUserToken.equals(userToken)) {
            if(verifyUserClosed){
                // 校验用户是否注销。
                userService.verifyUserToken(uid, userToken);
            }else{
                // 不校验用户是否注销，只校验token是否正确。
                userService.decryptAndVerify(uid, userToken);
            }
        }
    }

    /**
     * 获取用户基本信息
     */
    public Map<String, Object> getUserBasicV2() {

        // 校验token
        ParallelResult<String> tokenResult = verifyTokenFunction.execute(null);
        // 获取身份信息
        ParallelResult<Map> parallelResult = basicInfoFunction.execute(null);

        // 验签结果
        try {
            tokenResult.getResult();
        } catch (Exception e) {
            throw new CjjClientException(ErrorCodes.ERR_USER_TOKEN_VERIFY, "验证token失败");
        }

        // 用户数据信息结果
        try {
            Map basicInfo = parallelResult.getResult();
            if(MapUtils.isEmpty(basicInfo)){
                throw new CjjClientException(ErrorCodes.ERR_USER_NOT_EXISTS, ErrorMsgs.ERR_USER_NOT_EXISTS, "uid:" + ParameterThreadLocal.getUid());
            }
            return basicInfo;
        } catch (Exception e) {
            throw new CjjClientException(ErrorCodes.ERR_USER_USER_BASIC_INFO, "用户信息获取异常");
        }
    }
}
