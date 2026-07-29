package cn.caijiajia.accountingoperation.bo;

import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductRequestTypeEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagRequestTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;
import java.util.List;

/**
 * job通用参数
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobCommonBo {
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

    /**
     * 请求类型
     */
    private ManualDeductRequestTypeEnum requestType;

    /**
     * 请求类型
     */
    private String tagRequestType;
}
