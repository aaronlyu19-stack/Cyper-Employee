package cn.caijiajia.channelcore.difference.bairong.entity.webvo.access;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BairongAccessResponse {

    private static final long serialVersionUID = 1121212333131332L;
    /**
     * 是否准入
     * 0-否;1-是 */
    private Integer isCanApply;

    /**
     *  拒绝原因
     *      0-不拒绝
            1-黑名单
            2-在贷
            3-其他，remark中写明具体原因 */
    private Integer rejectReason;

    /** 备注 */
    private String remark;
}
