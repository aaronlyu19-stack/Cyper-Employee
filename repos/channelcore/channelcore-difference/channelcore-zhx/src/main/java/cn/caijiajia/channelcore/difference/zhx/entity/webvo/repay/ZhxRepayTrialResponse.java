package cn.caijiajia.channelcore.difference.zhx.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ZhxRepayTrialResponse extends DefaultResponseBody {
    private String userId;
    private String thirdOrderNo;
    private int amount;
    private int principal;
    private int fee;
    private int warrantyFee;
    private int interest;
    private int lateFee;
    private int prepaymentFee;
    private String remark;
    private String serial;
    private List<RepayTrialResp.StageRepayTrial> planRepayTrialList;

}
