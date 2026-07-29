package cn.caijiajia.channelcore.entity.mqdto;

import cn.caijiajia.channelcore.entity.RabbitRequestBody;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 还款接入repayengine之后发出的还款结果消息
 */
@Getter
@Setter
public class RepayResultRabbitMqRequest extends RabbitRequestBody {
    private static final long serialVersionUID = 556899380123549086L;

    private String uid;
    private String result;
    private String channel;
    private String orderNo;
    private List<Integer> periodNos;
    private String repaymentId;

    //"交易金额，单位分"
    private Integer amount;
    //"实际交易金额，单位分"
    private Integer actualAmount;
    //"处理描述"
    private String handleDesc;
    //场景码
    private String sceneCode;

     private RepayApplyResultResp repayApplyResultResp;

}
