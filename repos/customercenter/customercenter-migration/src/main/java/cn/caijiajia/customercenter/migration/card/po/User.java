package cn.caijiajia.customercenter.migration.card.po;

import cn.caijiajia.customercenter.migration.job.datasyn.ISynData;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 实名用户表
 *
 * @author 付晓飞
 * @date 2024/7/16 下午3:27
 */
@Getter
@Setter
@Table(name = "user")
public class User implements ISynData {
    /**
     * 自增ID
     */
    @Id
    private Long id;

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 姓名
     */
    private String name;

    /**
     * 证件类型（1 - 身份证）
     */
    private Integer certificateType;

    /**
     * 证件号码
     */
    private String certificateNo;

    /**
     * 请求渠道
     */
    private String fromAppName;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;

    /**
     * 0 未同步，1 已同步
     */
    private Integer syncStatus;

}