package cn.caijiajia.hbloandeal.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 类的功能
 *
 * @author hh～～
 * @date 2022/9/22 5:05 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CardFilterHandleContext {

    private String cardId;

    private CardFilterCacheInfoBo cardFilterCacheInfoBo;

}
