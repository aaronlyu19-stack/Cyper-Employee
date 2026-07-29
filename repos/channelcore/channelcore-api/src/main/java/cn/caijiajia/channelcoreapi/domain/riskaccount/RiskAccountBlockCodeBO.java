package cn.caijiajia.channelcoreapi.domain.riskaccount;

import cn.caijiajia.accountbalance.common.constant.BusinessTypeEnum;
import cn.caijiajia.channelcore.utils.DateUtil;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.Date;
import java.util.Objects;

/**
 * <pre>
 * 额度账户管制码业务对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/10
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class RiskAccountBlockCodeBO {

    /**
     * 管制码
     */
    private String blockCode;
    /**
     * 管制码类型
     */
    private String blockType;
    /**
     * 备注
     */
    private String remark;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
    /**
     * 场景
     */
    private String scene;
    /**
     * 操作人
     */
    private String updatedName;
    /**
     * 原因码
     */
    private String reasonCode;

    /**
     * 有效期
     */
    private Date expireDate;

    /**
     * 业务类型
     */
    private String businessType;

    /**
     * 管制过期时间,如果为空返回2999-12-31
     * @return 管制过期时间
     */
    public Date getExpireDate() {
        if(Objects.nonNull(expireDate)){
            return expireDate;
        }
        return  DateUtil.defaultValidDate();
    }

}
