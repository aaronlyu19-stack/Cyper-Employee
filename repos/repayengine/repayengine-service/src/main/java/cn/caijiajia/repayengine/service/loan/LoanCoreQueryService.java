package cn.caijiajia.repayengine.service.loan;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.req.bill.BillQueryReq;
import cn.caijiajia.loan.common.resp.bill.BillQueryResp;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderLendSnapshotWrapper;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.sunline.feignclient.model.tnq.ContractInfoFeign;
import cn.sunline.feignclient.model.tnq.LoanOrderItemFeign;

/**
 * 贷中核心查询服务，封装订单、分期和计划明细等外部查询能力。
 *
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2020/6/12 18:51
 */
public interface LoanCoreQueryService {

    /**
     * 查询用户的解决信息，下沉到成分维度
     *
     * @param uid
     * @return
     */
    List<StageOrderWrapper> listStagePlanInfo(String uid, List<String> stageOrderNoList);

    /**
     * 查询用户的合同信息
     *
     * @param uid
     * @return
     */
    List<ContractInfoFeign> listContract(String uid, List<String> productGroupList);

    /**
     * 查询账单制信息
     *
     * @param billQueryReq bill
     * @return BillQueryResp resp
     */
    BillQueryResp listBill(BillQueryReq billQueryReq);

    /**
     * 组合条件查询用户订单及分期信息
     *
     * @param uid
     * @param stageOrderNoList
     * @param stagePlanNoList
     * @param range
     * @param productGroupCd
     * @param businessTypeList
     * @param stageStatusList
     * @return
     */

    List<StageOrderWrapper> listStageOrderWrapper(String uid, List<String> stageOrderNoList,
                                                  List<String> stagePlanNoList, String range, List<String> productGroupCd,
                                                  List<BusinessTypeEnum> businessTypeList, List<StageOrderStatus> stageStatusList);

    List<StagePlanRepayComponent> queryIncomeDetailsByRepayApplyNo(String repayApplyNo, AtomicInteger earlySettleAmtTotal);

    List<LoanOrderItemFeign> findRepayDetail(String repayApplyNo);

    /**
     * 按订单号列表批量查询还款明细，用于归档查询场景的批量优化。
     * 返回结果已按 exBizOrderId（即 deductBillNo）过滤掉空值。
     */
    List<LoanOrderItemFeign> findRepayDetailByBillNoList(List<String> billNoList);

    /**
     * 查询订单借款时快照数据
     * @param uid
     * @param stageOrderNoList
     * @param stagePlanNoList
     * @return
     */
    List<StageOrderLendSnapshotWrapper> listStageOrderLendSnapshotWrapper(String uid, List<String> stageOrderNoList, List<String> stagePlanNoList);


    List<StageOrderWrapper> listRepayStageOrderWrapper(String uid, List<String> stageOrderNoList,
                                                  List<String> stagePlanNoList, String range, List<String> productGroupCd,
                                                  List<BusinessTypeEnum> businessTypeList, List<StageOrderStatus> stageStatusList,String canRepay);
}
