package cn.caijiajia.fundcore.job.repay.bank.xztrustv2;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author liuhai
 * @Date : 2024/5/28
 */
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Xztrustv2RecoveryDto {
    private String startDate;
    private String endDate;
    private String targetDate;
    private String assetId;
}
