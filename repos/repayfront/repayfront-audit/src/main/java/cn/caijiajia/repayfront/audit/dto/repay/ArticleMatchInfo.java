package cn.caijiajia.repayfront.audit.dto.repay;

import cn.caijiajia.repayfront.audit.service.policydefinition.constants.AuditPolicySectionCode;
import cn.caijiajia.repayfront.repository.auditpolicy.constants.PolicyMatchActionCode;
import cn.caijiajia.repayfront.repository.auditrecord.po.SectionMatchInfo;
import com.google.common.collect.Maps;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2020/3/4
 */
@Data
@NoArgsConstructor
public class ArticleMatchInfo {

    /**
     * 是否全部匹配
     */
    private boolean allMatched = true;

    /**
     * 匹配后执行操作
     */
    @NotNull(message = "policyMatchAction 不能为空")
    private PolicyMatchActionCode policyMatchAction;

    /**
     * 等待间隔「单位：分钟」
     */
    @NotNull(message = "holdInterval 不能为空")
    private Integer holdInterval;

    @NotNull(message = "comment 不能为空")
    private String comment;

    /**
     * 策略编码
     */
    @NotNull(message = "policyCode 不能为空")
    private String policyCode;

    @NotNull(message = "sectionMatchedMap 不能为空")
    private Map<AuditPolicySectionCode, SectionMatchInfo> sectionMatchedMap = Maps.newLinkedHashMap();

    private ArticleMatchInfo(PolicyMatchActionCode policyMatchAction, Integer holdInterval, String comment, String policyCode) {
        this.policyMatchAction = policyMatchAction;
        this.holdInterval = holdInterval;
        this.comment = comment;
        this.policyCode = policyCode;
    }

    public static ArticleMatchInfo create(PolicyMatchActionCode matchActionCode, String policyCode, Integer holdInterval, String comment) {
        return new ArticleMatchInfo(matchActionCode, holdInterval, comment, policyCode);
    }

    public void putSection(AuditPolicySectionCode sectionCode, SectionMatchInfo section) {
        if (!section.isMatched()) {
            allMatched = false;
        }
        sectionMatchedMap.put(sectionCode, section);
    }

}
