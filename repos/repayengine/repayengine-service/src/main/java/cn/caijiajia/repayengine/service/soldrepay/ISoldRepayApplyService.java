package cn.caijiajia.repayengine.service.soldrepay;

import cn.caijiajia.repayengine.common.req.SoldRepayListReq;
import cn.caijiajia.repayengine.common.req.SoldRepaySubmitReq;
import cn.caijiajia.repayengine.common.resp.SoldRepayRecordResp;
import cn.caijiajia.repayengine.common.resp.SoldRepayResultResp;
import cn.caijiajia.repayengine.common.resp.SoldRepaySubmitResp;
import cn.caijiajia.repayengine.common.resp.SoldRepaySuccessAmountResp;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;

/**
 * 出让订单还款服务接口
 *
 * @author Claude Code
 * @date 2026-03-13
 */
public interface ISoldRepayApplyService {

    /**
     * 提交出让订单还款申请
     *
     * @param req 还款申请请求
     * @return 还款申请响应
     */
    SoldRepaySubmitResp submitRepay(SoldRepaySubmitReq req);

    /**
     * 查询还款结果
     *
     * @param uid           用户ID
     * @param repayApplyNo  还款申请编号
     * @return 还款结果
     */
    SoldRepayResultResp queryResult(String uid, String repayApplyNo);

    /**
     * 分页查询还款记录列表
     *
     * @param req 查询请求
     * @return 分页结果
     */
    PagingResult<SoldRepayRecordResp> queryList(SoldRepayListReq req);

    /**
     * 查询出让订单还款成功总金额
     *
     * @param uid     用户ID
     * @param orderNo 订单号
     * @return 还款成功总金额响应
     */
    SoldRepaySuccessAmountResp querySuccessAmount(String uid, String orderNo);
}