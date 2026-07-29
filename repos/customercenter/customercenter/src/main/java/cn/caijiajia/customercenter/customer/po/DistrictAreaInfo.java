package cn.caijiajia.customercenter.customer.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * 行政区地址信息表
 *
 * @author 黄士民
 * @date 2024/5/14 11:25
 */
@Getter
@Setter
@Table(name = "district_area_info")
public class DistrictAreaInfo  implements Serializable {

    private static final long serialVersionUID = -5347031509812576477L;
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
     * 省/城市/区域代码
     */
    private String code;
    /**
     * 省/城市/区域名称
     */
    private String district;
    /**
     * 父节点代码
     */
    private String parentCode;
    /**
     * 版本（默认按照10间隔递增）
     */
    private Integer version;
    /**
     * 年份
     */
    private Integer year;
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