package cn.caijiajia.repayengine.service.repaymentbill;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentBill;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentPayItem;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.repository.dto.TRepaymentPayItem;
import cn.caijiajia.repayengine.repository.dto.TRepaymentStagePlanItem;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;


import java.util.List;
import java.util.Map;


/**
 * @author limingliang
 */
public interface IRepaymentBillService {

    /**
     * 构建还款单，拆分还款单的个数和stagePlanItemMap的大小一致
     * 对于微信支付和线下还款，因为只能一笔支付，并且不存在部分成功的情况，所以当有多个资方时则资方取值记录为 SELF,否则取该唯一资方的取值
     *
     * @param stagePlanItemMap
     * @return BaseRepaymentBill
     */
    List<BaseRepaymentBill> createRepaymentBill(String uid, String repayApplyNo, Map<String, List<StagePlanItem>> stagePlanItemMap);


    RepaymentBill getByRepaymentBillNo(String repaymentBillNo, boolean fetchItems);

    void updateStatus(String repaymentBillNo, RepayStatus status, String statusDesc, String operator) throws CjjServerException;

    void batchSaveNew(List<RepaymentBill> repaymentBillList, String operator);

    void batchSaveBill(List<BaseRepaymentBill> repaymentBillList, List<RepaymentBillHandleForDcp> repaymentBillHandleForDcpList);

    List<RepaymentBill> getByRepayApplyNo(String repayApplylNo, boolean fetchItems);

    TRepaymentStagePlanItem getRepaymentStagePlanItemByRepayApplyNoAndStageOrderNo(String repayApplyNo, String stageOrderNo);

    /**
     * 更新剩余待还金额
     */
    void updateLeftDeductAmountAndStatus(String repaymentBillNo, Integer leftDeductAmount, RepayStatus status);

    void batchSaveRepaymentPayItem(Map<String, RepaymentPayItem> repaymentPayItemMap);

    /**
     * 批量保存还款单,BizFlow 改造新加入接口
     */
    void batchSave(List<BaseRepaymentBill> repaymentBillList);

    TRepaymentPayItem getTRepaymentPayItem(String repaymentBillNoEqualTo, String payType);

    TRepaymentPayItem getTRepaymentPayItemOrNull(String repaymentBillNoEqualTo, String payType);

    /**
     * 获取订单号
     */
    List<String> getStageOrderList(String repaymentBillNo);

    RepaymentBill getByRepaymentBillNoFromSlave(String repaymentBillNo, boolean fetchItems);

    List<StageOrderItem> convert(List<StagePlanItem> stagePlanItemList);

    void batchSaveRepaymentBill(List<BaseRepaymentBill> repaymentBillList);
}
