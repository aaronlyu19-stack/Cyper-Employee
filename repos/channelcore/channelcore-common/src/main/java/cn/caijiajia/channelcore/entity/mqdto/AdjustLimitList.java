package cn.caijiajia.channelcore.entity.mqdto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author xun.wang
 * @description LimitAdjustList
 * @date 2022/1/18 上午11:27
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AdjustLimitList {

    private String businessType;

    private Integer limit;

    private Date temporaryExpiredAt;

    private Date expireDate;

    private String changeType;

    private String adjustReason;

    private String adjustCode;
}
