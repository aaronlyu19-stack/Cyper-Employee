package cn.caijiajia.hbloandeal.translog.req;

import cn.caijiajia.mvc.constants.GlobalErrorResponseConstants;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * Created by zhangrong on 17/2/13.
 */
@Data
public class TransLogForm {

    private Integer pageIndex;

    private Integer pageSize;

    private String type;

    private String transLogId;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date timeStart;

    //校验参数不能为空
    public void validateParam() {
        StringBuilder sb = new StringBuilder();
        if (this.pageIndex == null) {
            sb.append("页码不能为空");
        }
        validateType(sb);
        String cs = sb.toString();
        if (!StringUtils.isEmpty(cs)) {
            throw new CjjClientException(GlobalErrorResponseConstants.REQUEST_ERROR_CODE,
                    cs);
        }
    }

    private StringBuilder validateType(StringBuilder sb) {
        if (StringUtils.isEmpty(this.type)) {
            sb.append("type不能为空");
        }
        return sb;
    }
}
