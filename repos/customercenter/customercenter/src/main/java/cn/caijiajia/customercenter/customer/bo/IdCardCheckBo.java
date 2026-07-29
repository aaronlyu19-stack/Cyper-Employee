package cn.caijiajia.customercenter.customer.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 校验身份证有效期业务实体类
 *
 * @author 陈敬轩
 * @date 2024/9/24 下午7:45
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class IdCardCheckBo {

    /**
     * 是否失效，true为失效，false为有效
     */
    private boolean invalid;

    /**
     * 失效原因
     */
    private String reason;

    /**
     * 原因代码
     */
    private int reasonCode;

}
