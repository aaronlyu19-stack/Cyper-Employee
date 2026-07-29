package cn.caijiajia.channelcore.difference.ppd.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * <strong>审核申请</strong>
 * 
 * @author xun.wang
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PPdCreditApplyResponse extends RestFulResponseBody {

	private static final long serialVersionUID = 1111111222221111L;
	/** 用户ID **/
	private String creditId ;

}
