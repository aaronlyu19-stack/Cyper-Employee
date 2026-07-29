package cn.caijiajia.channelcoreapi.constants.credit;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 居住地房产情况
 * 1. 租房
 * 2. 自有住房，有房贷记录
 * 3. 自有住房，无房贷
 * 4. 亲属楼宇
 * 5. 集体宿舍
 * 6. 共有住宅
 * 7. 其他
 * API使用2,3,7
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/17
 */
@Getter
@AllArgsConstructor
public enum ResidenceType {

    /**
     * 自有住房，无房贷
     */
    OWNED("自有住房，无房贷"),
    /**
     * 自有住房，有房贷记录
     */
    MORTGAGE_LOAN("自有住房，有房贷记录"),
    /**
     * 其他
     */
    OTHER("其他");

    private final String desc;


}
