package cn.caijiajia.fundcore.bo.credit;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 协议信息
 *
 * @Author wuhw
 * @Date 2021/11/07
 * @Version 1.0
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JtAgreementVo {

    /**
     * 协议名称
     */
    private String name;

    /**
     * 协议编号
     */
    private String agreementNo;

    /**
     * 协议url
     */
    private String url;

    /**
     * 协议列表顺序
     */
    private String order;
}
