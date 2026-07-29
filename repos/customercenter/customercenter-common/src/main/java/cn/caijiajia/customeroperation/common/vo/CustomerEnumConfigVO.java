package cn.caijiajia.customeroperation.common.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 客户中心枚举配置
 * 
 * @author 付晓飞
 * @date 2025/8/28 14:16
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerEnumConfigVO {

    /**
     * ID
     */
    private Long id;

    /**
     * 类型
     */
    private String type;

    /**
     * 编码
     */
    private String code;

    /**
     * 名称
     */
    private String name;

    public static CustomerEnumConfigVO of(Long id, String type, String code, String name) {
        CustomerEnumConfigVO customerEnumConfigVO = new CustomerEnumConfigVO();
        customerEnumConfigVO.setId(id);
        customerEnumConfigVO.setType(type);
        customerEnumConfigVO.setCode(code);
        customerEnumConfigVO.setName(name);
        return customerEnumConfigVO;
    }

}
