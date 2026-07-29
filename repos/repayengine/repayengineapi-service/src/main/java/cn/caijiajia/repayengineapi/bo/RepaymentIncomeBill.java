package cn.caijiajia.repayengineapi.bo;

import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.enums.IncomeBillStatusEnum;
import cn.caijiajia.repayengine.common.enums.IncomeBillSynchStatusEnum;
import cn.caijiajia.repayengine.common.enums.IncomeBillTypeEnum;
import lombok.*;

import java.util.Date;
import java.util.List;

/**
 * 入账单
 * @description: 入账单
 * @author: wuqingwu
 * @create: 2024/09/25 16:00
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

    private String assetBank;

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

    /**
     * 获取扩展信息
     * @return 扩展信息
     */
    public IncomeBillExtInfo fetchExtInfo() {
        if (extInfo == null) {
            extInfo = IncomeBillExtInfo.deepClone(null);
        }
        return extInfo;
    }
}
