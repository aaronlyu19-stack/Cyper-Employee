package cn.caijiajia.channelcoreapi.repository.po;

import cn.caijiajia.channelcoreapi.constants.datafix.DealStatus;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.persistence.Id;
import javax.persistence.Table;
import java.time.LocalDateTime;

/**
 * <p>
 * Copyright (C) 2025/11/12 Shanghai Shuhe.Co.Ltd. All rights reserved.
 * create date: 2025/11/12 20:01
 * <p>
 *
 * @author YR
 * @version V1.0.0
 * @desc 数据修复记录
 * @datetime 2025/11/12 20:01
 **/
@Getter
@Setter
@Accessors(chain = true)
@Table(name = "bus_data_repair_record")
public class DataRepairRecord {

    /**
     * 自增主键
     */
    @Id
    private Long id;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 业务key
     */
    private String bizKey;

    /**
     * 用户id
     */
    private String uid;

    /**
     * 渠道
     */
    private String channel;

    /**
     * 处理结果
     */
    private DealStatus dealStatus;

    /**
     * 处理描述
     */
    private String msg;

    /**
     * 扩展属性
     */
    private String extInfo;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新人
     */
    private String updatedBy;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
