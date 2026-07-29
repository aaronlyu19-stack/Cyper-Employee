package cn.caijiajia.paymentengine.domain.context;

import cn.caijiajia.paymentengine.common.request.RefreshSignCardReq;
import cn.caijiajia.paymentengine.common.vo.SignCardVo;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.List;
import java.util.Map;

/**
 * 更新签约卡流程上下文
 *
 * @author: wuqingwu
 * @create: 2025/04/10 19:28
 */
@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class RefreshSignCardContext extends Context{

    /**
     * 请求对象
     */
    private RefreshSignCardReq refreshSignCardReq;

    /**
     * 签约卡信息
     */
    private List<SignCardVo> signCardVoList;

    /**
     * key:卡号。value：卡ID
     */
    private Map<String, String> cardIdByCardNoMap;

    private Integer hbCode;

}
