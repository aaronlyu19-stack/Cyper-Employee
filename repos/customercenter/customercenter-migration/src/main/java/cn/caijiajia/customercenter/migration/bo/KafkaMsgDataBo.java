package cn.caijiajia.customercenter.migration.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author 黄昊
 * @date 2024/7/8 10:46 AM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class KafkaMsgDataBo {

    /**
     * 表名
     */
    private String tableName;

    /**
     * 唯一键类型
     */
    private String dataPkType;

    /**
     * 唯一键
     */
    private String dataPk;

    /**
     * 操作类型
     */
    private String operation;

}
