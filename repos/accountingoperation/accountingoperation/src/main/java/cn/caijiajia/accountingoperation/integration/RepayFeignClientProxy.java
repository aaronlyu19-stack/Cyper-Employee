package cn.caijiajia.accountingoperation.integration;

import cn.caijiajia.accountentry.common.util.JsonUtil;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.domain.OfflineRepayWorkOrderWithBLOBs;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayService;
import cn.caijiajia.feignclient.RepayFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.repayengine.common.api.req.BatchRefundApplyReq;
import cn.caijiajia.repayengine.common.api.req.RefundApplyReq;
import cn.caijiajia.repayengine.common.api.resp.BatchRefundApplyResp;
import cn.caijiajia.repayengine.common.api.resp.RefundApplyResp;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.req.*;
import cn.caijiajia.repayengine.common.resp.*;
import cn.caijiajia.repayengine.common.vo.DeductBillVo;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import cn.sunline.feignclient.model.tnq.LoanTermNewItemFeign;
import cn.sunline.feignclient.model.tnq.TNQBillRespFeign;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
@Slf4j
public class RepayFeignClientProxy {
  @Autowired
  private RepayFeignClient repayFeignClient;

  @Autowired
  private OfflineRepayService offlineRepayService;

  /**
   * 查询还款结果.
   */
  public RepayApplyResultResp queryApplyResult(String bizSerial) {
    RepayApplyResultReq repayApplyResultReq = new RepayApplyResultReq();
    repayApplyResultReq.setBizSerial(bizSerial);
    return repayFeignClient.queryApplyResult(repayApplyResultReq);
  }

  /**
   * 试算.
   */
  public RepayTrialResp repayTrial(String uid,
                                   TNQBillRespFeign respFeign,
                                   List<String> planNoList,
                                   Integer repayAmount) {
    List<LoanInfoNewItemFeign> loanList = respFeign.getLoanList();
    List<RepayTrialReq.StageRepayTrial> stageRepayTrials = new ArrayList<>();
    int amount = 0;
    for (LoanInfoNewItemFeign itemFeign : loanList) {
      List<LoanTermNewItemFeign> termList = itemFeign.getTermList();
      termList.removeIf(t -> !planNoList.contains(t.getTermId()));
      for (LoanTermNewItemFeign term : termList) {
        amount += term.getBnpList().stream().mapToInt(t -> (Optional.ofNullable(t.getUnpaidAmt())
            .orElse(BigDecimal.ZERO).intValue())).sum();
        RepayTrialReq.StageRepayTrial repayTrial = new RepayTrialReq.StageRepayTrial();
        repayTrial.setStageNo(Integer.valueOf(term.getTermNo()));
        repayTrial.setStageOrderNo(itemFeign.getBillNo());
        repayTrial.setStagePlanNo(term.getTermId());
        stageRepayTrials.add(repayTrial);
      }
    }
    amount = (repayAmount == null || repayAmount == 0) ? amount : repayAmount;
    RepayTrialResp repayTrialResp = repayTrial(stageRepayTrials, amount, uid);
    log.info("试算结果：{}", JsonUtil.toJSONString(repayTrialResp));
    return repayTrialResp;
  }

  /**
   * 试算.
   */
  public RepayTrialResp repayTrial(List<RepayTrialReq.StageRepayTrial> stageRepayTrials,
                                   Integer amount,
                                   String uid) {
    cn.caijiajia.repayengine.common.req.RepayTrialReq repayTrialReq = new cn.caijiajia.repayengine.common.req.RepayTrialReq();
    repayTrialReq.setUid(uid);
    repayTrialReq.setRepayAmount(amount);
    repayTrialReq.setRepayCategory(RepayCategory.STAGE);
    repayTrialReq.setBizSerial(UUID.randomUUID().toString());
    repayTrialReq.setStageRepayTrialList(stageRepayTrials);
    return repayFeignClient.repayTrial(repayTrialReq);
  }

  public RepayApplySubmitResp repayApply(RepayApplySubmitReq req) {
    try {
      RepayApplySubmitResp repayApplySubmitResp = repayFeignClient.repayApply(req);
      log.info("repayApply req={} res={}", JsonUtil.toJSONString(req), JsonUtil.toJSONString(repayApplySubmitResp));
      return repayApplySubmitResp;
    } catch (Exception ex) {
      log.error("repayApply error {} {}", req.getBizSerial(), ex);
      // code码不要变动，预约线下还款需要用到做重试
    throw new CjjClientException(Constants.EXCEPTION_CODE, "还款提交RE失败:"+ex.getMessage(),ex);
    }
  }

  public DeductBillVo queryDeductBillForDataManage(OfflineRepayWorkOrderWithBLOBs workOrder){
    QueryDeductBillResp billResp = offlineRepayService.queryDeductBill(workOrder);
    log.info("queryDeductBill = {}", billResp);
    return CollectionUtils.isEmpty(billResp.getDeductBillVoList()) ? null : billResp.getDeductBillVoList().get(0);
  }

  public QueryDeductBillResp queryDeductBillForDataManage(String repayApplyNo){

    QueryDeductBillReq billReq = new QueryDeductBillReq();
    billReq.setRepayApplyNo(repayApplyNo);
    billReq.setPageNum(1);
    billReq.setPageSize(1000);
    log.info("Query deduct bill {}", repayApplyNo);
    QueryDeductBillResp res = repayFeignClient.queryDeductBillForDataManage(billReq);
    log.info("Query deduct bill result {}",res);
    return res;

  }

  public QueryRefundBillResp queryRefundBillForDataManage(String uid, String stageOrderNo){
    return queryRefundBillForDataManage(uid, stageOrderNo, 1);
  }

  public QueryRefundBillResp queryRefundBillForDataManage(String uid, String stageOrderNo, int pageSize){
    QueryRefundBillReq req = new QueryRefundBillReq();
    req.setUid(uid);
    req.setStageOrderNo(stageOrderNo);
    req.setPageNum(1);
    req.setPageSize(pageSize);
    log.info("Query queryRefundBillForDataManage {}", JSON.toJSONString(req));
    QueryRefundBillResp queryRefundBillResp = repayFeignClient.queryRefundBillForDataManage(req);
    log.info("Query queryRefundBillForDataManage result = {}", JSON.toJSONString(queryRefundBillResp));
    return queryRefundBillResp;
  }

    /**
     * 退款申请
     *
     * @param req 退款申请请求
     * @return 退款申请结果
     */
    public RefundApplyResp refundApply(RefundApplyReq req) {
        return repayFeignClient.refundApply(req);
    }

    /**
     * 退款申请
     *
     * @param req 退款申请请求
     * @return 退款申请结果
     */
    public BatchRefundApplyResp batchRefundApply(BatchRefundApplyReq req) {
        return repayFeignClient.batchRefundApply(req);
    }

}
