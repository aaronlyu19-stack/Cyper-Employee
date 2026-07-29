package cn.caijiajia.repayengine.service.repayapply;

import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.vo.RepayApplyVo;
import cn.caijiajia.repayengine.domain.base.QueryRepayApplyDef;
import cn.caijiajia.repayengine.repository.dto.TRepayApplyPayItem;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;

import java.util.List;

/**
 * @author limingliang
 */
public interface IRepayApplyService {

    /**
     * 保存新的还款申请
     */
    String saveNew(RepayApply repayApply, String operator);

    RepayApply getByBizSerial(String bizSerial, boolean fetchItems);

    RepayApply getByRepayApplyNo(String repayApplyNo, boolean fetchItems);

    PagingResult<RepayApplyVo> getByDef(QueryRepayApplyDef def);

    void updateStatus(String repayApplyNo, RepayStatus status, String statusDesc, String operator);

    void updateAmountAndStatus(String repayApplyNo,Integer repayAmount, Integer successAmount, Integer failureAmount, RepayStatus status);

    boolean initAbort(String repayApplyNo, String message);

    boolean initAbortByBizSerial(String bizSerial, String message);

    void updateRepayLockSerial(String repayApplyNo, String repayLockSerial);

    void updateForPreRepay(String repayApplyNo, Integer desiredAmount);

    boolean addExtInfoKV(String repayApplyNo, String extInfoKey, String extInfoValue);

    boolean addRepayDeductedAmountToExtInfo(String repayApplyNo, String key, int value);

    /**
     * 处理/映射还款结果描述信息
     *
     * @param repayDesc 原始描述字段
     * @return
     */
    String mappingRepayResultDesc(String repayDesc);

    void updateRepayApplyAmountAndStatus(String repayApplyNo,Integer repayAmount, Integer successAmount, RepayStatus status);

    void addExtInfoReduceAmount(String repayApplyNo, String extInfoKey, Integer reduceAmount);

    TRepayApplyPayItem getRepayApplyPayItem(String repayApplyNo, String payType);

    void dealRepayExceptionData(Integer withinHour, Integer withoutHour, List<String> repayStatusList,Integer size);
}
