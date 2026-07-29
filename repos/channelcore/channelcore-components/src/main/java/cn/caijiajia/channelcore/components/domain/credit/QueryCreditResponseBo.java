package cn.caijiajia.channelcore.components.domain.credit;
import cn.caijiajia.channelcore.components.domain.BaseInfoBo;
import cn.caijiajia.channelcore.components.domain.limit.CreditLimitBO;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @author xun.wang
 * @description QueryCreditResponseBo
 * @date 2020/7/17 3:42 下午
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("授信额度查询响应对象")
public class QueryCreditResponseBo  extends BaseInfoBo {
	private static final long serialVersionUID = 18501538437810179L;

    @ApiModelProperty("授信申请号")
    private String applyNo;

    @NotBlank(message = "渠道不能为空")
    private String channel;

    @ApiModelProperty("授信状态：INIT(提交成功),PROCESSING(提交处理中),SUBMIT_SUCCESS(提交审核成功),AUDITING(审核中),ACCEPT(审核通过),FAIL(处理失败),FINISH(处理完成)")
    private String creditStatus;

    @ApiModelProperty("小贷uid")
    private String uid;

    /**
     * 授信额度
     */
    private List<CreditLimitBO> creditLimitList;

    /**
     * 产品列表
     */
    private List<String> productList;

    @ApiModelProperty("响应码")
    private String code = RespChannelCoreCode.SUCCESS.getCode();

    @ApiModelProperty("响应信息")
    private String msg = RespChannelCoreCode.SUCCESS.getMsg();

}
