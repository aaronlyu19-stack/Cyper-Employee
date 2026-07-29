package cn.caijiajia.repayfront.service;

import cn.caijiajia.repayfront.common.req.RepayToolCheckV2Req;
import cn.caijiajia.repayfront.common.resp.repaytool.RepayToolCheckResp;
import cn.caijiajia.repayfront.common.resp.repaytool.RepayToolCheckV2Resp;
import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;

/**
 * 还款业务流
 * @author zengxiaojie
 * @date 2019/07/03
 */
public interface IRepayBizFlowService {

    /**
     * 还款前置灰业务流
     * @param repayOrderBo 待还款订单信息
     * @param bizKey 业务流bizKey eg.当为空时，用原版线上的业务流
     * @return
     */
    RepayOrderBo repayGrayBizFlowHandler(RepayOrderBo repayOrderBo,String... bizKey);

    RepayToolCheckV2Resp repayToolCheckV2(RepayToolCheckV2Req repayToolCheckReq);
}
