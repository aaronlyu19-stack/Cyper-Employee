package cn.caijiajia.channelcore.difference.tckj.entity.webvo.contract;

import cn.caijiajia.channelcore.difference.tckj.constants.contract.ContractForceRead;
import cn.caijiajia.channelcore.difference.tckj.constants.contract.ContractShow;
import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

import java.util.List;

/**
 * <pre>
 * 58同城合同地址响应
 *
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TckjContractUrlResponse extends RestFulResponseBody {

    private static final long serialVersionUID = 5197131425404304050L;
    /**
     * 强制阅读时长（秒）
     */
    private Integer countdown;
    /**
     * 合同列表
     */
    private List<Contract> contractList;

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static final class Contract {
        /**
         * 是否默认勾选
         * @see ContractShow
         */
        private Integer show;
        /**
         * 是否强制阅读
         * @see ContractForceRead
         */
        private Integer forceRead;
        /**
         * 合同地址
         */
        private String contractUrl;
        /**
         * 合同名称
         */
        private String contractName;
    }
}
