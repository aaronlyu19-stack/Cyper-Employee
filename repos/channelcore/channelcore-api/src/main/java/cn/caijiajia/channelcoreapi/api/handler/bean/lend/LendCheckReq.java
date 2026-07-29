package cn.caijiajia.channelcoreapi.api.handler.bean.lend;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseReq;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;

/**
 * 借款前置检查请求参数
 *
 * @author liuchenglong
 * @date 2025-02-14 16:33
 */
@Getter
@Setter
@Accessors(chain = true)
public class LendCheckReq extends BaseReq {

    private static final long serialVersionUID = 7841534919111451761L;
    /**
     * 渠道借款前置校验流水号
     */
    @NotBlank(message = "渠道借款前置校验流水号不能为空")
    private String channelLendCheckSerial;

    /**
     * 渠道授信流水号
     */
    private String channelCreditSerial;

    /**
     * 借款金额
     */
    private Integer amount;

    /**
     * 借款期数
     */
    private Integer stage;


}
