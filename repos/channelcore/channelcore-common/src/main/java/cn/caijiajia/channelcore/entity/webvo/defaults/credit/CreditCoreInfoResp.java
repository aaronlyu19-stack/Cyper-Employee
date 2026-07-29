package cn.caijiajia.channelcore.entity.webvo.defaults.credit;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author xun.wang
 * @description CreditCoreInfoReq
 * @date 2021/5/26 下午4:18
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreditCoreInfoResp {

    private String code;

    private String msg;
}
