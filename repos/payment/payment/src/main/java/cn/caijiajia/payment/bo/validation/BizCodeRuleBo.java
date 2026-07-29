package cn.caijiajia.payment.bo.validation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author LiLinZhi
 * @date 2018-11-30 上午10:05
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class BizCodeRuleBo {
    /**
     * 用户id
     */
    private String uid;
    /**
     * 业务编码
     */
    private String bizCode;
}
