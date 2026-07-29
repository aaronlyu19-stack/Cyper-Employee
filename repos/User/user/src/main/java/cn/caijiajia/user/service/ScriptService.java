package cn.caijiajia.user.service;

import cn.caijiajia.user.dao.UserDao;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ScriptService
 *
 * @author huangchengkang
 * @date 2022/5/24 12:14
 */
@Slf4j
@Service
public class ScriptService {
    @Autowired
    private UserDao userDao;

    /**
     * 注销用户
     * @param uids
     * @return
     */
    public int closeUserByUid(String uids) {
        if (StringUtils.isBlank(uids)){
            return 0;
        }
        List<String> closeUids = Arrays.stream(uids.split(","))
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        return userDao.updateUserStatusClosedByUidBatch(closeUids);
    }

    /**
     * 注销用户
     * @param mobiles
     * @return
     */
    public int closeUserByMobile(String mobiles) {
        if (StringUtils.isBlank(mobiles)){
            return 0;
        }
        List<String> closeMobiles = Arrays.stream(mobiles.split(","))
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        return userDao.updateUserStatusClosedByMobileBatch(closeMobiles);
    }
}
