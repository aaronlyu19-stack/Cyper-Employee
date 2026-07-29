package cn.caijiajia.channelcoreapi.domain.settlecert;

import cn.caijiajia.channelcoreapi.constants.settlecert.SettleCertTransTypeEnum;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 结清证明扩展信息
 *
 * @author liuchenglong
 * @date 2025-09-01 16:43
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class SettleCertExtendInfoBO implements Serializable {

    private static final long serialVersionUID = -2890509846129170148L;
    /**
     * 申请日期
     * yyyyMMdd
     */
    private String applyDate;

    /**
     * 结清证明上传渠道路径
     */
    private String uploadChannelPath;

    /**
     * 结清证明传输方式
     */
    private SettleCertTransTypeEnum transType;

}
