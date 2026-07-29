package cn.caijiajia.hbloandeal.service.mainpage.memoization;

import cn.caijiajia.hbloandeal.bo.UserStatusBo;
import cn.caijiajia.hbloandeal.service.mainpage.UserStatusHandler;
import cn.caijiajia.hbloandeal.service.memoization.AbstractMemoizationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Created by Terry on 2019/12/11.
 */
@Service
public class UserStatusMemoizationService extends AbstractMemoizationService<String, UserStatusBo> {

    @Autowired
    private UserStatusHandler userStatusHandler;

    @Override
    protected UserStatusBo calculation(String uid) {
        return userStatusHandler.getUserStatus(uid, true);
    }
}
