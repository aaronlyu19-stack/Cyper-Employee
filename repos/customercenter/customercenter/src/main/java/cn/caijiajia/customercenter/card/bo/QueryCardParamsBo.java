package cn.caijiajia.customercenter.card.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 卡查询参数bo
 *
 * @author 黄昊
 * @date 2024/5/8 5:13 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QueryCardParamsBo {

    /**
     * 卡号
     */
    private String cardNo;

    /**
     * 用户id
     */
    private String uid;

    /**
     * 客户号
     */
    private String customerNo;

    /**
     * 是否查询预绑卡
     */
    private Boolean withPre;

    /**
     * 是否查询注销户
     */
    private Boolean withClose;


}
