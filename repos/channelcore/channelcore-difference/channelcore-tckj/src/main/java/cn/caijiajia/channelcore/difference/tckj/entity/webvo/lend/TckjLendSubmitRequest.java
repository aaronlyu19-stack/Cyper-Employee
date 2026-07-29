package cn.caijiajia.channelcore.difference.tckj.entity.webvo.lend;

import cn.caijiajia.channelcore.difference.tckj.entity.vo.FeeDetail;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2022/10/27 15:10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TckjLendSubmitRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 8759616686057150764L;

    private String openId;

    /**
     * 订单编号
     * 与机构交互唯一订单号
     */
    @NotNull(message = "‘订单编号’必填")
    private Long orderId;

    /**
     * 借款金额
     * 单位：分
     */
    @NotNull(message = "‘借款金额’必填")
    private Integer amount;

    /**
     * 借款期数
     */
    @NotNull(message = "‘借款期数’必填")
    private Integer term;


    /**
     * 其他费用
     * 依据不同机构可选，需提前沟通。数据来源于试算还款计划中的feeDetail
     */
    private List<FeeDetail> feeDetailList;

    /**
     * 借款用途
     * 0个人日常消费（默认选中）
     * 2装修
     * 3旅游
     * 4教育
     * 5医疗
     */
    private String loanUsage;

    /**
     * 放款卡号
     * 线下沟通，可配置
     */
    private String bankCard;

    /**
     * 增验信息
     * 该字段内容取决于返回结果中supplements 的选项。
     * 当机构返回需要增验supplements时，用户完成所有增验项，会通过这个字段一次性全部推送过去。
     */
    private String suppInfo;


    /**
     * 扩展信息
     * 为机构特殊配置扩展信息,eg:{"extendInfo":{"callbackUrl":"","backYards":""}}
     */
    private String extendInfo;

}
