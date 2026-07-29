package cn.caijiajia.hbloandeal.service.lendv3.exit;

import cn.caijiajia.hbloandeal.lend.req.LendExitReq;

public interface ILendExitService {

    void doHandle(LendExitReq req);
}
