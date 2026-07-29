package cn.caijiajia.channelcore.req;

import cn.caijiajia.channelcore.constants.enums.BizSceneEnum;
import cn.caijiajia.channelcore.constants.enums.LendSubmitStatusEnum;
import cn.caijiajia.channelcore.vo.ContractVO;
import cn.caijiajia.channelcore.vo.UserCardInfoVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * <strong>审核申请</strong>
 * 
 * @author shaowei.duan
 */
@Getter
@Setter
public class LendResultRequest  {

	@ApiModelProperty("同步场景")
	@NotNull(message = "同步场景不能为空")
	private BizSceneEnum bizSceneEnum;

	@ApiModelProperty("借款流水号")
	@NotBlank(message = "借款流水号不能为空")
	private String lendSerial;

	@ApiModelProperty("订单状态")
	@NotNull(message = "订单状态不能为空")
	private LendSubmitStatusEnum lendStatus;

	@ApiModelProperty("借款利率")
	private BigDecimal lendFeeRate;

	/**
	 * 卡信息列表
	 */
	@ApiModelProperty("卡信息")
	private UserCardInfoVo userCardInfo;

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

	/**
	 * 协议信息列表
	 */
	@ApiModelProperty("协议信息列表")
	@Valid
	private List<ContractVO> contractSnapshots;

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
