package cn.caijiajia.fundcore.bo.job;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 通用批量客户信息更新bo
 *
 * @author huchen
 * @date 2024/10/25
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommonBatchCustomerInfoUpdateBo {

    /**
     * uid
     */
    private List<String> uidList;
    /**
     * 文件路径
     */
    private String ossPath;
    /**
     * 资方
     */
    private String bank;
    /**
     * 更新字段
     */
    private List<String> updateColumns;
    /**
     * 补传类型
     */
    private List<String> typeList;
    /**
     * 桶名
     */
    private String bucket;

}
