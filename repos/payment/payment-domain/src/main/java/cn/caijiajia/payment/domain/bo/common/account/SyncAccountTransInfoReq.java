package cn.caijiajia.payment.domain.bo.common.account;

import java.util.Date;

import cn.caijiajia.payment.common.enums.AccountTypeV2Enum;
import cn.caijiajia.payment.common.enums.TaskTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class SyncAccountTransInfoReq {

    private AccountTypeV2Enum accountTypeV2Enum;
    private TaskTypeEnum taskTypeEnum;
    private String accountId;
    private String accountNo;

    private Date startTime;
    private Date endTime;

}
