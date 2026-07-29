package cn.sunline.cls.own.service.tnq.bill;


import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.config.LoanInfoQueryCopyConfig;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanInfoNewItem;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.own.facility.query.LoanInfoQueryCheckService;
import cn.sunline.cls.own.facility.query.TnqBillQueryService;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;


/**
 * 新合同详情接口
 * Part4 双写验证
 */
public class TNQBillProcAggrFilter extends AbstractProcessFilter<ClsTxnContext<TNQBillReq, TNQBillResp>> {

    public Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private LoanInfoQueryCheckService loanInfoQueryCheckService;
    @Autowired
    private LoanCoreAppConfig loanCoreAppConfig;
    @Autowired
    private TnqBillQueryService tnqBillQueryService;

    @Override
    public ExecuteStatus process(ClsTxnContext<TNQBillReq, TNQBillResp> context) {

        TNQBillReq req = context.getReqInfo();
        TNQBillResp resp = context.getRespInfo();
        // 强制走聚合查询
        LoanInfoQueryCopyConfig loanInfoQueryCopyConfig = loanCoreAppConfig.getLoanInfoQueryCopyConfig();
        if (loanInfoQueryCopyConfig.checkForceAggrQuery(req.getUid())) {
            TNQBillResp tnqBillResp = tnqBillQueryService.tnqBillQuery(req);
            List<LoanInfoNewItem> loanList = tnqBillResp.getLoanList();
            resp.setLoanCount(tnqBillResp.getLoanCount());
            resp.setLoanList(loanList);
            context.setRespInfo(resp);
            return ExecuteStatus.CONTINUE;
        }

        List<LoanInfoNewItem> loanList = resp.getLoanList();
        Long loanCount = resp.getLoanCount();
        if (CollectionUtils.isNotEmpty(loanList) || loanCount != null) {
            TNQBillResp cloneResp = JSONObject.parseObject(JSONObject.toJSONString(resp), TNQBillResp.class);
            loanInfoQueryCheckService.checkTnqBill(req, cloneResp);
        }

        return ExecuteStatus.CONTINUE;
    }

}
