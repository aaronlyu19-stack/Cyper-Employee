package cn.caijiajia.loancore.component.bo.loancode;

import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.component.bo.common.LoanChangeBO;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeConfigDO;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/8/18 6:10 PM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LoanCodeInputBO {

    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 用户id
     */
    private String uid;

    /**
     * 交易时间(外部系统时间)
     */
    private LocalDateTime transDate;

    /**
     * 入账时间(账务系统当前时间)
     */
    private LocalDateTime incomeDate;

    /**
     * 账务事件
     */
    private LoanEventEnum loanEventEnum;

    /**
     * 变更明细
     */
    private LoanChangeBO loanChangeBO;

    /**
     * 额外信息
     */
    private LoanCodeExtraInfoBO extraInfoBO;

    /**
     * 账务码配置
     * key: tcCode
     */
    private Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap;

    /**
     * 事件-TC_CODE映射配置
     */
    private LoanEventMappingConfig loanEventMappingConfig;

}
