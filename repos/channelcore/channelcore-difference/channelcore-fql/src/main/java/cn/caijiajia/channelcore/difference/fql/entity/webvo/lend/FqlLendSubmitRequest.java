package cn.caijiajia.channelcore.difference.fql.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import com.alibaba.fastjson.JSONObject;
import lombok.*;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author wuxiaoxing
 * @date 2022/12/12 16:44
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FqlLendSubmitRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 8559117130836212466L;
    /**
     * 用户ID
     * 作为用户唯一标识；
     * 长度限制为40个字符；
     */
    @NotBlank(message = "用户ID必填")
    private String openId;


    /**
     * 合作方授信流水号
     * 授信接口返回的合作方授信流水号
     */
    private String creditFlowId;

    /**
     * 分期乐交易单号
     */
    @NotBlank(message = "交易单号必填")
    private String fqlOrderId;

    /**
     * 借款金额
     * 单位:元
     * 例：2500.00
     */
    @NotNull(message = "借款金额必填")
    @Min(value = 500, message = "借款金额必须大于 500元")
    private Double amount;


    /**
     * 分期数
     * 取试算返回结果中支持分期数列表
     */
    @NotNull(message = "分期数必填")
    private Integer fqNum;


    /**
     * 还款方式
     */
    @NotNull(message = "还款方式必填")
    private Integer repayType;


    /**
     * 借钱用途
     */
    @NotBlank(message = "借钱用途必填")
    private String usage;

    /**
     * 用户绑定的银行卡编号
     * 取用户银行卡列表返回结果card_list中card_index字段
     */
    @NotBlank(message = "银行卡编号必填")
    private String cardIndex;

    /**
     * 优惠券id
     */
    private String discountId;

    /**
     * 授信/交易拓展信息
     */
    private String extendInfo;

    /**
     * 查询试算详情流水号
     */
    private String querySeqNo;

}
