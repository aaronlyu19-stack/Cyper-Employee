package cn.caijiajia.hbloandeal.bo;

import lombok.*;

/**
 * @Author: Panyuanyuan
 * @Date: Created in 下午5:17 2018/1/23
 * @Description:
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DarkPeriodBo {

    /** 是否是黑暗期 */
    private Boolean darkPeriod;

    /** 返回话术 */
    private String message;
}
