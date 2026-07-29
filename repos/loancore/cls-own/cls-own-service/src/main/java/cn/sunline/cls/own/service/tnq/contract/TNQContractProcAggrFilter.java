package cn.sunline.cls.own.service.tnq.contract;


import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.config.LoanInfoQueryCopyConfig;
import cn.sunline.cls.base.service.api.comm.loan.proto.ContractInfo;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillResp;
import cn.sunline.cls.base.service.api.tnq.proto.TNQContractReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQContractResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.own.facility.query.LoanInfoQueryCheckService;
import cn.sunline.cls.own.facility.query.TnqContractQueryService;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;


/**
 * 合同详情接口
 * Part3 双写验证
 */
public class TNQContractProcAggrFilter extends AbstractProcessFilter<ClsTxnContext<TNQContractReq, TNQContractResp>> {

    public Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private LoanInfoQueryCheckService loanInfoQueryCheckService;
    @Autowired
    private LoanCoreAppConfig loanCoreAppConfig;
    @Autowired
    private TnqContractQueryService tnqContractQueryService;

    @Override
    public ExecuteStatus process(ClsTxnContext<TNQContractReq, TNQContractResp> context) {
        TNQContractReq req = context.getReqInfo();
        TNQContractResp resp = context.getRespInfo();

        // 强制走聚合查询
        LoanInfoQueryCopyConfig loanInfoQueryCopyConfig = loanCoreAppConfig.getLoanInfoQueryCopyConfig();
        if (loanInfoQueryCopyConfig.checkForceAggrQuery(req.getUid())) {
            TNQContractResp tnqContractResp = tnqContractQueryService.tnqContractQuery(req);
            List<ContractInfo> contrList = tnqContractResp.getContrList();
            resp.setLoanCount(tnqContractResp.getLoanCount());
            resp.setContrList(contrList);
            context.setRespInfo(resp);
            return ExecuteStatus.CONTINUE;
        }

        List<ContractInfo> contrList = resp.getContrList();
        Long loanCount = resp.getLoanCount();
        if (CollectionUtils.isNotEmpty(contrList) || loanCount != null) {
            TNQContractResp cloneResp = JSONObject.parseObject(JSONObject.toJSONString(resp), TNQContractResp.class);
            loanInfoQueryCheckService.checkTnqContract(req, cloneResp);
        }

        return ExecuteStatus.CONTINUE;
    }

}
