package cn.caijiajia.hbloandeal.service.memoization.apply;

import cn.caijiajia.hbapplycollector.common.resp.feign.UserReapplyInfoResponse;
import cn.caijiajia.hbapplycollector.feignclient.ApplyCollectorFeignClient;
import cn.caijiajia.hbloandeal.bo.UserReapplyInfo;
import cn.caijiajia.hbloandeal.service.memoization.AbstractMemoizationService;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Created by Terry on 2019/4/16.
 */
@Service
public class UserReapplyInfoMemoizationService extends AbstractMemoizationService<String, UserReapplyInfo> {

    @Autowired
    private ApplyCollectorFeignClient applyCollectorFeignClient;

    @Override
    protected UserReapplyInfo calculation(String uid) {
        UserReapplyInfoResponse userReapplyInfo = applyCollectorFeignClient.getUserReapplyInfo(uid);
        if (null == userReapplyInfo) {
            return null;
        }
        return JSONObject.parseObject(JSONObject.toJSONString(userReapplyInfo), UserReapplyInfo.class);
    }
}
