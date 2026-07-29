package cn.caijiajia.paymentengine.common.response;

import cn.caijiajia.paymentengine.common.response.base.BaseResp;
import cn.caijiajia.paymentengine.common.vo.DefaultCardVo;
import lombok.*;

import java.util.List;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/08/15 13:52
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DefaultDebitCardResp extends BaseResp {


    private List<DefaultCardVo> defaultCardVoList;


}
