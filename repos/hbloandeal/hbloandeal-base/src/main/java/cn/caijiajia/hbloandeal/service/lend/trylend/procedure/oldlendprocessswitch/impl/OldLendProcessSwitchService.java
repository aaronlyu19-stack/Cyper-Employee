package cn.caijiajia.hbloandeal.service.lend.trylend.procedure.oldlendprocessswitch.impl;

import cn.caijiajia.hbloandeal.lend.req.TryLendReq;
import cn.caijiajia.hbloandeal.service.lend.trylend.procedure.oldlendprocessswitch.IOldLendProcessSwitchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @ClassName OldLendProcessSwitchService
 * @Description 判断是否走借款老逻辑
 * @Author wangzhenbin
 * @Date 2019/6/12 2:16 PM
 * @Version 1.0
 **/
@Service
public class OldLendProcessSwitchService implements IOldLendProcessSwitchService {

    @Autowired
    private OtherOldLendProcessSwitchService otherOldLendProcessSwitchService;

    @Autowired
    private PreferredLendOldLendProcessSwitchService preferredLendOldLendProcessSwitchService;

    @Override
    public boolean needSwitchToOldLendProcess(TryLendReq tryLendReq) {

        if (otherOldLendProcessSwitchService.needSwitchToOldLendProcess(tryLendReq)) {
            return true;
        }

        // 还呗代偿开关关闭，走老逻辑
        if (preferredLendOldLendProcessSwitchService.needSwitchToOldLendProcess(tryLendReq)) {
            return true;
        }

        return otherOldLendProcessSwitchService.switchByConfPlus();
    }
}
