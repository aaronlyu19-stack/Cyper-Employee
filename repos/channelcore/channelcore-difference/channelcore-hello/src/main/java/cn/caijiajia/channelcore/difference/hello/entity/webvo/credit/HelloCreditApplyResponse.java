package cn.caijiajia.channelcore.difference.hello.entity.webvo.credit;

import cn.caijiajia.channelcore.difference.hello.entity.webvo.HelloResponseBody;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * <strong>审核申请</strong>
 * 
 * @author shaowei.duan
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HelloCreditApplyResponse extends HelloResponseBody {
	private static final long serialVersionUID = 1253948126009563616L;
	/** 用户ID **/
	private String creditId ;

}
