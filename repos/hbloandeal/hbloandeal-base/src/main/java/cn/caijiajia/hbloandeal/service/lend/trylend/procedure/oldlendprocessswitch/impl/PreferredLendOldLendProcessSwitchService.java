package cn.caijiajia.hbloandeal.service.lend.trylend.procedure.oldlendprocessswitch.impl;

import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.lend.req.TryLendReq;
import cn.caijiajia.hbloandeal.service.lend.trylend.procedure.oldlendprocessswitch.IOldLendProcessSwitchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @ClassName PreferredLendService
 * @Description 判断是代偿则走借款老逻辑
 * @Author wangzhenbin
 * @Date 2019/6/12 2:19 PM
 * @Version 1.0
 **/
@Service
public class PreferredLendOldLendProcessSwitchService implements IOldLendProcessSwitchService {

    @Autowired
    private Configs configs;

    @Override
    public boolean needSwitchToOldLendProcess(TryLendReq tryLendReq) {

        return tryLendReq.isPreferredLend() && (null == configs.getPreferredLendSwitch() || configs.getPreferredLendSwitch() == 0);
    }
}
