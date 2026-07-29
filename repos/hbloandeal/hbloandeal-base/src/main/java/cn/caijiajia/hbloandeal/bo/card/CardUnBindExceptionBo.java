package cn.caijiajia.hbloandeal.bo.card;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author: chenjingxuan
 * @Date: Created in 下午3:53 2025/3/6
 * @Description: 卡解绑异常Bo
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardUnBindExceptionBo {

    /** 异常码 */
    private Integer code;

    /** 异常信息 */
    private String message;

}
