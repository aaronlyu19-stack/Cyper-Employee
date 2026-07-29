package cn.caijiajia.hbloandeal.service.mainpage;

import cn.caijiajia.hbloandeal.service.mainpage.memoization.LimitDetailMemoizationService;
import cn.caijiajia.lendengine.common.resp.LimitDetailResp;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 获取用户额度信息
 *
 * @author wangtingting
 */
@Service
public class UserLimitHandler {

    @Autowired
    private LimitDetailMemoizationService limitDetailMemoizationService;

    public LimitDetailResp getUserLimit(String uid) {
        return limitDetailMemoizationService.get(uid);
    }
}
