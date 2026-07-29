package cn.caijiajia.hbloandeal.bo.card;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * @Author: Panyuanyuan
 * @Date: Created in 下午4:44 2018/1/31
 * @Description:
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CardUnBindResultBo extends CardResultBaseBo {

    /** 业务返回结果 */
    private Map result;
}
