package cn.caijiajia.fundcore.bo.reconv2;

import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import lombok.*;

import java.util.Date;
import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StageOrderReconCondition {

    private Date reconDate;

    private String bank;

    private ReconResultStatus reconResultStatus;

    private List<String> hbStatusList;
}
