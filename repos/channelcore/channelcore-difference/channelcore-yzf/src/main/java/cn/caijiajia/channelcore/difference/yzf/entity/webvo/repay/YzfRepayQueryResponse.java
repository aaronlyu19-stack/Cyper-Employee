package cn.caijiajia.channelcore.difference.yzf.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class YzfRepayQueryResponse extends DefaultResponseBody {
	private static final long serialVersionUID = 2145668396697436391L;
    private String userId;
    private String thirdOrderNo;
    private String repaymentId;
    private String periodNos;
    private Integer amount;
    private Integer principal;
    private Integer fee;
    private Integer warrantyFee;
    private Integer interest;
    private long resultTime;
    private String remark;
}
