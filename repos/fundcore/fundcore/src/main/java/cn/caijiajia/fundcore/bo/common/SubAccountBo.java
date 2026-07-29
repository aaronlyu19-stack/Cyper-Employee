package cn.caijiajia.fundcore.bo.common;

import lombok.*;

/**
 * Created by wangzhiwei on 2019/9/6.
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SubAccountBo {
    private Integer bankAmount;
    private Integer shuheAmount;
}
