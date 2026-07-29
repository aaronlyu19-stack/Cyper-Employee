package cn.caijiajia.hbloandeal.service.lend.trylend.procedure.oldlendprocessswitch;

import cn.caijiajia.hbloandeal.lend.req.TryLendReq;

public interface IOldLendProcessSwitchService {

    boolean needSwitchToOldLendProcess(TryLendReq tryLendReq);
}
