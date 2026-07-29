package cn.caijiajia.payment.domain.bo.merchpay;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GetContractInfoOutput {

    /**
     * 协议对应url
     */
    private String url;

    /**
     * 协议标题
     */
    private String title;

    private TransResultStatus transResultStatus;

    private String message;

    private String code;

}
