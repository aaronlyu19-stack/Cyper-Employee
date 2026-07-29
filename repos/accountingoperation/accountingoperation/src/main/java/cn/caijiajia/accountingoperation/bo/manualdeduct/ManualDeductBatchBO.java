package cn.caijiajia.accountingoperation.bo.manualdeduct;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @description:
 * @author: xiajiyun
 * @createDate: 2022-07-29 6:34 下午
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ManualDeductBatchBO {

    /**
     * 分片总数
     */
    Integer shardingTotal;

    /**
     * 当前分片数
     */
    Integer shardingItem;

    /**
     * 状态
     */
    private String handleStatus;

    /**
     * 批次的日期
     */
    private Date bizDate;

    /**
     * 每次查询的条数
     */
    private Integer limtCnt;

}
