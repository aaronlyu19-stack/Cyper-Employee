package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayResultPush extends RestFulRequestBody {
	private static final long serialVersionUID = 7346126561831213730L;
	private String result;
    private String reasonCode;
    private String reasonMsg;
    private String userId;
    private String thirdOrderNo;
    private String repaymentId;
    private String periodNos;
    private Integer amount;
    private Integer principal;
    private Integer fee;
    private Integer warrantyFee;
    private Integer interest;
    private Integer lateFee;
    private Integer prepaymentFee;
    private long resultTime;
    private String remark;
}
