package cn.caijiajia.accountingoperation.domain;

import lombok.Data;

/**
 * 用于统计打标记录不同状态的订单，分期条数
 */
@Data
public class TagDataRecordCount {

    private Integer orderCount;

    private Integer stageCount;

    private String handleStatus;

}