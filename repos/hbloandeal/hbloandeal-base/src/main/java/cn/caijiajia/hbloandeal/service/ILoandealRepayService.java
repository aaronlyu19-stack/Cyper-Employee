package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.hbloandeal.common.req.CheckRepaymentReq;
import cn.caijiajia.hbloandeal.common.req.RepaySubmitReq;
import cn.caijiajia.hbloandeal.common.resp.PendingRepayResp;
import cn.caijiajia.hbloandeal.common.resp.RepayDetailResp;
import cn.caijiajia.hbloandeal.common.resp.RepaySubmitResp;
import cn.caijiajia.hbloandeal.common.resp.RepaymentCheckResp;

/**
 * 还款接口
 * @author wangtingting
 * */
public interface ILoandealRepayService {

    /**我的待还*/
    PendingRepayResp getPendingRepay();

    /**借还详情*/
    RepayDetailResp getRepayDetail(String orderNo);

    /**还款相关的校验*/
    RepaymentCheckResp checkRepayment(CheckRepaymentReq repayCheckReq);

    /**提交还款*/
    RepaySubmitResp submitRepay(RepaySubmitReq repaySubmitReq);
}
