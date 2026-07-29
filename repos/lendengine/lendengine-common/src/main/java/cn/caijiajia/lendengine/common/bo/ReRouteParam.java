package cn.caijiajia.lendengine.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReRouteParam {

    private boolean isOpen;

    private ParamSwitch paramSwitch;

    @Data
    public class ParamSwitch {
        private boolean stageSwitch;
        private boolean cardSwitch;
        private boolean amountSwitch;
        private boolean repayWaySwitch;
        private boolean couponSwitch;
    }
}
