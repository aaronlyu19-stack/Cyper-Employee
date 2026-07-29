package cn.caijiajia.channelcore.components.domain.lend;

import cn.caijiajia.channelcore.components.domain.BaseInfoBo;
import cn.caijiajia.channelcore.components.domain.UserCardInfoBo;
import cn.caijiajia.channelcore.components.domain.contract.ContractInfoBO;
import cn.caijiajia.channelcore.constants.enums.BizSceneEnum;
import cn.caijiajia.channelcore.constants.enums.LendSubmitStatusEnum;
import cn.caijiajia.channelcore.resp.BaseResp;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * <strong>审核申请</strong>
 * 
 * @author shaowei.duan
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendSyncAuditResultBO extends BaseInfoBo {


	@ApiModelProperty("借款流水号")
	@NotBlank(message = "借款流水号不能为空")
	private String lendSerial;

	@ApiModelProperty("订单状态")
	private LendSubmitStatusEnum lendStatus;
	/**
	 * 放款失败原因
	 */
	@ApiModelProperty("放款失败原因")
	private String resMsg;
	/**
	 * 放款失败CODE
	 */
	@ApiModelProperty("放款失败CODE")
	private String resCode;

	@ApiModelProperty("同步场景")
	private BizSceneEnum bizSceneEnum;

	/**
	 * 协议信息列表
	 */
	@ApiModelProperty("协议信息列表")
	private List<ContractInfoBO> contractSnapshots;

	/**
	 * 卡信息列表
	 */
	@ApiModelProperty("卡信息列表")
	private UserCardInfoBo userCardInfo;

	@ApiModelProperty("借款利率")
	private BigDecimal lendFeeRate;

	/**
	 * 业务类型：借款LOAN，预借款PRE_LOAN
	 */
	@ApiModelProperty(value = "借款用途")
	private String lendPurpose;

	@ApiModelProperty("审核时间")
	private Date auditTime;

	@ApiModelProperty("资信场景，透传字段")
	private String creditType;
}
