package cn.caijiajia.channelcore.service.bo.credit;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Map;

/**
 * 推资信数据
 * @author wuxiaoxing
 * @date 2025/1/3 14:07
 */
@Data
@Accessors(chain = true)
public class DataCollectBo {
    private String uid;
    private String channel;
    private String address;
    private String province;
    private String city;
    private String countryTown;
    private Map<String, Object> userApplyInfo;
    private String creditCoreTokenId;

}
