package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.*;

import java.util.List;

/**
 * 合同生成结果
 *
 * @Author wangjingyuan
 * @Date 2019-04-26 13:50
 * @Version 1.0
 **/
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContractGenResult {

    /**
     * 合同生成结果
     */
    private StatusEnum status;

    /**
     * 合同列表，按需使用
     */
    private List<ContractInfo> contracts;

    /**
     * 合同信息
     */
    @Getter
    @Setter
    @Builder
    public static class ContractInfo {

        /**
         * 合同名称
         */
        private String contractName;

        /**
         * 存放路径
         */
        private String path;
    }
}
