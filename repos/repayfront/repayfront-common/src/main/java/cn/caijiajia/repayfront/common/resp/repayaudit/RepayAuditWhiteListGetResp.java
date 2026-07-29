package cn.caijiajia.repayfront.common.resp.repayaudit;

import lombok.Data;

/**
 * @author liMingLiang
 * @date 2020/2/28
 */
@Data
public class RepayAuditWhiteListGetResp {

    /**
     * 是否包含在白名单中
     */
    private Boolean contained;

    /**
     * 操作人，目前只能返回白名单添加人
     */
    private String operator;
}
