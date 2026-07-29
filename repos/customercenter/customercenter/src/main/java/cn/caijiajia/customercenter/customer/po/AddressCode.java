package cn.caijiajia.customercenter.customer.po;

import lombok.*;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 省市区行政编码实体
 * @author zhangnenghua
 * @create 2025/3/5 18:04
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "address_code")
public class AddressCode {

    /**
     * 主键
     */
    @Id
    private Integer id;

    /**
     * 地址类型
     */
    private String codeType;

    /**
     * 地址编码
     */
    private String code;

    /**
     * 地址
     */
    private String address;

    /**
     * 父编码
     */
    private String parentCode;

    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
}
