package cn.caijiajia.channelcoreapi.domain.fundcore;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 放款配置
 *
 * @author wangtaotao
 */
@Getter
@Setter
@ToString
public class FundConfigLendConfigBO {
    /**
     * 资金基础配置区
     */
    private FundBasicConfigModuleBO fundBasicConfigModule;
}
