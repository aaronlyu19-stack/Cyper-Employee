package cn.caijiajia.hbloandeal.lend.v2.common;

import lombok.*;

/**
 * Created by Terry on 2019/9/27.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendAmountRange {
    private int min;
    private int max;
}
