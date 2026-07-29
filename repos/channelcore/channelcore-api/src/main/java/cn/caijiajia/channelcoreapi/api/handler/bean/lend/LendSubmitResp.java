package cn.caijiajia.channelcoreapi.api.handler.bean.lend;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseResp;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 借款提交响应参数
 *
 * @author liuchenglong
 * @date 2025-02-14 16:34
 */
@Getter
@Setter
@Accessors(chain = true)
public class LendSubmitResp extends BaseResp {

    private static final long serialVersionUID = -8101378547350386806L;

    /**
     * 借款状态
     * S-借款成功
     * F-借款失败
     * P-借款处理中
     */
    private String lendStatus;

    /**
     * 借款流水号
     */
    private String lendSerial;

    /**
     * 渠道借款流水号
     */
    private String channelLendSerial;

    /**
     * 订单号
     */
    private String orderNo;

    public static LendSubmitResp createResp(ResponseEnum responseEnum, LendStatus lendStatus) {
        LendSubmitResp submitResp = new LendSubmitResp();
        submitResp.setLendStatus(lendStatus.getStatus());
        submitResp.setCode(responseEnum.getCode());
        submitResp.setMsg(responseEnum.getMsg());
        return submitResp;
    }

    public static LendSubmitResp createResp(Integer code, String message, LendStatus lendStatus) {
        LendSubmitResp submitResp = new LendSubmitResp();
        submitResp.setLendStatus(lendStatus.getStatus());
        submitResp.setCode(code);
        submitResp.setMsg(message);
        return submitResp;
    }


}
