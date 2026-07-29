package cn.caijiajia.payment.service.merchpay.collaborativeentity;

import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.repository.dto.TransLog;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * TransLog查询结果包装类
 * 用于统一处理数禾表和小贷表的查询结果
 */
@Data
@AllArgsConstructor
public class TransLogQueryResult {
    /**
     * 查询到的TransLog对象
     * 注意：只有数禾表数据才有该对象，小贷表数据为null
     */
    private TransLog transLog;

    /**
     * 主体类型
     */
    private EntityTypeEnum entityType;

    /**
     * 是否查询到数据
     */
    private boolean exists;

    /**
     * 创建一个表示未找到数据的结果
     *
     * @return TransLogQueryResult
     */
    public static TransLogQueryResult notFound() {
        return new TransLogQueryResult(null, null, false);
    }

    /**
     * 创建一个SH表查询结果
     *
     * @param transLog transLog
     * @return TransLogQueryResult
     */
    public static TransLogQueryResult ofSH(TransLog transLog) {
        return new TransLogQueryResult(transLog, EntityTypeEnum.SH, true);
    }

    /**
     * 创建一个小贷表查询结果
     *
     * @param transLog transLog
     * @return TransLogQueryResult
     */
    public static TransLogQueryResult ofXD(TransLog transLog) {
        return new TransLogQueryResult(transLog, EntityTypeEnum.XD, true);
    }

}
