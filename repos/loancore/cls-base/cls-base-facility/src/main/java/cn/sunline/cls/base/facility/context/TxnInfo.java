package cn.sunline.cls.base.facility.context;

import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermExt;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

/**
 * <pre>
 * 借据维度发生交易场景所需上下文对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/11/30
 */
@Getter
@Setter
public class TxnInfo {

    /**
     * 借据
     */
    private ClsLoan loan;
    /**
     * 交易发生前的借据信息
     */
    private ClsLoan preClsLoan;
    /**
     * 期供集合
     */
    private Map<String, ClsTerm> clsTermMap;
    /**
     * 交易发生前的期供信息
     */
    private Map<String, ClsTerm> preClsTermMap;
    /**
     * 期供扩展集合
     */
    private Map<String, ClsTermExt> clsTermExtMap;
    /**
     * 交易发生前的期供扩展信息
     */
    private Map<String, ClsTermExt> preTermExtMap;
}
