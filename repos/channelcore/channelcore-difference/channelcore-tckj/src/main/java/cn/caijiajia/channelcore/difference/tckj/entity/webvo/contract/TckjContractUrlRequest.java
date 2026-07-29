package cn.caijiajia.channelcore.difference.tckj.entity.webvo.contract;

import cn.caijiajia.channelcore.difference.tckj.constants.contract.ContractType;
import cn.caijiajia.channelcore.difference.tckj.constants.credit.LoanUsage;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * <pre>
 * 58同城查询合同地址请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TckjContractUrlRequest extends RestFulRequestBody {

    private static final long serialVersionUID = -3635833250801803311L;
    /**
     * 订单编号
     */
    private String orderId;
    /**
     * 合同展示类型
     * @see ContractType
     */
    @NotNull(message = "合同展示类型不能为空")
    private Integer contractType;
    /**
     * 银行卡号
     * 借款页面合同时必传
     */
    private String bankCard;
    /**
     * 银行名称
     * 借款页面合同时必传
     */
    private String bankName;
    /**
     * 借款金额
     * 借款页面合同时必传
     */
    private Integer amount;
    /**
     * 期数
     * 借款页面合同时必传
     */
    private Integer term;
    /**
     * 借款用途
     * @see LoanUsage
     * 借款页面合同时必传
     */
    private Integer loanUsage;
    /**
     * 用户姓名
     * 只显示最后一个字，其他*填充
     */
    @NotBlank(message = "用户姓名不能为空")
    private String realName;
    /**
     * 身份证号
     * 只显示前3和后2位，其他*填充
     */
    @NotBlank(message = "身份证号不能为空")
    private String idCard;
    /**
     * 用户ID
     */
    @NotBlank(message = "用户ID不能为空")
    private String openId;

}
