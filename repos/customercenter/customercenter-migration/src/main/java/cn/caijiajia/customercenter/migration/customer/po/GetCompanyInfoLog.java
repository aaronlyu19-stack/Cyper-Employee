package cn.caijiajia.customercenter.migration.customer.po;

import cn.caijiajia.customercenter.migration.job.datasyn.ISynData;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Id;
import java.util.Date;

/**
 * @author 黄士民
 * @date 2024/7/19 15:39
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GetCompanyInfoLog  implements ISynData {
    /**
     * 主键id
     */
    @Id
    private Long id;
    /**
     * 用户编号
     */
    private String uid;
    /**
     * 请求公司名称
     */
    private String reqEntName;
    /**
     * 请求企业编码
     */
    private String reqCreditCode;
    /**
     * 查询结果企业名称
     */
    private String entName;
    /**
     * 查询结果企业编码
     */
    private String creditCode;
    /**
     * 查询结果状态
     */
    private String entStatus;
    /**
     * 注册日期
     */
    private Date esDate;
    /**
     * 结束日期
     */
    private Date openTo;
    /**
     * 经营范围编码
     */
    private String industryPhyCode;
    /**
     * 经营范围
     */
    private String industryCode;
    /**
     * 法人
     */
    private String frName;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
    /**
     * 查询结果code
     */
    private String resCode;
    /**
     * 查询结果msg
     */
    private String resMsg;
    /**
     * 申请流水号
     */
    private String applyId;
    /**
     * 供应商资信名称
     */
    private String supplierName;
}