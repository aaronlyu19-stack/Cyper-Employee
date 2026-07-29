package cn.caijiajia.repayengine.service.datamanage;

import cn.caijiajia.repayengine.common.req.QueryRebackInfoReq;
import cn.caijiajia.repayengine.common.req.QueryRebateBillReq;
import cn.caijiajia.repayengine.common.req.QueryRefundBillReq;
import cn.caijiajia.repayengine.common.resp.QueryRebackInfoResp;
import cn.caijiajia.repayengine.common.vo.DeductBillVo;
import cn.caijiajia.repayengine.common.vo.RebateBillVo;
import cn.caijiajia.repayengine.common.vo.RefundBillVo;
import cn.caijiajia.repayengine.common.vo.RepayApplyVo;
import cn.caijiajia.repayengine.domain.base.QueryDeductBillDef;
import cn.caijiajia.repayengine.domain.base.QueryRepayApplyDef;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;

/**
 * @author liMingLiang
 * @date 2019-04-10
 */
public interface IDataManageService {

    /**
     * 还款申请检索
     *
     * @param def
     * @return
     */
    PagingResult<RepayApplyVo> queryRepayApply(QueryRepayApplyDef def);


    /**
     * 扣款详情检索
     *
     * @param def
     * @return
     */
    PagingResult<DeductBillVo> queryDeductBill(QueryDeductBillDef def);

    /**
     * 退款详情检索
     *
     * @param def
     * @return
     */
    PagingResult<RefundBillVo> queryRefundBill(QueryRefundBillReq def);

    /**
     * 优惠返现详情检索
     */
    PagingResult<RebateBillVo> queryRebateBill(QueryRebateBillReq req);

    QueryRebackInfoResp queryRebackInfo(QueryRebackInfoReq req);
}
