package cn.caijiajia.channelcoreapi.domain.riskaccount;

import cn.caijiajia.channelcoreapi.domain.BaseNotifyBO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;

/**
 * 额度过期对象
 *
 * @author wangtaotao
 */
@Getter
@Setter
@ToString
public class RiskAccountExpireChangeBO extends BaseNotifyBO {

    /**
     * 业务类型
     */
    private String businessType;
    /**
     * 过期时间
     */
    private Date expireDate;
    /**
     * 额度状态
     */
    private String activatedStatus;
}