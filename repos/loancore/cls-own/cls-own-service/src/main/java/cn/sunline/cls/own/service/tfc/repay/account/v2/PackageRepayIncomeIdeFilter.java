package cn.sunline.cls.own.service.tfc.repay.account.v2;

import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2.*;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import cn.sunline.yer.dictionary.enums.SuccessType;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.Collectors;

/**
 * <pre>
 * 还款入账基础校验
 * 1.账单制打包还款订单信息不能为空
 * 2.订单多次入账
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/8/10
 */
public class PackageRepayIncomeIdeFilter extends AbstractProcessFilter<ClsTxnContext<PackageRepayIncomeReq, RepayIncomeV2Resp>> {
    private Logger log = LoggerFactory.getLogger(getClass());

    @Override
    public ExecuteStatus process(ClsTxnContext<PackageRepayIncomeReq, RepayIncomeV2Resp> context) {
        PackageRepayIncomeReq req = context.getReqInfo();
        String origExtBizOrderId = req.getOrigExtBizOrderId();

        try {
            // 参数校验
            List<PackageRepayIncome> repayIncomes = req.getRepayIncomes();
            List<List<String>> billNoGroup = Lists.newArrayList();
            for (PackageRepayIncome repayIncome : repayIncomes) {
                List<RepayLoanInfo> repayLoanInfos = repayIncome.getRepayLoanInfos();
                List<String> repayStmts = repayIncome.getRepayStmts();
                if (CollectionUtils.isNotEmpty(repayStmts)) {
                    if (CollectionUtils.isEmpty(repayLoanInfos)) {
                        RespCode.E_003.exception(String.format("流水号:%s,账单制打包还款订单信息不能为空", origExtBizOrderId));
                    }
                    billNoGroup.add(repayLoanInfos.stream().map(RepayLoanInfo::getBillNo).distinct().collect(Collectors.toList()));
                }
            }
            List<String> intersection = intersection(billNoGroup);
            if (CollectionUtils.isNotEmpty(intersection)) {
                String intersectionString = intersection.toString();
                log.warn("repay income intersection: {} and origExtBizOrderId {}", intersectionString, origExtBizOrderId);
                RespCode.E_003.exception(String.format("流水号:%s,订单多次入账", origExtBizOrderId));
            }

            return ExecuteStatus.CONTINUE;
        } catch (ProcessException e) {
            log.warn("PackageRepayIncomeIdeFilter occur ProcessException", e);
            context.getRespInfo().setRespCode(e.getErrorCode());
            context.getRespInfo().setRespDesc(e.getMessage());
            context.getRespInfo().setSuccessInd(SuccessType.N.name());
            return ExecuteStatus.STOP;
        }
    }

    /**
     * 多个集合获取交集
     *
     * @param lists
     * @return
     */
    private List<String> intersection(List<List<String>> lists) {
        if (CollectionUtils.isEmpty(lists)) {
            return null;
        }
        // 只有一个集合,没有交集
        if (lists.size() == 1) {
            return null;
        }
        for (int i = 0; i < lists.size(); i++) {
            List<String> temp = lists.get(i);
            // 有多个非空集合，直接挨个交集
            for (int j = i + 1; j < lists.size(); j++) {
                List<String> intersection = Lists.newArrayList();
                intersection.addAll(temp);
                List<String> nextData = lists.get(j);
                intersection.retainAll(nextData);
                if (CollectionUtils.isNotEmpty(intersection)) {
                    return intersection;
                }
            }
        }
        return null;
    }

}
