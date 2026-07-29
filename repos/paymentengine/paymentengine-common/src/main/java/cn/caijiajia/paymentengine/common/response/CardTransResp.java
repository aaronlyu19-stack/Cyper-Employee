package cn.caijiajia.paymentengine.common.response;

import cn.caijiajia.paymentengine.common.response.base.BasePagingResp;
import cn.caijiajia.paymentengine.common.vo.CardTransVo;
import lombok.*;

import java.util.List;

/**
 * @description: 一键绑卡结果查询响应
 * @author: wuqingwu
 * @create: 2021/11/02 16:25
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardTransResp extends BasePagingResp {

    public List<CardTransVo> cardTransList;
}
