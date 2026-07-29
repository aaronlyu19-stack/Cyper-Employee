package cn.caijiajia.accountingoperation.bo.tag;

import cn.caijiajia.accountingoperation.common.constants.tag.TagGroupEnum;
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
public class TagBatchRetryExternalData implements Serializable {
    private static final long serialVersionUID = -6967999785692584554L;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 批次流水
     */
    private List<String> batchSerials;

    /**
     * 标签类型
     */
    private TagGroupEnum tagGroup;

}
