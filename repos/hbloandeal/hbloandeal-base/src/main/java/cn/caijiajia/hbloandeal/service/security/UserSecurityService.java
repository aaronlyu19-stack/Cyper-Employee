package cn.caijiajia.hbloandeal.service.security;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.delegator.UserDelegator;
import cn.caijiajia.user.common.req.VerifySessionReq;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Created by Terry on 2019/11/12.
 */
@Service
public class UserSecurityService {
    @Autowired
    private UserDelegator userDelegator;

    public void verifyToken() {
        userDelegator.getUserBasic(ParameterThreadLocal.getUid(), ParameterThreadLocal.getToken());
    }

    public void verifySession() {
        userDelegator.verifySession(VerifySessionReq.builder()
                .sessionId(ParameterThreadLocal.getSessionId())
                .uid(ParameterThreadLocal.getUid())
                .build());
    }
}
