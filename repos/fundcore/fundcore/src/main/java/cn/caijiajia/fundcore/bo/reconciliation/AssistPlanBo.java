package cn.caijiajia.fundcore.bo.reconciliation;

import cn.caijiajia.fundcore.bo.fundcorebo.enhance.IBankAware;
import cn.caijiajia.fundcore.domain.StagePlan;
import lombok.*;

import java.util.Date;
import java.util.List;

/**
 * Created by zhanghao on 2019/8/26.
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AssistPlanBo implements IBankAware {
    private String bizSerial;

    private String xwContractNo;

    private String stageOrderNo;

    private List<Integer> stageNo;

    private List<StagePlan> stagePlans;

    private Date date;

    @Override
    public String getBank() {
        return null;
    }

    @Override
    public void setBank(String bank) {

    }
}
