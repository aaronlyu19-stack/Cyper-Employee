package cn.caijiajia.customercenter.customer.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * @author 黄士民
 * @date 2024/5/14 11:30
 */
@Getter
@Setter
@Table(name = "district_area_change_info")
public class DistrictAreaChangeInfo implements Serializable {

    private static final long serialVersionUID = 2409037048931014915L;
    /**
     * 主键
     */
    @Id
    private Long id;
    /**
     * 代码类型（PROVINCE、CITY、AREA）
     */
    private String codeType;
    /**
     * 代码
     */
    private String code;
    /**
     * 地址
     */
    private String oldDistrict;
    /**
     * 最新的代码
     */
    private String newestCode;
    /**
     * 最新的地址
     */
    private String newestDistrict;
    /**
     * 是否删除（1：是，0：否）
     */
    private Boolean isDeleted;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
    /**
     * 创建人
     */
    private String createdBy;
    /**
     * 更新人
     */
    private String updatedBy;
}
