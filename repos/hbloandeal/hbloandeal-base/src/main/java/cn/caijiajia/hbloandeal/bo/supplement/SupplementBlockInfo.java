package cn.caijiajia.hbloandeal.bo.supplement;

import cn.caijiajia.lendfacade.common.bo.ExecutionItem;
import cn.caijiajia.riskbizcore.common.bo.ContactSupplementResBo;
import lombok.*;

import java.util.List;

/**
 * 功能描述：
 *
 * @author liuhao
 * @email liuhao@lattebank.com
 * @date 2021/3/9 6:03 下午
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupplementBlockInfo {

    /**
     * 通讯录顺序和个数信息
     */
    private ContactSupplementResBo contact;


    /**
     * 需要执行的补件项
     */
    private List<ExecutionItem> supplementItems;


    /**
     * 是否从贷中补件可选弹窗来
     */
    private Boolean isOptionalSupplement;

    /**
     * 业务类型
     */
    private String bizType;

    /**
     * 借款生命周期
     */

    private String loanLifeToken;
}
