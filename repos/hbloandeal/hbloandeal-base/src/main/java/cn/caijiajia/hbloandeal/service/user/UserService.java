package cn.caijiajia.hbloandeal.service.user;

import cn.caijiajia.hbloandeal.bo.User;
import cn.caijiajia.hbloandeal.delegator.UserDelegator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author shehong
 * @date 2019/6/12
 */
@Service
public class UserService {

    @Autowired
    private UserDelegator userDelegator;

    public String getMobileByUid(String uid){
        User user = userDelegator.getUserInfo(uid);
        if(user != null){
            return user.getMobile();
        }
        return null;
    }

}
