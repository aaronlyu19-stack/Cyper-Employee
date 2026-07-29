package cn.caijiajia.accountingoperation.common.bo;

import com.google.common.collect.Lists;
import lombok.Data;

import java.util.List;

/**
 * 开票校验特殊规则配置
 *
 * @author wangtaotao
 * @date 2026/04/16
 */
@Data
public class InvoiceSpecialRuleConfigBo {

    /**
     * RULE_002 资方列表（阳光消金）
     */
    private List<String> rule002Banks = Lists.newArrayList();

    /**
     * RULE_003 资方列表（上海农商）
     */
    private List<String> rule003Banks = Lists.newArrayList();
}