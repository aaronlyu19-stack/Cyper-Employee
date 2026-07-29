package cn.caijiajia.repayengine.service.test.creator;

import cn.sunline.feignclient.model.tnt.TNTStmtQueryReqFeign;
import cn.sunline.feignclient.model.tnt.TNTStmtQueryRespFeign;
import cn.sunline.feignclient.model.tnt.stmt.StmtListFeign;
import org.apache.commons.compress.utils.Lists;

import java.util.List;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2021/3/16 15:26
 **/
public class TNTStmtQueryFeignCreator {

    public static TNTStmtQueryRespFeign creator(TNTStmtQueryReqFeign tntStmtQueryReq) {
        TNTStmtQueryRespFeign tntStmtQueryRespFeign = new TNTStmtQueryRespFeign();
        List<StmtListFeign> stmtList = Lists.newArrayList();
        tntStmtQueryRespFeign.setContrNo(tntStmtQueryReq.getContrNo());
        tntStmtQueryRespFeign.setStmtList(stmtList);
        tntStmtQueryRespFeign.setRespCode("S_000");
        tntStmtQueryRespFeign.setRespDesc("Mock 成功");
        return tntStmtQueryRespFeign;
    }
}
