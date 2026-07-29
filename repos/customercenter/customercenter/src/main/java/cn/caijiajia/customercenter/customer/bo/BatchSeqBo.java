package cn.caijiajia.customercenter.customer.bo;

import com.google.common.base.Strings;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.time.FastDateFormat;

import java.util.Date;

/**
 * 序号生成类
 *
 * @author 林选伟
 * @date 2024/5/2 12:00
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BatchSeqBo {
    /**
     * 序号生成日期
     */
    private Date date;
    /**
     * 序号值
     */
    private String value;

    /**
     * 将value值填充为size位，比如data=20240502 size=6，value=1，则填充后为20240502000001
     *
     * @param size 值的填充位数
     * @return 序号
     */
    public String generateWithExpectedSize(int size) {
        final String leftPart = FastDateFormat.getInstance("yyyyMMdd").format(this.date);
        return leftPart + Strings.padStart(value, size, '0');
    }
}
