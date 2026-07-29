package cn.caijiajia.repayengine.domain.bill.repayment;

import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.enums.IncomeBillStatusEnum;
import cn.caijiajia.repayengine.common.enums.IncomeBillSynchStatusEnum;
import cn.caijiajia.repayengine.common.enums.IncomeBillTypeEnum;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import lombok.*;

import java.util.Date;
import java.util.List;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2024/04/09 19:30
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepaymentIncomeBill {
    private String uid;

    private String incomeBillNo;

    private String repayApplyNo;

    private String repaymentBillNo;

    private Integer incomeSeqNo;

    private IncomeBillTypeEnum incomeType;

    private IncomeBillStatusEnum incomeStatus;

    private IncomeBillSynchStatusEnum synchStatus;

    private BankEnum assetBank;

    private String assetId;

    private List<IncomeBillOrderInfo> incomeOrderList;

    private String repayScene;

    /**
     * 如果有值则为List<StagePlanRepayComponent> 该对象的JSON串
     */
    private String fundIncomeDetail;

    private IncomeBillExtInfo extInfo;

    private Date createdAt;

    private Date updatedAt;

    public IncomeBillExtInfo fetchExtInfo() {
        if (extInfo == null) {
            extInfo = IncomeBillExtInfo.deepClone(null);
        }
        return extInfo;
    }



}
