package cn.caijiajia.hbloandeal.bo;

import lombok.*;

import java.util.Map;

/**
 * @Author: gyk
 * @Date: Created in  2021/08/30
 * @Description:
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnterLendPageBo {

    /** 借款生命周期 */
    private String loanLifeToken;

    /** 用户ID */
    private String uid;

    /** 场景：PRELOAN、LOAN */
    private String scene;

    /** 版本 */
    private String loanVersion;

    /** 渠道 */
    private String loanChannel;

    /** 公共参数 */
    private Map<String,Object> commonParams;
}
