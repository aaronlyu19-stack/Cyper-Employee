package cn.caijiajia.channelcore.req;

import cn.caijiajia.channelcore.vo.ContractVO;
import cn.caijiajia.channelcore.vo.UserLendInfoVo;
import cn.caijiajia.channelcore.vo.UserCardInfoVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * <strong>审核申请</strong>
 *
 * @author shaowei.duan
 */
@Getter
@Setter
public class LendApplyRequest  {

    @ApiModelProperty("借款流水号")
    @NotBlank(message = "借款流水号不能为空")
    private String lendSerial;

    @ApiModelProperty("小贷uid")
    @NotBlank(message = "小贷uid不能为空")
    private String uid;

    /**
     * 借款信息
     */
    @ApiModelProperty("借款信息")
    @NotNull(message = "借款信息不能为空")
    private UserLendInfoVo userLendInfo;

    /**
     * 卡信息列表
     */
    @ApiModelProperty("卡信息列表")
    private UserCardInfoVo userCardInfo;

    /**
     * 协议信息列表
     */
    @ApiModelProperty("协议信息列表")
    private List<ContractVO> contractSnapshots;

}
