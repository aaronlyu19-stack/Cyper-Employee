package cn.caijiajia.user.service;

import cn.caijiajia.mvc.constants.GlobalErrorResponseConstants;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.user.common.constant.ErrorCodes;
import cn.caijiajia.user.common.constant.ErrorMsgs;
import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.common.constant.UserConstants;
import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.configuration.SwitchConfig;
import cn.caijiajia.user.dao.UserDao;
import cn.caijiajia.user.domain.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class ClosedUserService {

    @Autowired
    private Configs configs;

    @Autowired
    private SwitchConfig switchConfig;

    @Autowired
    private UserDao userDao;

    /**
     * 注销用户校验session抛异常抛异常
     */
    public void validate(String uid) {
        User user = userDao.findOneByUid(uid);

        if (Objects.equals(switchConfig.getCloseUserReturnLoginPage(), 1)) {
            // 生产应该始终走这里，如果用户不存在或注销，返回1006
            // 测试点
            if (user == null
                    || Meta.Status.CLOSED.equals(user.getStatus())
                    || Meta.Status.CHANGE_MOBILE.equals(user.getStatus())
                    || Meta.Status.API_REPLACE.equals(user.getStatus())
                    || Meta.Status.MOBILE_INVALID.equals(user.getStatus())) {
                throw new CjjClientException(GlobalErrorResponseConstants.SESSION_TIMEOUT_ERROR_CODE, GlobalErrorResponseConstants.SESSION_TIMEOUT_ERROR_MESSAGE);
            }
        }else{

            if (user != null && Meta.Status.CLOSED.equals(user.getStatus())) {
                if (UserConstants.USER_CANCEL_RE_REGISTER_SWITCH_ON == configs.getUserCancelReRegisterSwitch()) {
                    throw new CjjClientException(ErrorCodes.ERR_ACCOUNT_CANCEL, ErrorMsgs.ERR_ACCOUNT_CANCEL);
                } else {
                    throw new CjjClientException(ErrorCodes.ERR_ACCOUNT_CLOSED, ErrorMsgs.ERR_ACCOUNT_CLOSED);
                }
            }

        }



    }

}
