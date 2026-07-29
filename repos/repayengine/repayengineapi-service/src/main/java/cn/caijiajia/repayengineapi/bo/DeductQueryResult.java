package cn.caijiajia.repayengineapi.bo;

import com.google.common.base.Enums;
import lombok.*;

/**
 * 扣款结果
 *
 * @author: wuqingwu
 * @create: 2025/05/27 17:49
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeductQueryResult {

    private String code;
    private String message;
    private DeductResult deductResult;

    public enum DeductResult {
        /**
         * 扣款状态
         */
        SUCCESS,
        FAILED,
        UNKNOWN;


        public static DeductResult value(String value) {
            return Enums.getIfPresent(DeductResult.class, value).orNull();
        }
    }
}
