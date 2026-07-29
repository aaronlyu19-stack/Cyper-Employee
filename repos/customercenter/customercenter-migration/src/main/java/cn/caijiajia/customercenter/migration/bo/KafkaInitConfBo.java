package cn.caijiajia.customercenter.migration.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * kafka初始化配置
 *
 * @author 黄昊
 * @date 2024/7/5 6:13 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class KafkaInitConfBo {

    /**
     * 集群name
     */
    private String clusterName;

    /**
     * topic
     */
    private String topic;

    /**
     * groupId
     */
    private String groupId;

}
