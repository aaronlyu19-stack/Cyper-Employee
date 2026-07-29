package cn.caijiajia.channelcore.repository.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 参数映射配置
 * Description: 参数映射配置
 * Copyright: 数禾科技 Copyright(c) 2024-11-05
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "params_map_config")
public class ParamsMapConfig {
    /**
     * 自增id
     */
    @Id
    private Long id;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 接口编号
     */
    private String interfaceCode;
    /**
     * 参数类型
     */
    private String paramType;
    /**
     * 层级
     */
    private Integer level;
    /**
     * 字段
     */
    private String fieldKey;
    /**
     * 字段名
     */
    private String fieldName;
    /**
     * 内部字段地址
     */
    private String innerFieldPath;
    /**
     * 内部字段类型
     */
    private String innerFieldType;
    /**
     * 外部字段地址
     */
    private String outerFieldPath;
    /**
     * 外部字段类型
     */
    private String outerFieldType;
    /**
     * 外部字段父节点
     */
    private String fieldParent;
    /**
     * 字段处理类型
     */
    private String fieldHandleType;
    /**
     * 字段处理值
     */
    private String fieldHandleValue;
    /**
     * 字段校验
     */
    private String fieldCheck;
    /**
     * 配置值
     */
    private String configValue;
    /**
     * 字段分隔符
     */
    private String fieldSplit;
    /**
     * 扩展属性
     */
    private String extInfo;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 创建人
     */
    private String createBy;
    /**
     * 修改时间
     */
    private Date updatedAt;
    /**
     * 修改人
     */
    private String updateBy;
}
