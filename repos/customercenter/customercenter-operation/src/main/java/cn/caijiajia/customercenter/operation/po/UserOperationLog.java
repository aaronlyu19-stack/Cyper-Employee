package cn.caijiajia.customercenter.operation.po;

/**
 * 功能描述：
 *
 * @author 刘豪
 * @date 2024/7/1 15:48
 */

import lombok.*;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 运营端用户操作日志表
 * Description: 运营端用户操作日志表
 * Copyright: 数禾科技 Copyright(c) 2024-07-01
 *
 * @author firekylin
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "user_operation_log")
public class UserOperationLog {
    /**
     * 主键id
     */
    @Id
    private Long id;
    /**
     * 客户UID
     */
    private String uid;
    /**
     * 客户号
     */
    private String customerNo;
    /**
     * 操作人UID index
     */
    private String operationBy;
    /**
     * 操作人者姓名
     */
    private String operatorName;
    /**
     * 操作类型: QUERY(查询) MODIFY(修改)
     */
    private String operationType;
    /**
     * 操作人IP
     */
    private String operatorIp;
    /**
     * 访问数据类型
     */
    private String dataType;

    /**
     * 查询参数
     */
    private String queryParam;

    /**
     * 访问结果
     */
    private String operationResult;
    /**
     * 创建日期
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
}
