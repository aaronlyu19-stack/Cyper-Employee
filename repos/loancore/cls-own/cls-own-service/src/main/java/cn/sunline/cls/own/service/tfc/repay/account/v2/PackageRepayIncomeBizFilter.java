package cn.sunline.cls.own.service.tfc.repay.account.v2;

import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2.*;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.rpc.common.txn.process.RPCHandler;
import cn.sunline.yer.dictionary.enums.RespCode;
import cn.sunline.yer.dictionary.enums.SuccessType;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * <pre>
 * 打包还款入账业务处理
 * 1.入参非空
 * 2.订单多次入账
 * 3.锁单和入账数据一致性
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/8/10
 */
public class PackageRepayIncomeBizFilter extends AbstractProcessFilter<ClsTxnContext<PackageRepayIncomeReq, RepayIncomeV2Resp>> {
    private Logger log = LoggerFactory.getLogger(getClass());

    /**
     * 默认serviceId
     */
    private final static String DEFAULT_SERVICE = "txnCommonHandler";
    /**
     * 还款入账V2
     */
    private final static String REPAY_INCOME = "repayIncome";

    @Autowired
    private RPCHandler rpcHandler;
    @Autowired
    private SystemStatusService globalManagementService;

    @Override
    public ExecuteStatus process(ClsTxnContext<PackageRepayIncomeReq, RepayIncomeV2Resp> context) {
        PackageRepayIncomeReq req = context.getReqInfo();

        try {

            List<RepayIncomeV2Req> repayIncomeV2Reqs = buildRepayIncomeReq(req);
            if (CollectionUtils.isNotEmpty(repayIncomeV2Reqs)) {
                List<RepayIncomeV2Resp> repayIncomeV2RespList = Lists.newArrayList();
                for (RepayIncomeV2Req repayIncomeV2Req : repayIncomeV2Reqs) {
                    repayIncomeV2RespList.add(rpcHandler.handler(DEFAULT_SERVICE, REPAY_INCOME, repayIncomeV2Req, RepayIncomeV2Resp.class));
                }
                RepayIncomeV2Resp repayIncomeV2Resp = handlerIncomeResp(req, repayIncomeV2RespList);
                context.setRespInfo(repayIncomeV2Resp);
            } else {
                String origExtBizOrderId = req.getOrigExtBizOrderId();
                log.warn("repayIncomeV2Reqs is empty by origExtBizOrderId {}", origExtBizOrderId);
                context.setRespInfo(defaultFailResp());
            }

            return ExecuteStatus.CONTINUE;
        } catch (ProcessException e) {
            log.warn("PackageRepayIncomeBizFilter occur ProcessException", e);
            context.getRespInfo().setRespCode(e.getErrorCode());
            context.getRespInfo().setRespDesc(e.getMessage());
            context.getRespInfo().setSuccessInd(SuccessType.N.name());
            return ExecuteStatus.STOP;
        }
    }

    /**
     * 处理多次入账结果
     *
     * @param req
     * @param repayIncomeV2RespList
     * @return
     */
    private RepayIncomeV2Resp handlerIncomeResp(PackageRepayIncomeReq req, List<RepayIncomeV2Resp> repayIncomeV2RespList) {
        if (CollectionUtils.isNotEmpty(repayIncomeV2RespList)) {
            RepayIncomeV2Resp resp = new RepayIncomeV2Resp();
            resp.setUid(req.getUid());
            RepayIncomeV2Resp incomeV2Resp = repayIncomeV2RespList.stream()
                    .filter(repayIncomeV2Resp -> !RespCode.S_000.name().equals(repayIncomeV2Resp.getRespCode()))
                    .findFirst()
                    .orElse(null);
            if (incomeV2Resp != null) {
                resp.setRespCode(incomeV2Resp.getRespCode());
                resp.setRespDesc(incomeV2Resp.getRespDesc());
                resp.setRepayStatus(incomeV2Resp.getRepayStatus());
            } else {
                // 聚合入账结果
                resp.setRespCode(RespCode.S_000.name());
                resp.setRespDesc(RespCode.S_000.getDesc() + "[还款成功]");
                resp.setRepayStatus(RepayIncomeV2Resp.SUCCESS_REPAY_STATUS);
                resp.setSuccessInd(SuccessType.Y.name());
                resp.setIncomeDate(globalManagementService.getSystemStatus().getBizDateTime());
                resp.setRepayAmount(repayIncomeV2RespList.stream().mapToInt(RepayIncomeV2Resp::getRepayAmount).sum());
                resp.setIncomeAmount(repayIncomeV2RespList.stream().mapToInt(RepayIncomeV2Resp::getIncomeAmount).sum());
                resp.setSettleStmtList(repayIncomeV2RespList.stream()
                        .filter(repayIncomeV2Resp -> CollectionUtils.isNotEmpty(repayIncomeV2Resp.getSettleStmtList()))
                        .map(RepayIncomeV2Resp::getSettleStmtList).flatMap(Collection::parallelStream).distinct().collect(Collectors.toList()));
                resp.setSettleLoanList(repayIncomeV2RespList.stream()
                        .filter(repayIncomeV2Resp -> CollectionUtils.isNotEmpty(repayIncomeV2Resp.getSettleLoanList()))
                        .map(RepayIncomeV2Resp::getSettleLoanList).flatMap(Collection::parallelStream).distinct().collect(Collectors.toList()));
                resp.setSettleTermList(repayIncomeV2RespList.stream()
                        .filter(repayIncomeV2Resp -> CollectionUtils.isNotEmpty(repayIncomeV2Resp.getSettleTermList()))
                        .map(RepayIncomeV2Resp::getSettleTermList).flatMap(Collection::parallelStream).distinct().collect(Collectors.toList()));
            }
            return resp;
        } else {
            String origExtBizOrderId = req.getOrigExtBizOrderId();
            log.warn("repayIncomeV2RespList is empty by origExtBizOrderId {}", origExtBizOrderId);
            return defaultFailResp();
        }

    }

    /**
     * 构建默认失败响应
     *
     * @return
     */
    private RepayIncomeV2Resp defaultFailResp() {
        RepayIncomeV2Resp resp = new RepayIncomeV2Resp();
        resp.setRespCode(RespCode.E_400.name());
        resp.setRespDesc(RespCode.E_400.getDesc() + "[还款失败]");
        return resp;
    }


    /**
     * 将打包入账请求转化为单次入账请求
     *
     * @param req
     * @return
     */
    private List<RepayIncomeV2Req> buildRepayIncomeReq(PackageRepayIncomeReq req) {
        List<RepayIncomeV2Req> repayIncomeV2Reqs = Lists.newArrayList();
        List<PackageRepayIncome> repayIncomes = req.getRepayIncomes();
        for (PackageRepayIncome repayIncome : repayIncomes) {
            RepayIncomeV2Req repayIncomeV2Req = new RepayIncomeV2Req();
            BeanUtils.copyProperties(repayIncome, repayIncomeV2Req);
            repayIncomeV2Req.setUid(req.getUid());
            repayIncomeV2Req.setOrigExtBizOrderId(req.getOrigExtBizOrderId());
            repayIncomeV2Req.setRepayDate(req.getRepayDate());
            repayIncomeV2Req.setOrderConfigsBoMap(req.getOrderConfigsBoMap());
            repayIncomeV2Req.setRepayExtraInfo(req.getRepayExtraInfo());
            repayIncomeV2Reqs.add(repayIncomeV2Req);
        }
        return repayIncomeV2Reqs;
    }


}
