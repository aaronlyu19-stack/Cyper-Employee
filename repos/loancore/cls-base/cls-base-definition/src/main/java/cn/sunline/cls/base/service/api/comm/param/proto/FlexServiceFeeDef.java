/**
 * 
 */
package cn.sunline.cls.base.service.api.comm.param.proto;

import cn.sunline.cls.param.enums.LoanAction;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;


/** 
 * 灵活还款服务包费定义
 * 
 * @author Lisy
 * @date 2017年3月15日
 * @version 1.0 
 */
@ApiModel(value="灵活还款服务包费定义")
public class FlexServiceFeeDef extends ServiceFeeDefItem{
	/*
	 *支持服务
	*/
	@ApiModelProperty(value="支持服务 A|借款 C|结息日变更 E|展期 U|缩期 K|降额 P|全额代偿 T|终止 W|核销 R|退货 S|提前结清 V|借款撤销 I|账单重分期")
	@JsonProperty
	protected List<LoanAction> supportLoanAction;

	public List<LoanAction> getLoanAction() {
		return supportLoanAction;
	}

	public void setLoanAction(List<LoanAction> supportLoanAction) {
		this.supportLoanAction = supportLoanAction;
	}
}
