package cn.caijiajia.payment.repository.dto;

import cn.caijiajia.payment.common.enums.CbsModifyTypeEnum;
import cn.caijiajia.payment.common.enums.CbsStatusEnum;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * CBS联行号信息DTO
 * 对应数据库表：cbs_cnaps_info
 *
 * @author CBS System
 * @date 2026-02-03
 */
@Getter
@Setter
@Table(name = "cbs_cnaps_info")
public class CbsCnapsInfo {

    /**
     * 主键ID
     */
    @Id
    private Long id;

    /**
     * 银行行别代码
     */
    private String bankCode;

    /**
     * 6位城市码
     */
    private String cityCode;

    /**
     * 联行号
     */
    private String cnapsCode;

    /**
     * 联行号类别
     */
    private String type;

    /**
     * 结束日期
     */
    private Date expiredDate;

    /**
     * 网点全名
     */
    private String fullName;

    /**
     * 联行号更新时间
     */
    private Date modifyDate;

    /**
     * 变更类别：I-新增/U-更新/D-作废
     */
    private CbsModifyTypeEnum modifyType;

    /**
     * 关联联行号
     */
    private String relateCode;

    /**
     * 行号状态：A-正常，其他异常
     */
    private CbsStatusEnum status;

    /**
     * 有效日期
     */
    private Date validDate;

    /**
     * 银行类型名称
     */
    private String bankTypeName;

    /**
     * 省份代码
     */
    private String provinceCode;

    /**
     * 城市名称
     */
    private String cityName;

    /**
     * 省份名称
     */
    private String provinceName;

    /**
     * 逻辑删除标记：0-正常/1-已删除
     */
    private Integer isDeleted;

    /**
     * 数据来源渠道类型
     */
    private String channelType;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;
}
