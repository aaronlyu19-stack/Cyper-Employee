package cn.caijiajia.fundcore.bo.fundcorebo;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

/**
 * 授信申请报文
 *
 * @Author wangjingyuan
 * @Date 2019-04-15 17:50
 * @Version 1.0
 **/
@Getter
@Setter
@Builder
public class ApplyCreditInfo {

    private String uid;
    private String bank;
    private String assetId;
    private String shareGroup;
    private Map<String, Object> params;
    private Boolean isApplyCredit;
    private String bizSerial;

}
