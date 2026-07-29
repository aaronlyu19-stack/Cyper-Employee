package cn.caijiajia.channelcore.service.bo.repay;

import cn.caijiajia.channelcore.enums.RepayModeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayTrialReq {

    private List<Integer> stages;

    private String thirdOrderNo;

    private String channel;

    private RepayModeEnum repayMode;

}
