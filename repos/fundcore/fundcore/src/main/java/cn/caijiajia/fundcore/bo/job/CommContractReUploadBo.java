package cn.caijiajia.fundcore.bo.job;

import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class CommContractReUploadBo {

    /**
     * 资方名称
     */
    private String bank;
    /**
     * 业务流key
     */
    private String bsKey;

    /**
     * 支持业务类型
     */
    private String bizSupport;

    /**
     * 订单号
     */
    private List<String> orderNos;

    /**
     * 订单号对应放款结果
     */
    private Map<String, QuotaHandleResult> handleResultMap;
}
