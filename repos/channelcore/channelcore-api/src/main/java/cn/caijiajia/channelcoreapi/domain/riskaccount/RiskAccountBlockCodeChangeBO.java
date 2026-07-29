package cn.caijiajia.channelcoreapi.domain.riskaccount;

import cn.caijiajia.channelcoreapi.domain.BaseNotifyBO;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;

/**
 * 额度账户管制码变更
 *
 * @author wangtaotao
 */
@Getter
@Setter
@ToString
public class RiskAccountBlockCodeChangeBO extends BaseNotifyBO {

    /**
     * 业务流水号
     */
    @JSONField(name = "_EVENT_TRACK_ID")
    private String bizSerial;
    /**
     * 新增的管制码
     */
    private String blockCodeNew;
    /**
     * 管制码类型
     */
    private String blockCodeType;
    /**
     * 管制原因码
     */
    private String blockReasonCode;
    /**
     * 管制类型
     * DELETE : 删除
     * ADD : 新增
     */
    private String operateType;
    /**
     * 备注
     */
    private String remark;
    /**
     * 业务类型
     */
    private String businessType;
    /**
     * 操作时间
     */
    private Date operateDate;
    /**
     * 最长管制过期时间
     * 新增管制码一定有过期时间
     * 删除管制码不一定有过期时间,如果没有过期时间,则任务管制码被全部拔除
     */
    private Date maxExpireDate;
}    