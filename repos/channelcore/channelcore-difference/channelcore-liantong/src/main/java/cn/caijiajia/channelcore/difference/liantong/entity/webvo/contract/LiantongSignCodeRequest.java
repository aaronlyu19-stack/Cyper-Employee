package cn.caijiajia.channelcore.difference.liantong.entity.webvo.contract;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class LiantongSignCodeRequest {

    private static final long serialVersionUID = 1121212333421300L;

    @NotBlank(message = "协议类型不能为空")
    private String protocolType;

    //资金方编码
    private String fundCode;


    //银行卡号
    private String bankNo;

}
