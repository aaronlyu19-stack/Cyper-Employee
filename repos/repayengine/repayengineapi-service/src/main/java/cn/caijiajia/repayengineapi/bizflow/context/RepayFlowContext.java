package cn.caijiajia.repayengineapi.bizflow.context;

import cn.caijiajia.repayengineapi.bo.DeductBill;
import cn.caijiajia.repayengineapi.bo.DeductInfoBo;
import cn.caijiajia.repayengineapi.bo.RepayApply;
import cn.caijiajia.repayengineapi.bo.RepaymentBill;
import cn.caijiajia.repayengineapi.integration.bo.IncomeOrderDetail;
import cn.caijiajia.repayengineapi.integration.bo.RepayIncomeDetail;
import cn.caijiajia.repayengineapi.integration.bo.RepayOrderBo;
import cn.caijiajia.repayengineapi.integration.bo.RepayTrialRespBo;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.List;

/**
 * 还款流程
 * @description: 还款流程
 * @author: wuqingwu
 * @create: 2024/09/18 17:49
 */
@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class RepayFlowContext {

    /**
     * 主唯一流水号，需保证唯一
     */
    private String bizSerial;
    /**
     * 开发描述信息，会随时改变，不可用于代码逻辑
     */
    private String message;
    /**
     * 错误码
     */
    private String errorCode;

    /**
     * 还款申请
     */
    private RepayApply repayApply;

    /**
     * 还款请求扣款详情信息
     */
    private DeductInfoBo deductInfoBo;

    /**
     * 还款订单明细
     */
    private List<RepayOrderBo> repayOrderBoList;

    /**
     * 还款试算结果
     */
    private List<RepayTrialRespBo> repayTrialRespBoList;

    /**
     * 还款单
     */
    private List<RepaymentBill> repaymentBillList;

    /**
     * 扣款单
     */
    private List<DeductBill> deductBillList;

    /**
     * 入账明细
     */
    @Deprecated
    private List<RepayIncomeDetail> repayIncomeDetailList;

    /**
     * 入账明细
     */
    private List<IncomeOrderDetail> incomeDetailList;

    /**
     * 扣款迁移小贷re灰度标识
     */
    private Boolean deductGrayTag = Boolean.FALSE;

}
