package cn.caijiajia.hbloandeal.service.memoization.raisecredit;

import cn.caijiajia.hbloandeal.service.memoization.AbstractMemoizationService;
import cn.caijiajia.hbloandeal.service.raisecredit.RaiseCreditService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Created by Terry on 2019/4/16.
 */
@Service
public class LimitLiftableMemoizationService extends AbstractMemoizationService<String, Boolean> {

    @Autowired
    private RaiseCreditService raiseCreditService;

    @Override
    protected Boolean calculation(String uid) {
        return raiseCreditService.canAddLimit(uid);
    }
}
