package cn.caijiajia.channelcore.entity.webvo.defaults.settlecert;

import cn.caijiajia.channelcore.constants.enums.SettleCertTransTypeEnum;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 结清证明扩展信息
 *
 * @author liuchenglong
 * @date 2025-09-02 17:11
 */
@Data
@Accessors(chain = true)
public class SettleCertExtendRequest implements Serializable {

    private static final long serialVersionUID = -1716533014453050339L;
    /**
     * 申请日期
     * yyyyMMdd
     */
    private String applyDate;

    /**
     * 结清证明传输方式
     */
    private SettleCertTransTypeEnum transType;
}
