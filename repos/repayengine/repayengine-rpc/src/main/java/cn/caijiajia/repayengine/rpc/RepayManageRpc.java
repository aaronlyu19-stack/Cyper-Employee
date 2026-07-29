package cn.caijiajia.repayengine.rpc;

import cn.caijiajia.framework.rpc.BaseRpc;
import cn.caijiajia.repayengine.domain.req.datamanage.QueryDeductBillReq;
import cn.caijiajia.repayengine.domain.req.datamanage.QueryRepayApplyReq;
import cn.caijiajia.repayengine.domain.resp.datamanage.QueryDeductBillResp;
import cn.caijiajia.repayengine.domain.resp.datamanage.QueryRepayApplyResp;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.validation.Valid;

/**
 * 数据管理界面相关
 *
 * @author limingliang
 * @date 2019-04-14
 */

@Service
public class RepayManageRpc extends BaseRpc {

    private static final String URL_REPAY_QUERY_REPAY_APPLY = "/data_manage/query/repay_apply";
    private static final String URL_REPAY_QUERY_DEDUCT_BILL = "/data_manage/query/deduct_bill";

    @Value("${url.repayengine}")
    private String repayengine;

    /**
     * 获取还款申请记录
     */
    public QueryRepayApplyResp queryRepayApply(@Valid QueryRepayApplyReq req) {
        String rtnMsg = this.getHttpClient().doPost(repayengine + URL_REPAY_QUERY_REPAY_APPLY, req);
        if (StringUtils.isBlank(rtnMsg)) {
            return null;
        }
        return JSON.parseObject(rtnMsg, QueryRepayApplyResp.class);
    }

    /**
     * 获取扣款处理记录
     */
    public QueryDeductBillResp queryDeductBill(@Valid QueryDeductBillReq req) {
        String rtnMsg = this.getHttpClient().doPost(repayengine + URL_REPAY_QUERY_DEDUCT_BILL, req);
        if (StringUtils.isBlank(rtnMsg)) {
            return null;
        }
        return JSON.parseObject(rtnMsg, QueryDeductBillResp.class);
    }
}
