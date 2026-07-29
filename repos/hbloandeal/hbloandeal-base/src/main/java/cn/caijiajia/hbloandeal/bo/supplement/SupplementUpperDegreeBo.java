package cn.caijiajia.hbloandeal.bo.supplement;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;



/**
 * 弱补返回
 *
 * @author gyk
 * @date 2023/04/25 10:06 AM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SupplementUpperDegreeBo {

    // 剩余跳过次数
    private Integer supplementSkipUpperLimit;

    // 是否达到上限
    private Boolean haveTimes;

}
