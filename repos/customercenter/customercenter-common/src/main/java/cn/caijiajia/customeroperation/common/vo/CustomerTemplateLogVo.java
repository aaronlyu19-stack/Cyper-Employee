package cn.caijiajia.customeroperation.common.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 功能描述：客户模板VO
 *
 * @author 刘豪

 * @date 2024/5/1 13:48
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CustomerTemplateLogVo {
    /**
     * 修改的模板字段编码
     */
    private String code;

    /**
     * 修改的模板字段名称
     */
    private String name;

    /**
     * 修改的字符安编码属性
     */
    private String changeAttr;
    /**
     * 修改人UID
     */
    private String uid;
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
     * 创建日期
     */
    private String createdAt;
    /**
     * 更新时间
     */
    private String updatedAt;
}
