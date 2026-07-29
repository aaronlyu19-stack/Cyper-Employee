package cn.caijiajia.repayengine.service.test.utils;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.service.test.data.TestDataStore;
import cn.caijiajia.repayengine.service.test.entity.TestUserInfo;
import org.apache.commons.lang3.StringUtils;

import java.util.function.Function;

/**
 * @author liMingLiang
 * @date 2020/7/6
 */
public class UserUtil {

    public static TestUserInfo getUserByUid(String uid) {
        return getUserByKey(uid, TestUserInfo::getUid);
    }

    public static TestUserInfo getUserByCard(String cardId) {
        return getUserByKey(cardId, TestUserInfo::getCardId);
    }

    private static TestUserInfo getUserByKey(String key, Function<TestUserInfo, String> function) {
        return TestDataStore.userInfoList.stream()
                .filter(repayUserInfo -> StringUtils.equals(key, function.apply(repayUserInfo)))
                .findAny()
                .orElseThrow(() -> new CjjServerException(500, key + ":" + function));
    }
}
