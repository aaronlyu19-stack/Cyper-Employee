package cn.caijiajia.channelcore.openapi.entity.ksqb;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.*;

/**
 * 银行卡查询响应
 *
 * @author wuxiaoxing
 * @date 2024/3/11 17:43
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class KsqbQueryCardResponse extends DefaultResponseBody {

    private static final long serialVersionUID = -2854104269938550330L;

    /**
     * 银行卡号
     */
    private String bankCardNo;
    /**
     * 手机号
     */
    private String mobile;
    /**
     * 银行编号
     */
    private String bankCode;
    /**
     * 银行名称
     */
    private String bankName;
    /**
     * 身份证号
     */
    private String idCardNo;
    /**
     * 姓名
     */
    private String name;
    /**
     * 银行卡id
     */
    private String bankCardId;

}
