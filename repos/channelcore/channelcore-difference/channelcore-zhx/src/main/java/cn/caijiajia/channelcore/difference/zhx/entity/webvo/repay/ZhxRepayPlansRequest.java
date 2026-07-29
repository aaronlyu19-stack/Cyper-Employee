package cn.caijiajia.channelcore.difference.zhx.entity.webvo.repay;

import java.util.List;
import javax.validation.constraints.Size;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ZhxRepayPlansRequest extends RestFulRequestBody{
	private static final long serialVersionUID = 1L;
	/** 借据号列表 **/
	@Size( min = 1 , max = 20 , message = "最小1条借款号,最大20条借据号" )
	private List<String> loanRefNoList;
	
	public List<String> getLoanRefNoList() {
		return loanRefNoList;
	}
	public void setLoanRefNoList(List<String> loanRefNoList) {
		this.loanRefNoList = loanRefNoList;
	}
	
	
}
