package cn.caijiajia.hbloandeal.bo;

import lombok.*;

/**
 * @Author: Panyuanyuan
 * @Date: Created in 下午10:35 2018/3/14
 * @Description:
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderEarlyRepayMsgBo {

    /** 提前结清 */
    private String earlyClear;
}
