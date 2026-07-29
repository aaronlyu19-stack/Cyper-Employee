package cn.caijiajia.hbloandeal.lend.layout;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 借款组件耗时信息
 *
 * @author gyk
 * @date 2024/6/26 20:39
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendComponentTimesBo {

    private String componentKey;

    private long executionTime;

}
