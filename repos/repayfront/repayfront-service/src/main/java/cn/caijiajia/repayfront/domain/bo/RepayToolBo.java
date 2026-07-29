package cn.caijiajia.repayfront.domain.bo;

import cn.caijiajia.repayengine.common.enums.RepayCategory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2022/7/14 14:49
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayToolBo {

    /**
     * 用户id
     */
    private String uid;
    /**
     * 还款类型
     */
    private RepayCategory repayCategory;
    /**
     * 资金方
     */
    private String assetBank;

    /**
     * 资金包
     */
    @NotBlank(message = "assetId 不能为空")
    private String assetId;

    /**
     * 非账期制，取资方是否结清标记；账期制取客账是否逾期标记
     */
    private Boolean checkStatus;

    private String assetKey;

    public List<String> businessTypeList;


}
