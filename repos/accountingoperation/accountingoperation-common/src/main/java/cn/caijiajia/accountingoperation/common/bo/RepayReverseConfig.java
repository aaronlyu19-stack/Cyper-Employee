package cn.caijiajia.accountingoperation.common.bo;

import cn.caijiajia.accountingoperation.common.constants.Constants;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Name: RepayReverseConfig<br>
 * Date: 2018/5/18<br>
 * Time: 下午4:27<br>
 *
 * @author yaocheng
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RepayReverseConfig {
    private Integer batchSize = 20;
    private Integer workOrderEffectDays = 5;
    /**
     * 人工发单 的发单经办可能的角色 uid
     * 当前是 `催收／客服`
     */
    private List<String> currentRoleIds;
    /**
     * 相关告警的邮件
     */
    private List<String> alertEmails;

    private int alertThreshold = 3;

    private String processKey;

    private Integer dueDate;

    private String auditorUrl;

    private String operatorUrl;

    private int newFlag = 0;

    private int retryJobUpdateErrorRecord = 0;

    private String folderPath;

    private int cooperationWithChargeUp = 0;

    /**
     * 还款冲销调用loancore开关，close-调用防腐层，open-调用loancore
     */
    private String repayReverseLoanCore = Constants.CLOSE;

    /**
     * 批量冲销的入账流水号，逗号分隔
     */
    private String batchReverseIncomeSerials = "";

}
