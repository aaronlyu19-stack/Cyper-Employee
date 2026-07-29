package cn.caijiajia.lendengine.service.availablelimit;

import lombok.Data;

/**
 * @Auther: houjun
 * @Date: 2018/6/3 15:22
 * @Description:
 */
@Data
public class AvailableLimitOutputV2 {

    private Integer availableLimit = 0;

    /**
     * 对客可用额度
     */
    private Integer customerAvailableLimit;
}
