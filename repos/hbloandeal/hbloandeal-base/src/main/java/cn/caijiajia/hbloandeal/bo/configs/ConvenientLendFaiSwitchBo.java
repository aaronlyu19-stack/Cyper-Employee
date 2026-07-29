package cn.caijiajia.hbloandeal.bo.configs;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConvenientLendFaiSwitchBo {

    private boolean passSwitch = false;

    private boolean useRejectField = false;

    private boolean useLoanFailField = false;

    private boolean useFailReasonField = false;

    private String failReason;
}
