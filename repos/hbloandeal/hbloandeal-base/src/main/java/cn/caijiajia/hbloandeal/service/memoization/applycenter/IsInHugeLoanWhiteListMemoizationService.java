package cn.caijiajia.hbloandeal.service.memoization.applycenter;

import cn.caijiajia.hbloandeal.delegator.ApplyCenterFeignClient;
import cn.caijiajia.hbloandeal.service.memoization.AbstractMemoizationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Created by Terry on 2019/4/16.
 */
@Service
public class IsInHugeLoanWhiteListMemoizationService extends AbstractMemoizationService<String, Boolean> {

    @Autowired
    private ApplyCenterFeignClient applyCenterFeignClient;

    @Override
    protected Boolean calculation(String uid) {
        //return acHugeLoanRpc.isInWhiteList(uid);
        return applyCenterFeignClient.isInWhiteList(uid);
    }
}
