package cn.sunline.cls.own.service.tnq.bill;

import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.sunline.cls.base.facility.converter.LendStatusConverter;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;


/**
 * 借据查询接口
 * 核心订单状态转换
 *
 * @author wangtaotao
 */
public class TNQBillLendStatusConvertFilter extends AbstractProcessFilter<ClsTxnContext<TNQBillReq, TNQBillResp>> {

    public Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    public ExecuteStatus process(ClsTxnContext<TNQBillReq, TNQBillResp> context) {

        TNQBillReq req = context.getReqInfo();
        List<String> lendStatus = req.getLendStatus();
        List<String> statuses = req.getStatuses();
        // 转换核心订单状态
        if (CollectionUtils.isNotEmpty(lendStatus) && !lendStatus.contains(StageOrderStatus.WRITE_OFF.name())) {
            if (statuses == null) {
                statuses = Lists.newArrayList();
            }
            List<String> loanStatus = Lists.newArrayList();
            lendStatus.forEach(status -> {
                loanStatus.addAll(LendStatusConverter.orderStatus2LoanCoreLoanStatus(status));
            });

            for (String status : loanStatus) {
                if (!statuses.contains(status)) {
                    statuses.add(status);
                }
            }
            req.setStatuses(statuses);
        }

        return ExecuteStatus.CONTINUE;
    }

}
