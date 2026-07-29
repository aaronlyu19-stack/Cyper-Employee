package cn.caijiajia.lendengine.common.resp;

import cn.caijiajia.lendengine.common.bo.LendQuestion;
import cn.caijiajia.lendengine.common.bo.RepayTypeBo;
import cn.caijiajia.lendengine.common.bo.StageBoV2;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendRouteV2Resp extends LendengineBaseResp {
	/**
	 * 资方
	 */
	private String assetBank;
	/**
	 * 资方产品
	 */
	private String assetProductId;
	/**
	 * 下限
	 */
	private Integer minLend;
	/**
	 * 上限
	 */
	private Integer maxLend;

	@ApiModelProperty(value = "可用额度金额上限")
	private Integer availableMaxLend;

	/**
	 * 借款账户类型(BT,TT_CREDITED,TT_NO_CREDIT)
	 */
	private String lendAccountType;

	/**
	 * 问卷
	 */
	private List<LendQuestion> loanQuestions;

	/**
	 * 资方期数
 	 */
	private List<StageBoV2> stageList;

	/**
	 * 还款方式
	 */
	private List<RepayTypeBo> repayTypList;

	/**
	 * 对于适用满足APR的用户，使用新的product
	 */
	private String product;

}
