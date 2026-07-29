package cn.caijiajia.channelcore.openapi.entity.nwd;

import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialResponse;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * 还款试算
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NwdRepayTrialResponse extends RepayTrialResponse {


    private static final long serialVersionUID = -4021851218280297401L;

    /**
     * 当前期数
     */
    private Integer period;
    /**
     * 已绑定的还款银行卡
     */
    private List<NwdRepayCard> repayCard;
}
