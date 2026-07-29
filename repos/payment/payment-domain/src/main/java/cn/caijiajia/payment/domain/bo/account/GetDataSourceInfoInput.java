package cn.caijiajia.payment.domain.bo.account;

import cn.caijiajia.payment.common.enums.TaskTypeEnum;
import cn.caijiajia.payment.domain.dto.account.AccountInfoDo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GetDataSourceInfoInput {
    /**
     * 任务类型
     */
    private TaskTypeEnum taskTypeEnum;
    /**
     * 账户信息
     */
    private AccountInfoDo accountInfoDo;
    /**
     * 交易时间
     */
    private Date transDate;
}
