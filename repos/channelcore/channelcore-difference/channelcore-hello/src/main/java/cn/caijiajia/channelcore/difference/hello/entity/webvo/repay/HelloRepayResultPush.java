package cn.caijiajia.channelcore.difference.hello.entity.webvo.repay;

import java.util.List;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HelloRepayResultPush extends RestFulRequestBody {
    private static final long serialVersionUID = 1253948126009563513L;

    /**
     * 还款结果0:还款成功1:还款失败2:处理中3:无申请记录
     **/
    private Integer result;

    /**
     * 放款申请编号
     **/
    private String loanApplyId;

    /**
     * 扣款编号（哈啰方）
     **/
    private String repayApplyId;

    /**
     * 合作方扣款编号（合作方）
     **/
    private String thirdCode;

    /**
     * 还款类型1：主动扣款2：合作方代扣
     **/
    private String repayType;

    /**
     * 还款期次多期以逗号隔开
     **/
    private String periods;

    private List<HelloRepayPlanPush> details;

}
