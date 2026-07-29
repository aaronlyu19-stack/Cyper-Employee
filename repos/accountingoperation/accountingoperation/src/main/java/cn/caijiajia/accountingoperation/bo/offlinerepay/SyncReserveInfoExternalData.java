package cn.caijiajia.accountingoperation.bo.offlinerepay;

import cn.caijiajia.accountingoperation.common.constants.tag.TagGroupEnum;
import io.swagger.models.auth.In;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/1/15 18:15
 */
@Getter
@Setter
public class SyncReserveInfoExternalData implements Serializable {
    private static final long serialVersionUID = -6967999785692584554L;

    /**
     * 起始日
     */
    private String startDate;

    /**
     * 结束日
     */
    private String endDate;

    /**
     * 同步类型
     * ALL-全部
     * DAY- 日期
     *
     */
    private String syncType;

    /**
     * 分页大小
     */
    private Integer pageSize;

}
