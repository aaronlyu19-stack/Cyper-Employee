package cn.caijiajia.lendengine.bo;

import lombok.*;

/**
 * 耗时埋点记录bo
 *
 * @author gyk
 * @date 2024/08/14 11:31 AM
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CostTimeBo {

    private String nodeName;

    private long nodeTime;

}
