package cn.caijiajia.accountingoperation.bo.offlinerepay;

import cn.caijiajia.accountingoperation.common.bo.kuaiyu.KuaiyuFeeRepayBo;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * Date:2019/1/17
 * Time:上午11:49
 *
 * @author:lilongsheng
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TryRepayPlansBo {

    /*
     * 用户uid
     * */
    private String uid;

    /*
     * 业务类型
     * */
    private BusinessTypeEnum businessType;

    /*
     * 账单制还款金额，账单制还款时必传
     * */
    private Integer lockAmount;

    /*
     * 账单周期,不传则默认所有账期
     * */
    private String billCycle;

    /*
     * 分期计划列表
     * */
    private List<String> stagePlanNoList;

    /*
     * 锁分期流水号
     * */
    @NotBlank(message = "lockSerial不能为空")
    private String lockSerial;

    /*
     * 还款方式,空传入时默认值是 MANUAL_REPAY("主动还款")
     * */
    private String deductType;

    /**
     * 快鱼费用信息
     */
    private KuaiyuFeeRepayBo kuaiyuFeeRepayBo;
}
