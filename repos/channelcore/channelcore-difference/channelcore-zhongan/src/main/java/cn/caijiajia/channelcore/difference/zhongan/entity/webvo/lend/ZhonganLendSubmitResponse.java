package cn.caijiajia.channelcore.difference.zhongan.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZhonganLendSubmitResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 4968754042242660975L;
    /**
     * 外部借款订单编号
     **/
    private String loanOuterNo;
    /**
     * 供应商借款协议号
     **/
    private String loanContractNo;
    /**
     * 资金方编码
     **/
    private String fundCode;
    private String fundName;
    private String verifyList;
    /**
     * 放款状态
     **/
    private String status;
    /**
     * 是否需要短信验证码
     **/
    private boolean verifyCodeRequired ;
    /**
     * 结果描述
     **/
    private String resultMsg;
    /**
     * 错误编码(线下约定)
     **/
    private String resultCode;
}

