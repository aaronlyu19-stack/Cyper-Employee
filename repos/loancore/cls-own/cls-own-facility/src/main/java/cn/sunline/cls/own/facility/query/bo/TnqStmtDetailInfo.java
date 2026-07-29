package cn.sunline.cls.own.facility.query.bo;

import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermExt;
import cn.sunline.cls.infrastructure.shared.model.ClsTermTag;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * <pre>
 * 账单明细响应对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/6/27
 */
@Getter
@Setter
@Accessors(chain = true)
public class TnqStmtDetailInfo {

    /**
     * 订单表
     */
    private List<ClsLoan> clsLoanList;
    /**
     * 分期表
     */
    private List<ClsTerm> clsTermList;
    /**
     * 分期标签表
     */
    private List<ClsTermTag> clsTermTagList;
    /**
     * 分期扩展表
     */
    private List<ClsTermExt> clsTermExtList;
}
