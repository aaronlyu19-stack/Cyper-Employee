package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.delegator.UserDelegator;
import cn.caijiajia.user.common.req.VerifySessionReq;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CcpBaseService {
    @Autowired
    private UserDelegator userDelegator;

    public void verifySession(){
        String uid = ParameterThreadLocal.getUid();
        String sessionId = ParameterThreadLocal.getSessionId();
        userDelegator.verifySession(VerifySessionReq.builder().sessionId(sessionId).uid(uid).build());
    }

    public void verifyToken(){
        String uid = ParameterThreadLocal.getUid();
        String token = ParameterThreadLocal.getToken();
        if (StringUtils.isNotBlank(uid)) {
            userDelegator.getUserBasic(uid, token);
        }
    }
}
