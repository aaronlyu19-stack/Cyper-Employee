package cn.caijiajia.hbloandeal.bo.supplement;

import cn.caijiajia.lendfacade.common.bo.ExecutionItem;
import lombok.*;

/**
 * 功能描述：
 * 贷中补件特殊处理
 * 修改手机号
 *
 * @author liuhao
 * @email liuhao@lattebank.com
 * @date 2021/3/9 5:31 下午
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SpecialBlockBo {
    /**
     *     修改手机号
     */
    private ExecutionItem changeMobile;

}
