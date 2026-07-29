package cn.caijiajia.customercenter.operation.po;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 功能描述：客户信息模版表修改日志
 *
 * @author 刘豪
 * @date 2024/4/30 15:59
 */
@Getter
@Setter
@Builder
@Table(name = "customer_template_log")
public class CustomerTemplateLog {
    /**
     * 主键id
     */
    @Id
    private Long id;
    /**
     * 租户id
     */
    private String tenantId;
    /**
     * 修改的模板字段编码
     */
    private String code;
    /**
     * 修改的字符安编码属性
     */
    private String changeAttr;
    /**
     * 信息分类
     */
    private String templateType;
    /**
     * 业务流水号，这里会存储审批的工单
     */
    private String bizSerial;
    /**
     * 新建/更新/追加/删除
     */
    private String action;
    /**
     * 修改前数据
     */
    private String lastInfo;
    /**
     * 修改后数据
     */
    private String currInfo;
    /**
     * 创建人姓名
     */
    private String createdBy;
    /**
     * 创建人UID
     */
    private String createdUid;
    /**
     * 创建日期
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
}
