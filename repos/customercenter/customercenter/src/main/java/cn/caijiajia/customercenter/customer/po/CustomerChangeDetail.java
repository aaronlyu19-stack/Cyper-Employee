package cn.caijiajia.customercenter.customer.po;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 客户主信息变更明细记录表
 *
 * @author 付晓飞
 * @date 2024/6/26 7:05 下午
 */
@Getter
@Setter
@EqualsAndHashCode(exclude = {"id", "createdAt", "updatedAt", "dataType"})
@Table(name = "customer_change_detail")
public class CustomerChangeDetail {

    /**
     * 主键ID
     */
    @Id
    private Long id;

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 客户姓名
     */
    private String name;

    /**
     * 性别,男、女、未知
     */
    private String gender;

    /**
     * 国籍，中国
     */
    private String nationality;

    /**
     * 证件类型，身份证、护照
     */
    private String certificateType;

    /**
     * 证件号码，目前只有身份证号码
     */
    private String certificateNo;

    /**
     * 客户民族
     */
    private String nation;

    /**
     * 籍贯
     */
    private String birthPlace;

    /**
     * 身份证地址
     */
    private String identificationAddress;

    /**
     * 证件有效期开始
     */
    private String certificateValidFrom;

    /**
     * 证件有效期结束
     */
    private String certificateValidTo;

    /**
     * 发证机关
     */
    private String issueGroup;

    /**
     * 正面imageId
     */
    private String certificateFrontId;

    /**
     * 反面imageId
     */
    private String certificateBackId;

    /**
     * 最新联系手机号码
     */
    private String latestMobile;

    /**
     * 最新联系地址
     */
    private String latestDetailAddress;

    /**
     * 数据类型：before_change 变更前|after_change 变更后
     */
    private String dataType;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;

    public boolean isNull() {
        return StringUtils.isNotBlank(this.certificateNo) && StringUtils.isNotBlank(this.certificateBackId)
                && StringUtils.isNotBlank(this.certificateFrontId) && StringUtils.isNotBlank(this.certificateValidFrom)
                && StringUtils.isNotBlank(this.certificateValidTo) && StringUtils.isNotBlank(this.issueGroup)
                && StringUtils.isNotBlank(this.latestDetailAddress) && StringUtils.isNotBlank(this.latestMobile)
                && StringUtils.isNotBlank(this.name);
    }

}