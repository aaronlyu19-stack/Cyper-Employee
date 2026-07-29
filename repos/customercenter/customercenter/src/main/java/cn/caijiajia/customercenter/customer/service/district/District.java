package cn.caijiajia.customercenter.customer.service.district;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 县区，属性为省份和城市，县市区这样
 *
 * @author 黄士民
 * @date 2024/5/14 10:49
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class District extends AreaData {

    private Province province;

    private City city;

    @Override
    public AreaData getParent() {
        return city;
    }

}
