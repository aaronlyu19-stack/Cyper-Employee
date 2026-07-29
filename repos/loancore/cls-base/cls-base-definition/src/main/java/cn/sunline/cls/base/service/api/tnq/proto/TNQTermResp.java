package cn.sunline.cls.base.service.api.tnq.proto;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.cls.base.service.api.comm.loan.proto.LoanDetailItem;
import cn.sunline.rpc.common.txn.process.RespInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


/**
 * 分期明细查询返回体
 * @author admin
 *
 */
@ApiModel(value="分期明细查询返回体")
public class TNQTermResp extends RespInfo {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 借据信息
	 */
	@ApiModelProperty(value="借据信息")
	@JsonProperty
	private List<LoanDetailItem> loanList = new ArrayList<LoanDetailItem>();

	public List<LoanDetailItem> getLoanList() {
		return loanList;
	}

	public void setLoanList(List<LoanDetailItem> loanList) {
		this.loanList = loanList;
	}

}
