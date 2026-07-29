package cn.caijiajia.fundcore.job.repay.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author liuhai
 * @Date : 2023/10/30
 */
@Setter
@Getter
@NoArgsConstructor
public class FundcoreBankRepayPausedRepairDto {
    private String hour;
    private String bank;

    @Override
    public String toString() {
        return "FundcoreBankRepayPausedRepairDto{" +
                "bank='" + bank + '\'' +
                ", hour='" + hour + '\'' +
                '}';
    }


}
