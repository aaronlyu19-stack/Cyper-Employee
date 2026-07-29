package cn.caijiajia.hbloandeal.bo.agreement;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author: chenyeting
 * @Date: Created in 下午4:44 2023/6/09
 * @Description: 异步获取资方协议返回对象
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PreLendApplyRespBo {

    private String agreementName;

    private String agreementUrl;

    private String popupProtocolUrl;
}
