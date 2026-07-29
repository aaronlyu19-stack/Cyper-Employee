package cn.caijiajia.channelcore.entity.webvo.defaults.credit;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * @author xun.wang
 * @description CreditCoreInfoReq
 * @date 2021/5/26 下午4:18
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreditCoreInfoReq {

    private String uid;

    private String lawId;

    private String tokenId;

    private String dataId;

    private String creditName;

    private Map<String, Object> data;

}
