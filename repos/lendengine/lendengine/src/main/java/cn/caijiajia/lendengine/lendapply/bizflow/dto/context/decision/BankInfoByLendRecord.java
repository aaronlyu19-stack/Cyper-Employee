package cn.caijiajia.lendengine.lendapply.bizflow.dto.context.decision;


import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.SimpleBankInfo;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author limingliang
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class BankInfoByLendRecord extends SimpleBankInfo {

    /**
     * 路由该资方时，使用的流水号
     */
    private String bizSerial;

    /**
     * 资方结果原因
     */
    private String dockingResultReason;

}
