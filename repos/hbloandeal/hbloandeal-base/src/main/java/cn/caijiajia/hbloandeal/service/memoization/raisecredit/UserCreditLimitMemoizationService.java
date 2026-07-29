package cn.caijiajia.hbloandeal.service.memoization.raisecredit;

import cn.caijiajia.hbloandeal.delegator.RaisecreditFeignClient;
import cn.caijiajia.hbloandeal.service.memoization.AbstractMemoizationService;
import cn.caijiajia.raisecredit.common.resp.LightAuditDetailResp;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Created by Terry on 2019/4/16.
 */
@Service
public class UserCreditLimitMemoizationService extends AbstractMemoizationService<String, LightAuditDetailResp> {

    @Autowired
    private RaisecreditFeignClient raisecreditFeignClient;

    @Override
    protected LightAuditDetailResp calculation(String uid) {
        return raisecreditFeignClient.getUserCreditLimit(uid);
    }
}
