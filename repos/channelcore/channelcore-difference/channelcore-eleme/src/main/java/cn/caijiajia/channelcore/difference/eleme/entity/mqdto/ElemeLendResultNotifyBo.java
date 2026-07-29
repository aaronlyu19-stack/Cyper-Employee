package cn.caijiajia.channelcore.difference.eleme.entity.mqdto;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ElemeLendResultNotifyBo extends RestFulRequestBody {
    private static final long serialVersionUID = 6548405618655943861L;
    /** 用户id **/
    private String userId;

	/** 借据号 **/
	private String loanOrderNo;

	/** 借款时间 **/
	private String loanSubmitTime;

	/** 借款金额 **/
	private String loanAmount ;

	/** 借款利率 **/
	private String loanRate;

	/** 借款状态 **/
	private String loanStatus;

	/** 借款期次  **/
	private String loanTerm;

}
