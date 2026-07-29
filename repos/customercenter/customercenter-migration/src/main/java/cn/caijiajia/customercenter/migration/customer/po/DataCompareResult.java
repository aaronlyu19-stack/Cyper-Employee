package cn.caijiajia.customercenter.migration.customer.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 数据比对结果
 *
 * @author 付晓飞
 * @date 2024/8/17 下午6:04
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "data_compare_result")
public class DataCompareResult {
    /**
     * 主键ID
     */
    @Id
    private Long id;

    /**
     * 数据类型
     */
    private String dataType;

    /**
     * 数据类型描述
     */
    private String dataTypeDecs;

    /**
     * 数据表名称
     */
    private String dataTable;

    /**
     * 数据唯一标识类型:uid,id,customer_no,card_id(逐条比对落入)
     */
    private String dataPkType;

    /**
     * 数据唯一标识(逐条比对落入)
     */
    private String dataPk;

    /**
     * 对比类型:逐条比对（ONE_BY_ONE），数量汇总比对（COUNT_COMPARE）
     */
    private String compareType;

    /**
     * 汇总比对时原数据总量
     */
    private Long originalCnt;

    /**
     * 汇总比对时目标数据总量
     */
    private Long targetCnt;

    /**
     * 比对结果：PASS通过|REJECT不通过|SKIP跳过比对
     */
    private String compareResult;

    /**
     * 比对不通过原因
     */
    private String errorMsg;

    /**
     * 重试次数
     */
    private byte retryTimes;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;

}