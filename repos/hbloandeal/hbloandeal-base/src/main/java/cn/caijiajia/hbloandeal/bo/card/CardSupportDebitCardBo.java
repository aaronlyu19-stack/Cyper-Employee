package cn.caijiajia.hbloandeal.bo.card;

import lombok.*;

import java.util.List;
import java.util.Map;

/**
 * 功能描述：
 *
 * @author liuhao
 * @email liuhao@lattebank.com
 * @date 2021/9/7 1:42 下午
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardSupportDebitCardBo {
    // 支持银行卡
    private List<Map<String, String>> banks;
    private Map<String, Object> extendInfo;
}
