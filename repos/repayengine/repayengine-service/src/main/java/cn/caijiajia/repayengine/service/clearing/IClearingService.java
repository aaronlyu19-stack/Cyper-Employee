package cn.caijiajia.repayengine.service.clearing;

import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.extend.DeductBillStageOrderComponent;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderContext;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.service.clearing.dto.ClearingReqParam;
import cn.caijiajia.repayengine.service.clearing.repository.dto.ClearingBill;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.RepayTrialBill;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2020/5/14
 */
public interface IClearingService {

    boolean calcShareInfoV3MultiOrder(List<StageOrderWrapper> stageOrderWrapperList, Map<String, StageOrderContext> stageOrderContextMap, DeductBill deductBill, List<DeductBillStageOrderComponent> stageOrderComponentList);

    boolean calcShareInfoV3(List<StageOrderWrapper> stageOrderWrapperList, RepayTrialBill repayTrialBill, DeductBill deductBill, List<DeductBillStageOrderComponent> stagePlanRepayComponentList, Date repayDate);

    boolean calcShareInfoV4(RepayTrialBill repayTrialBill, DeductBill deductBill);

    boolean calcShareInfo(RepayApplyBo repayApplyBo, BaseRepaymentBill baseRepaymentBill, ClearingReqParam reqParam);

    List<ClearingBill> selectByRepaymentBill(String repaymentBillNo);

    List<ClearingBill> selectByRepaymentBillList(List<String> repaymentBillNoList);

    boolean calcShareInfoV3ForVh300(RepayTrialBill repayTrialBill, DeductBill deductBill, List<StagePlanItem> stagePlanItemList);

    boolean calcShareInfoByMultiOrder(RepaymentBillHandleForDcp repaymentBillHandleForDcp, Map<String, StageOrderContext> stageOrderContextMap, DeductBill currentDeductBill, Date repayDate);

    /**
     * 分账金额计算
     * @param repayTrialBill 客账试算明细
     * @param deductBill 扣款单明细
     * @return 是否完成分账计算
     */
    boolean calcShareAmount(RepayTrialBill repayTrialBill, DeductBill deductBill);

    /**
     * 合作方扣款分账金额计算
     * @param currentDeductBill 扣款单
     * @return 是否完成分账计算
     */
    boolean calcPartnerShareAmount(DeductBill currentDeductBill,RepayTrialBill repayTrialBill);
}
