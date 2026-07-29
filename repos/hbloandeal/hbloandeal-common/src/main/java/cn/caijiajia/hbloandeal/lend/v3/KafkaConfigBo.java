package cn.caijiajia.hbloandeal.lend.v3;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * kafka 配置信息
 *
 * @author gyk
 * @date 2024/08/08 10:37 AM
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KafkaConfigBo {

    private String topic = "lend-cost-timing";

    private String clusterName;

    private String groupId = "loandealCost";
}
