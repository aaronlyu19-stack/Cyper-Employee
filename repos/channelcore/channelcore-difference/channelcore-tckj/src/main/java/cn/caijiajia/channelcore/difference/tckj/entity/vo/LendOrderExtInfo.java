package cn.caijiajia.channelcore.difference.tckj.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wuxiaoxing
 * @date 2022/11/3 15:12
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendOrderExtInfo {
    private String busiType;
    private String sms;
    private Integer submitTimes;
}
