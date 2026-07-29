package cn.caijiajia.repayengine.common.resp;

import cn.caijiajia.feecalculator.common.constant.RepayTxnModel;
import cn.sunline.feignclient.model.tfc.AdjustAmountInfoBoFeign;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2020/5/14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StagePlanRepayComponent {

    private String stageOrderNo;

    private String stagePlanNo;

    private Integer stageNo;

    private List<RepayComponentInfo> repayComponentInfoList;
    private List<RepaySubComponentInfo> repaySubComponentInfoList;

    /**
     * 查询入账明细返回入账流水号，exBizOrderId即re的deductBillNo。
     */
    private String deductBillNo;

    /**
     * 账期号
     */
    private String billNo;

    /**
     * 余额成分入账明细
     * k=成分，v=各对应值
     */
    private Map<String, AdjustAmountInfoBoFeign> adjustAmountInfoMap;

    /**
     * IncomeNotifyDetailResp.IncomeStatus
     * 资方入账状态
     */
    private String fundIncomeStatus;

    /**
     * 还款模式
     */
    private RepayTxnModel repayTxnModel;

    /**
     * 还款场景
     */
    private String repayScene;

    /**
     * 回灌类型,NORMAL-常规,ALL_RECHARGE-全回灌,PF_RECHARGE-本息回灌
     */
    private String rechargeType;
}
