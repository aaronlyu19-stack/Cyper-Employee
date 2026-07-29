package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class RepayTrialResponse extends DefaultResponseBody {
	private static final long serialVersionUID = 477043089813733510L;
    private String userId;
    private String thirdOrderNo;
    private int amount;
    private int principal;
    private int fee;
    private int warrantyFee;
    private int interest;
    private int lateFee;
    private int prepaymentFee;
    /**
     * 资产管理咨询费
     */
    private int amcFee;
    private String remark;
    private String serial;
    private List<RepayTrialResp.StageRepayTrial> planRepayTrialList;
}
