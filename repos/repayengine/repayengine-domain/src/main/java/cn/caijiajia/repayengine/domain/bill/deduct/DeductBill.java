package cn.caijiajia.repayengine.domain.bill.deduct;

import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.enums.DeductBillType;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.Date;

/**
 * @author shehong
 * @date 2018/11/30
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class DeductBill extends BaseDeductBill {

    private String uid;


    private String repayApplyNo;


    private String repaymentBillNo;


    private String deductBillNo;


    private PayChannel payChannel;


    private PayType payType;


    private Integer deductAmount;


    private Integer realDeductAmount;


    private String incomeSerialNo;


    private DeductStatus deductStatus;

    private String deductDesc;

    private BankEnum assetBank;

    private Date createAt;

    private Date updateAt;

    /**
     * 还款日期-扣款单生成的日期
     */
    private Date repayDate;
    /**
     * 关联业务序号，默认为0，有关联关系时为：1，2，3 ...
     */
    private Integer deductSeqNo;

    private DeductBillType deductBillType;

    private String payInstrumentNo;

    private PayToolItem payItem;

    private DeductBillExtInfo extInfo;

    /**
     * 根据支付工具构造扣款单,涉及支付工具中payInstrumentNo的转换(如 cardId->cardNo,
     * accountId->accountNo,bizSerial->bizSerial)
     **/
    public static DeductBill build(PayToolItem payToolItem) {
        return DeductBill.builder()
                .deductBillType(DeductBillType.NORMAL)
                .payItem(PayToolItem.builder()
                        .payType(payToolItem.getPayType())
                        .payInstrumentNo(payToolItem.getPayToolNo())
                        .payedAmount(payToolItem.getPayedAmount())
                        .payableAmount(payToolItem.getPayableAmount())
                        .build())
                .build();
    }

    @Override
    public DeductBillExtInfo fetchExtInfo() {
        if (extInfo == null) {
            extInfo = DeductBillExtInfo.deepClone(null);
        }
        return extInfo;
    }
}
