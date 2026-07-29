package cn.caijiajia.repayfront.repository.auditrecord.po;

import lombok.Data;

/**
 * @author liMingLiang
 * @date 2020/3/5
 */
@Data
public class SectionMatchInfo {

    /**
     * 是否已匹配
     */
    private boolean matched;

    /**
     * 匹配的用户信息
     * 注：matched为true时，此字段必须有值
     */
    private String matchedInfo;
}
