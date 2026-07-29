package cn.caijiajia.repayengine.domain.bo.bill;

import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.enums.DeductBillType;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.Date;

/**
 * @author liMingLiang
 * @date 2018/12/2
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class BaseDeductBill {
    /**
     * 用户 UID
     */
    private String uid;


    private String repayApplyNo;


    private String repaymentBillNo;


    private String deductBillNo;

    /**
     * 扣款渠道
     */
    private PayChannel payChannel;

    /**
     * 支付方式
     */
    private PayType payType;
    /**
     * 扣款单金额
     */
    private Integer deductAmount;
    /**
     * 实际扣款金额
     */
    private Integer realDeductAmount;

    /**
     * 扣款流水号，外部扣款渠道流水号，用来与外部系统相互关联
     */
    private String incomeSerialNo;

    /**
     * 扣款状态
     */
    private DeductStatus deductStatus;

    /**
     * 扣款单所属资方
     * 该字段仅用于展示用，不可用于业务处理
     */
    private BankEnum assetBank;

    /**
     * 扣款序号，优先级，默认为0，有关联关系时为：1，2，3 ...
     */
    private Integer deductSeqNo;

    /**
     * 扣款单类型
     */
    private DeductBillType deductBillType;

    /**
     * 支付方式
     * 已废弃：Vh3.1.0
     */
    private PayToolItem payToolItem;

    /**
     * 创建时间
     */
    private Date createAt;

    /**
     * 更新时间
     */
    private Date updateAt;

    /**
     * 扣款描述
     */
    private String deductDesc;

    /**
     * 扣款单扩展域
     */
    private DeductBillExtInfo deductBillExtInfo;

    /**
     * 生成扣款单时需要，默认是 repayengine
     */
    private String operator;

    /**
     * 获取扩展域信息
     */
    public DeductBillExtInfo fetchExtInfo() {
        if (deductBillExtInfo == null) {
            deductBillExtInfo = DeductBillExtInfo.deepClone(null);
        }
        return deductBillExtInfo;
    }
}
