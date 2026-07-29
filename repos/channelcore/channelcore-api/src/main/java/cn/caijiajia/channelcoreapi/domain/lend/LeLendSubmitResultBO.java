package cn.caijiajia.channelcoreapi.domain.lend;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * lendengine 借款提交结果
 *
 * @author liuchenglong
 * @date 2025-02-25 19:38
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LeLendSubmitResultBO {
    /**
     * 响应码
     */
    private int respCode;

    /**
     * 响应描述
     */
    private String respMsg;

    /**
     * 业务订单号 ORD20230513161533
     */
    private String orderNo;

    /**
     * 担保订单编号 ZHX20230513161533
     */
    private String guaranteeOrderNo;

    /**
     * 放款状态：lent:放款成功、rejected:风控拒绝、lendFailed:放款失败、lending:放款中、auditing:风控审核中
     */
    private String lendStatus;


    public boolean isSuccess() {
        return 200 == this.respCode;
    }

}
