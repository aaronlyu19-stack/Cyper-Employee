package cn.caijiajia.customercenter.base.enums;

import cn.caijiajia.customercenter.base.resp.customer.CustomerMainDto;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.text.SimpleDateFormat;

/**
 * 客户状态枚举
 *
 * @author 林选伟
 * @date 2024/5/2 17:04
 */
@AllArgsConstructor
@Getter
public enum CustomerStatusEnum {
    // 客户状态：注销后状态不能再改变，其他时候可以互相切换
    ACTIVE("激活"),
    CLOSED("注销"),
    BLOCKED("管制"),
    ;

    // 状态描述
    private final String desc;

    /**
     * 获取客户状态描述
     * @param customerMainDto 客户主体信息
     * @return 客户状态描述
     */
    public static String getDesc(CustomerMainDto customerMainDto) {
        for (CustomerStatusEnum item : CustomerStatusEnum.values()) {
            if (item.name().equals(CustomerStatusEnum.CLOSED.name()) && CustomerStatusEnum.CLOSED.name().equals(customerMainDto.getStatus())) {
                // 使用JDK的SimpleDateFormat格式化日期
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                return item.getDesc() + "(" + sdf.format(customerMainDto.getUpdatedAt()) + ")";
            }
            if (item.name().equals(customerMainDto.getStatus())) {
                return item.getDesc();
            }
        }
        return customerMainDto.getStatus();
    }

}
