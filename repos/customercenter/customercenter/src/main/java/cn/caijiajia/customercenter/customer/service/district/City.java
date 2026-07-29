package cn.caijiajia.customercenter.customer.service.district;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 城市，属性为上一层的省份，
 *
 * @author 黄士民
 * @date 2024/5/14 10:49
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class City extends AreaData {

    private Province province;

    @Override
    public AreaData getParent() {
        return province;
    }
}


