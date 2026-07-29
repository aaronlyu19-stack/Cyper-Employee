package cn.caijiajia.repayengine.service.bill;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.vo.DeductBillVo;
import cn.caijiajia.repayengine.domain.base.QueryDeductBillDef;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;

import java.util.List;

/**
 * @author limingliang
 */
public interface IDeductBillService {

    String saveNew(DeductBill deductBill, String operator);

    DeductBill getByDeductBillNo(String deductBillNo);

    PagingResult<DeductBillVo> getByDef(QueryDeductBillDef def);

    void updateStatus(String deductBillNo, DeductStatus status, String deductDesc, String operator) throws CjjServerException;

    void updateExtInfo(String repayApplyNo, String deductBillNo, DeductBillExtInfo extInfo, String operator) throws CjjServerException;


    void updateStatusAndExtInfo(String deductBillNo, DeductStatus status, DeductBillExtInfo extInfo, String operator) throws CjjServerException;

    void saveDeductBillForBk(String sourceDeductBillNo, List<DeductBill> targetDeductBillList);

    /**
     * 保存兜底扣款单
     * 同时合并的扣款单置为废弃
     * @param deductBill 兜底扣款单
     * @param abortDeductBillList 已合并扣款单
     */
    void saveMegerDeductBillForBk(DeductBill deductBill, List<DeductBill> abortDeductBillList);

    void batchSaveNew(List<DeductBill> deductBillList, String operator);

    List<DeductBill> getByRepayApplyNo(String repayApplyNo);

    List<DeductBill> getByRepaymentBillNo(String repaymentBillNo);

    List<BaseDeductBill> getDeductBillList(String repayApplyNo, String repaymentBillNo);

    BaseDeductBill getDeductBillByDeductBillNo(String deductBillNo);

    BaseDeductBill getDeductBillByDeductBillId(Long deductBillId);

    /**
     * 还款成功时，更新还款金额和还款状态
     */
    void updateSuccessAmountAndStatusAndExtInfo(String deductBillNo, Integer deductAmount, Integer successAmount, DeductStatus deductStatus, DeductBillExtInfo extInfoSource);

    void updateFailureAmountAndStatusAndExtInfo(String deductBillNo, DeductStatus deductStatus, DeductBillExtInfo extInfoSource);

    void batchSaveDeductBill(List<DeductBill> deductBillList, String operator);

    /**
     * 批量保存扣款单,BizFlow 改造新加入接口
     */
    void batchSave(List<BaseDeductBill> deductBillList);

    /**
     * 根据扣款单号列表查询
     * @param deductBillNoList 扣款单列表
     * @return 扣款单列表
     */
    List<DeductBill> getByDeductBillNoList(List<String> deductBillNoList);
}
