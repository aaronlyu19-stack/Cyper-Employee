package cn.caijiajia.repayengineapi.bo;

import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.enums.DeductBillType;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.enums.PayType;
import lombok.*;

import java.util.Date;

/**
 * 扣款单
 * @description: 扣款单
 * @author: wuqingwu
 * @create: 2024/09/23 10:17
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeductBill {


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

    private String assetBank;

    private Date createdAt;

    private Date updatedAt;

    /**
     * 关联业务序号，默认为0，有关联关系时为：1，2，3 ...
     */
    private Integer deductSeqNo;

    private DeductBillType deductBillType;

    private String payInstrumentNo;

    /**
     * 扩展信息
     */
    private DeductBillExtend deductBillExtend;

    /**
     * 获取扩展信息
     * @return 扩展信息
     */
    public DeductBillExtend fetchExtInfo() {
        if (deductBillExtend == null) {
            deductBillExtend = DeductBillExtend.deepClone(null);
        }
        return deductBillExtend;
    }


}
